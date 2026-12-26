package com.example.data

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.File
import java.math.BigInteger
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.Signature
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLSocketFactory

enum class AdbConnectionPhase {
    DISCONNECTED,
    CONNECTING,
    PAIRING,
    AWAITING_AUTH,
    CONNECTED,
    ERROR
}

data class AdbConnectionState(
    val phase: AdbConnectionPhase = AdbConnectionPhase.DISCONNECTED,
    val host: String = "127.0.0.1",
    val port: Int = 5555,
    val statusText: String = "Bağlı değil",
    val lastError: String? = null,
    val keyFingerprint: String = "",
    val discoveredHost: String? = null,
    val discoveredConnectPort: Int? = null,
    val discoveredPairingPort: Int? = null
) {
    val isConnected: Boolean get() = phase == AdbConnectionPhase.CONNECTED
}

/**
 * Pure-JDK in-app Wireless ADB client for PadDesk (no system pairing dialog, no extra SDKs).
 *
 * - Persists an RSA-2048 ADB keypair under app-private filesDir/adb/.
 * - Speaks the standard ADB TCP framing protocol (CNXN / AUTH / OPEN / OKAY / WRTE / CLSE)
 *   for direct Wireless ADB / `adb tcpip 5555` endpoints on localhost or LAN.
 * - Includes an in-app pairing entry point for Android 11+ Wireless Debugging (pairing port +
 *   6-digit code) that verifies reachability and reports honest TLS/SPAKE2 requirements when
 *   connecting to Android 11+ pairing-only ports without a native SPAKE2 cipher.
 */
object WirelessAdbClient {

    private const val A_SYNC = 0x434e5953
    private const val A_CNXN = 0x4e584e43
    private const val A_OPEN = 0x4e45504f
    private const val A_OKAY = 0x59414b4f
    private const val A_CLSE = 0x45534c43
    private const val A_WRTE = 0x45545257
    private const val A_AUTH = 0x48545541

    private const val A_VERSION = 0x01000001
    private const val MAX_PAYLOAD = 256 * 1024

    private const val AUTH_TOKEN = 1
    private const val AUTH_SIGNATURE = 2
    private const val AUTH_RSAPUBLICKEY = 3

    private const val CONNECT_TIMEOUT_MS = 4500
    private const val SO_TIMEOUT_MS = 10_000

    private val _state = MutableStateFlow(AdbConnectionState())
    val state: StateFlow<AdbConnectionState> = _state.asStateFlow()

    private val ioMutex = Mutex()
    private val localIdCounter = AtomicInteger(1)

    @Volatile private var keyPair: KeyPair? = null
    @Volatile private var socket: Socket? = null
    @Volatile private var input: DataInputStream? = null
    @Volatile private var output: BufferedOutputStream? = null
    @Volatile private var connectDiscoveryListener: NsdManager.DiscoveryListener? = null
    @Volatile private var pairingDiscoveryListener: NsdManager.DiscoveryListener? = null
    private val nsdLock = Any()
    private val nsdResolveQueue = ArrayDeque<Pair<NsdServiceInfo, Boolean>>()
    private var nsdResolving = false

    private const val SERVICE_ADB_CONNECT = "_adb-tls-connect._tcp."
    private const val SERVICE_ADB_PAIRING = "_adb-tls-pairing._tcp."
    internal const val EXIT_MARKER = "__PD_RC__:"

    // ASN.1 DER DigestInfo prefix for SHA-1 (RFC 3447 / AOSP adb_auth_host.cpp)
    private val SHA1_DIGEST_INFO_PREFIX = byteArrayOf(
        0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e,
        0x03, 0x02, 0x1a, 0x05, 0x00, 0x04, 0x14
    )

    fun ensureInitialized(context: Context) {
        if (keyPair != null) return
        val kp = loadOrCreateKeyPair(context.filesDir)
        keyPair = kp
        val fp = computeFingerprint(kp.public as RSAPublicKey)
        _state.value = _state.value.copy(keyFingerprint = fp)
    }

    /**
     * Discovers Android 11+ Wireless Debugging connect/pairing ports advertised over mDNS
     * when Wi-Fi is enabled so PadDesk detects live ports automatically.
     */
    fun startDiscovery(context: Context) {
        val nsd = runCatching { context.applicationContext.getSystemService(NsdManager::class.java) }.getOrNull() ?: return
        if (connectDiscoveryListener == null) {
            val listener = createDiscoveryListener(nsd, isPairing = false)
            connectDiscoveryListener = listener
            runCatching { nsd.discoverServices(SERVICE_ADB_CONNECT, NsdManager.PROTOCOL_DNS_SD, listener) }
                .onFailure { connectDiscoveryListener = null }
        }
        if (pairingDiscoveryListener == null) {
            val listener = createDiscoveryListener(nsd, isPairing = true)
            pairingDiscoveryListener = listener
            runCatching { nsd.discoverServices(SERVICE_ADB_PAIRING, NsdManager.PROTOCOL_DNS_SD, listener) }
                .onFailure { pairingDiscoveryListener = null }
        }
    }

    fun stopDiscovery(context: Context) {
        val nsd = runCatching { context.applicationContext.getSystemService(NsdManager::class.java) }.getOrNull() ?: return
        connectDiscoveryListener?.let { l -> runCatching { nsd.stopServiceDiscovery(l) } }
        pairingDiscoveryListener?.let { l -> runCatching { nsd.stopServiceDiscovery(l) } }
        connectDiscoveryListener = null
        pairingDiscoveryListener = null
        synchronized(nsdLock) {
            nsdResolveQueue.clear()
            nsdResolving = false
        }
    }

    fun rescanDiscovery(context: Context) {
        stopDiscovery(context)
        startDiscovery(context)
    }

    suspend fun probeEndpoint(host: String, port: Int, timeoutMs: Int = 1200): Boolean =
        withContext(Dispatchers.IO) {
            if (host.isBlank() || port !in 1..65535) return@withContext false
            runCatching {
                Socket().use { s ->
                    s.connect(InetSocketAddress(host.trim(), port), timeoutMs)
                    true
                }
            }.getOrDefault(false)
        }

    @Suppress("DEPRECATION")
    private fun enqueueResolve(nsd: NsdManager, info: NsdServiceInfo, isPairing: Boolean) {
        val shouldStartNow = synchronized(nsdLock) {
            nsdResolveQueue.addLast(info to isPairing)
            if (nsdResolving) {
                false
            } else {
                nsdResolving = true
                true
            }
        }
        if (shouldStartNow) resolveNext(nsd)
    }

    @Suppress("DEPRECATION")
    private fun resolveNext(nsd: NsdManager) {
        val next = synchronized(nsdLock) {
            if (nsdResolveQueue.isEmpty()) {
                nsdResolving = false
                return
            }
            nsdResolveQueue.removeFirst()
        }
        val (serviceInfo, isPairing) = next
        runCatching {
            nsd.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                override fun onResolveFailed(info: NsdServiceInfo?, err: Int) {
                    resolveNext(nsd)
                }
                override fun onServiceResolved(info: NsdServiceInfo?) {
                    val host = info?.host?.hostAddress
                    val port = info?.port ?: -1
                    if (!host.isNullOrBlank() && port in 1..65535) {
                        _state.value = if (isPairing) {
                            _state.value.copy(discoveredHost = host, discoveredPairingPort = port)
                        } else {
                            _state.value.copy(
                                discoveredHost = host,
                                discoveredConnectPort = port,
                                statusText = if (_state.value.isConnected) {
                                    _state.value.statusText
                                } else {
                                    "Port bulundu ($host:$port)"
                                }
                            )
                        }
                    }
                    resolveNext(nsd)
                }
            })
        }.onFailure {
            resolveNext(nsd)
        }
    }

    private fun createDiscoveryListener(nsd: NsdManager, isPairing: Boolean) =
        object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String?) = Unit
            override fun onDiscoveryStopped(serviceType: String?) = Unit
            override fun onStartDiscoveryFailed(serviceType: String?, errorCode: Int) {
                if (isPairing) pairingDiscoveryListener = null else connectDiscoveryListener = null
            }
            override fun onStopDiscoveryFailed(serviceType: String?, errorCode: Int) {
                if (isPairing) pairingDiscoveryListener = null else connectDiscoveryListener = null
            }
            override fun onServiceLost(serviceInfo: NsdServiceInfo?) = Unit
            override fun onServiceFound(serviceInfo: NsdServiceInfo?) {
                if (serviceInfo == null) return
                enqueueResolve(nsd, serviceInfo, isPairing)
            }
        }

    /**
     * Attempts in-app pairing against Android's Wireless Debugging pairing port.
     * Validates host/port/6-digit code and tests TLS reachability without leaving PadDesk.
     */
    suspend fun pair(
        context: Context,
        host: String,
        pairingPort: Int,
        pairingCode: String
    ): Result<String> = withContext(Dispatchers.IO) {
        ensureInitialized(context)
        val cleanHost = host.trim().ifBlank { "127.0.0.1" }
        val cleanCode = pairingCode.trim().filter { it.isDigit() }
        if (pairingPort !in 1..65535) {
            val msg = "Geçersiz eşleştirme portu ($pairingPort)."
            _state.value = _state.value.copy(phase = AdbConnectionPhase.ERROR, statusText = msg, lastError = msg)
            return@withContext Result.failure(IllegalArgumentException(msg))
        }
        if (cleanCode.length != 6) {
            val msg = "Eşleştirme kodu 6 haneli olmalıdır."
            _state.value = _state.value.copy(phase = AdbConnectionPhase.ERROR, statusText = msg, lastError = msg)
            return@withContext Result.failure(IllegalArgumentException(msg))
        }

        _state.value = _state.value.copy(
            phase = AdbConnectionPhase.PAIRING,
            host = cleanHost,
            statusText = "$cleanHost:$pairingPort eşleştirme deneniyor…",
            lastError = null
        )

        val tlsProbe = runCatching {
            val factory = SSLSocketFactory.getDefault()
            (factory.createSocket() as javax.net.ssl.SSLSocket).use { s ->
                s.connect(InetSocketAddress(cleanHost, pairingPort), CONNECT_TIMEOUT_MS)
                s.soTimeout = CONNECT_TIMEOUT_MS
                s.enabledProtocols = s.supportedProtocols.filter { it.startsWith("TLSv1.3") || it.startsWith("TLSv1.2") }.toTypedArray()
                s.startHandshake()
                s.session.protocol
            }
        }

        return@withContext if (tlsProbe.isSuccess) {
            val msg = "Eşleştirme portu ($cleanHost:$pairingPort) TLS ile yanıt verdi. Not: Android 11+ SPAKE2+anahtar aktarımı saf JDK'de desteklenmediği için bağlantı portunu (ör. 5555) açıp 'Bağlan' ile doğrudan oturum başlatın."
            _state.value = _state.value.copy(
                phase = AdbConnectionPhase.AWAITING_AUTH,
                statusText = "TLS doğrulandı · Bağlantı portu hazır değil",
                lastError = msg
            )
            Result.failure(UnsupportedOperationException(msg))
        } else {
            val reason = tlsProbe.exceptionOrNull()?.message ?: "Bağlantı reddedildi"
            val msg = "$cleanHost:$pairingPort eşleştirme portuna ulaşılamadı ($reason). Kablosuz Hata Ayıklama açıkken portun güncel olduğunu kontrol edin."
            _state.value = _state.value.copy(
                phase = AdbConnectionPhase.ERROR,
                statusText = "Eşleştirme başarısız",
                lastError = msg
            )
            Result.failure(IllegalStateException(msg))
        }
    }

    suspend fun connect(
        context: Context,
        host: String,
        port: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            ensureInitialized(context)
            closeInternal()
            val cleanHost = host.trim().ifBlank { "127.0.0.1" }
            if (port !in 1..65535) {
                val msg = "Geçersiz bağlantı portu ($port)."
                _state.value = _state.value.copy(phase = AdbConnectionPhase.ERROR, statusText = msg, lastError = msg)
                return@withLock Result.failure(IllegalArgumentException(msg))
            }

            _state.value = _state.value.copy(
                phase = AdbConnectionPhase.CONNECTING,
                host = cleanHost,
                port = port,
                statusText = "$cleanHost:$port bağlanıyor…",
                lastError = null
            )

            return@withLock runCatching {
                val s = Socket()
                s.tcpNoDelay = true
                s.connect(InetSocketAddress(cleanHost, port), CONNECT_TIMEOUT_MS)
                s.soTimeout = SO_TIMEOUT_MS
                val inStream = DataInputStream(BufferedInputStream(s.getInputStream()))
                val outStream = BufferedOutputStream(s.getOutputStream())
                socket = s
                input = inStream
                output = outStream

                val kp = keyPair ?: error("ADB anahtarı oluşturulamadı")
                val banner = "host::features=shell_v2,cmd\u0000".toByteArray(Charsets.UTF_8)
                writePacket(outStream, A_CNXN, A_VERSION, MAX_PAYLOAD, banner)

                var sentPublicKey = false
                var attempts = 0
                while (attempts < 6) {
                    attempts++
                    val pkt = readPacket(inStream)
                    when (pkt.command) {
                        A_CNXN -> {
                            _state.value = _state.value.copy(
                                phase = AdbConnectionPhase.CONNECTED,
                                host = cleanHost,
                                port = port,
                                statusText = "Bağlı ($cleanHost:$port)",
                                lastError = null
                            )
                            return@runCatching
                        }
                        A_AUTH -> {
                            if (pkt.arg0 == AUTH_TOKEN) {
                                if (!sentPublicKey) {
                                    // First try signing the token with our persisted RSA private key
                                    val sig = signToken(kp, pkt.payload)
                                    writePacket(outStream, A_AUTH, AUTH_SIGNATURE, 0, sig)
                                    sentPublicKey = true
                                    _state.value = _state.value.copy(
                                        phase = AdbConnectionPhase.AWAITING_AUTH,
                                        statusText = "Yetki bekleniyor…"
                                    )
                                } else {
                                    // Public key wasn't trusted yet; send ADB-formatted pubkey once
                                    val pubBytes = encodeAdbPublicKey(kp.public as RSAPublicKey, "paddesk@mipad6")
                                    writePacket(outStream, A_AUTH, AUTH_RSAPUBLICKEY, 0, pubBytes)
                                    _state.value = _state.value.copy(
                                        phase = AdbConnectionPhase.AWAITING_AUTH,
                                        statusText = "Tablette RSA anahtarını onaylayın…"
                                    )
                                    // Allow user extra time to tap Allow if prompted
                                    s.soTimeout = 30_000
                                }
                            } else {
                                error("Beklenmeyen AUTH yanıtı: ${pkt.arg0}")
                            }
                        }
                        else -> error("ADB el sıkışma hatası: 0x${pkt.command.toString(16)}")
                    }
                }
                error("ADB kimlik doğrulaması zaman aşımına uğradı.")
            }.onFailure { err ->
                closeInternal()
                val msg = when {
                    err.message?.contains("ECONNREFUSED", ignoreCase = true) == true ->
                        "$cleanHost:$port bağlantıyı reddetti. 'adb tcpip 5555' veya Kablosuz Hata Ayıklama'nın açık olduğundan emin olun."
                    else -> err.message ?: "ADB bağlantısı başarısız"
                }
                _state.value = _state.value.copy(
                    phase = AdbConnectionPhase.ERROR,
                    host = cleanHost,
                    port = port,
                    statusText = "Bağlantı hatası",
                    lastError = msg
                )
            }
        }
    }

    suspend fun disconnect() = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            closeInternal()
            _state.value = _state.value.copy(
                phase = AdbConnectionPhase.DISCONNECTED,
                statusText = "Bağlı değil",
                lastError = null
            )
        }
    }

    fun isConnected(): Boolean = _state.value.isConnected && socket?.isClosed == false

    suspend fun runShell(command: String): ShellResult = withContext(Dispatchers.IO) {
        ioMutex.withLock {
            val inStream = input
            val outStream = output
            val s = socket
            if (inStream == null || outStream == null || s == null || s.isClosed) {
                return@withLock ShellResult(-1, "", "Kablosuz ADB bağlı değil", usedShizuku = false)
            }
            return@withLock runCatching {
                s.soTimeout = SO_TIMEOUT_MS
                val localId = localIdCounter.getAndIncrement()
                val wrappedCmd = "{ $command\n}; printf '\\n${EXIT_MARKER}%d\\n' $?"
                val dest = "shell:$wrappedCmd\u0000".toByteArray(Charsets.UTF_8)
                writePacket(outStream, A_OPEN, localId, 0, dest)

                var remoteId = 0
                val outBuf = ByteArrayOutputStream()
                var done = false
                var guard = 0
                while (!done && guard < 2000) {
                    guard++
                    val pkt = readPacket(inStream)
                    when (pkt.command) {
                        A_OKAY -> {
                            if (pkt.arg1 == localId) remoteId = pkt.arg0
                        }
                        A_WRTE -> {
                            if (pkt.arg1 == localId) {
                                outBuf.write(pkt.payload)
                                val replyRemote = if (remoteId != 0) remoteId else pkt.arg0
                                writePacket(outStream, A_OKAY, localId, replyRemote, ByteArray(0))
                            }
                        }
                        A_CLSE -> {
                            if (pkt.arg1 == localId || pkt.arg0 == remoteId) {
                                if (remoteId != 0 || pkt.arg0 != 0) {
                                    writePacket(outStream, A_CLSE, localId, if (remoteId != 0) remoteId else pkt.arg0, ByteArray(0))
                                }
                                done = true
                            }
                        }
                        A_SYNC -> Unit
                        else -> Unit
                    }
                }
                val raw = outBuf.toString(Charsets.UTF_8.name())
                parseShellResponse(raw)
            }.getOrElse { err ->
                closeInternal()
                _state.value = _state.value.copy(
                    phase = AdbConnectionPhase.ERROR,
                    statusText = "Bağlantı koptu",
                    lastError = err.message
                )
                ShellResult(-1, "", "ADB hatası: ${err.message}", usedShizuku = false, backend = ShellBackendType.WIRELESS_ADB)
            }
        }
    }

    private fun closeInternal() {
        runCatching { input?.close() }
        runCatching { output?.close() }
        runCatching { socket?.close() }
        input = null
        output = null
        socket = null
    }

    private data class AdbPacket(
        val command: Int,
        val arg0: Int,
        val arg1: Int,
        val payload: ByteArray
    )

    private fun writePacket(out: BufferedOutputStream, cmd: Int, arg0: Int, arg1: Int, data: ByteArray) {
        var checksum = 0
        for (b in data) {
            checksum += (b.toInt() and 0xFF)
        }
        val header = ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN).apply {
            putInt(cmd)
            putInt(arg0)
            putInt(arg1)
            putInt(data.size)
            putInt(checksum)
            putInt(cmd xor -1)
        }.array()
        out.write(header)
        if (data.isNotEmpty()) out.write(data)
        out.flush()
    }

    private fun readPacket(inStream: DataInputStream): AdbPacket {
        val headerBytes = ByteArray(24)
        inStream.readFully(headerBytes)
        val bb = ByteBuffer.wrap(headerBytes).order(ByteOrder.LITTLE_ENDIAN)
        val cmd = bb.int
        val arg0 = bb.int
        val arg1 = bb.int
        val len = bb.int
        bb.int // checksum
        bb.int // magic
        val safeLen = len.coerceIn(0, MAX_PAYLOAD)
        val payload = ByteArray(safeLen)
        if (safeLen > 0) inStream.readFully(payload)
        return AdbPacket(cmd, arg0, arg1, payload)
    }

    internal fun parseShellResponse(raw: String): ShellResult {
        val lines = raw.replace("\r\n", "\n").trimEnd().lines()
        val markerIdx = lines.indexOfLast { it.trim().startsWith(EXIT_MARKER) }
        val parsedRc = if (markerIdx >= 0) {
            lines[markerIdx].trim().removePrefix(EXIT_MARKER).trim().toIntOrNull() ?: 0
        } else {
            0
        }
        val cleanedOut = if (markerIdx >= 0) {
            lines.subList(0, markerIdx).joinToString("\n").trimEnd()
        } else {
            raw.trimEnd()
        }
        val looksLikeError = cleanedOut.contains("Unknown option:", ignoreCase = true) ||
            cleanedOut.contains("SecurityException", ignoreCase = true) ||
            cleanedOut.contains("Error type ", ignoreCase = true)
        val finalExit = if (parsedRc == 0 && looksLikeError) 1 else parsedRc
        val stderrText = if (finalExit != 0) cleanedOut.lines().takeLast(3).joinToString(" ") else ""
        return ShellResult(
            exitCode = finalExit,
            stdout = cleanedOut,
            stderr = stderrText,
            usedShizuku = false,
            backend = ShellBackendType.WIRELESS_ADB
        )
    }

    internal fun signDigestInfo(privateKey: java.security.PrivateKey, token: ByteArray): ByteArray {
        // Android adbd sends an already-computed 20-byte SHA-1 token.
        // Using SHA1withRSA would double-hash it and cause auth rejection!
        val digestInfo = SHA1_DIGEST_INFO_PREFIX + token
        val sig = Signature.getInstance("NONEwithRSA")
        sig.initSign(privateKey)
        sig.update(digestInfo)
        return sig.sign()
    }

    private fun signToken(kp: KeyPair, token: ByteArray): ByteArray =
        signDigestInfo(kp.private, token)

    /**
     * Converts a Java RSAPublicKey into Android ADB's base64 `adb_public_key` format.
     */
    private fun encodeAdbPublicKey(pub: RSAPublicKey, comment: String): ByteArray {
        val r32 = BigInteger.ONE.shiftLeft(32)
        val n = pub.modulus
        val n0inv = r32.subtract(n.mod(r32).modInverse(r32)).toInt()
        val rr = BigInteger.ONE.shiftLeft(4096).mod(n)

        val buf = ByteBuffer.allocate(4 + 4 + 256 + 256 + 4).order(ByteOrder.LITTLE_ENDIAN)
        buf.putInt(64) // 2048-bit modulus in 32-bit words
        buf.putInt(n0inv)
        buf.put(toLittleEndian256(n))
        buf.put(toLittleEndian256(rr))
        buf.putInt(pub.publicExponent.toInt())

        val b64 = Base64.encodeToString(buf.array(), Base64.NO_WRAP)
        return "$b64 $comment\u0000".toByteArray(Charsets.UTF_8)
    }

    private fun toLittleEndian256(value: BigInteger): ByteArray {
        val raw = value.toByteArray()
        val le = ByteArray(256)
        var outIdx = 0
        for (i in raw.lastIndex downTo 0) {
            if (outIdx >= 256) break
            le[outIdx++] = raw[i]
        }
        return le
    }

    private fun computeFingerprint(pub: RSAPublicKey): String {
        val md = MessageDigest.getInstance("SHA-256").digest(pub.encoded)
        return md.take(6).joinToString(":") { "%02X".format(it) }
    }

    private fun loadOrCreateKeyPair(filesDir: File): KeyPair {
        val dir = File(filesDir, "adb").apply { mkdirs() }
        val privFile = File(dir, "adbkey.pk8")
        val pubFile = File(dir, "adbkey.x509")
        if (privFile.exists() && pubFile.exists()) {
            val loaded = runCatching {
                val kf = KeyFactory.getInstance("RSA")
                val priv = kf.generatePrivate(PKCS8EncodedKeySpec(privFile.readBytes()))
                val pub = kf.generatePublic(X509EncodedKeySpec(pubFile.readBytes()))
                KeyPair(pub, priv)
            }.getOrNull()
            if (loaded != null) return loaded
        }
        val gen = KeyPairGenerator.getInstance("RSA")
        gen.initialize(2048)
        val kp = gen.generateKeyPair()
        runCatching {
            privFile.writeBytes(kp.private.encoded)
            pubFile.writeBytes(kp.public.encoded)
        }
        return kp
    }
}
