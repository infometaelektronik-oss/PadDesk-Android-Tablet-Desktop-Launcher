package com.example.data

import android.content.Context
import android.content.Intent
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class FileEntry(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long
)

class FileRepository(private val context: Context) {

    fun getRootDirectory(): File {
        val base = context.getExternalFilesDir(null) ?: context.filesDir
        return File(base, "PadDesk").apply { mkdirs() }
    }

    fun getDesktopDirectory(): File =
        File(getRootDirectory(), "Masaüstü").apply { mkdirs() }

    fun getDocumentsDirectory(): File =
        File(getRootDirectory(), "Belgeler").apply { mkdirs() }

    fun getDownloadsDirectory(): File =
        File(getRootDirectory(), "İndirilenler").apply { mkdirs() }

    suspend fun listDirectory(dir: File): List<FileEntry> = withContext(Dispatchers.IO) {
        runCatching {
            if (!dir.exists()) dir.mkdirs()
            dir.listFiles()
                ?.map { f ->
                    FileEntry(
                        path = f.absolutePath,
                        name = f.name,
                        isDirectory = f.isDirectory,
                        sizeBytes = if (f.isFile) f.length() else 0L,
                        lastModified = f.lastModified()
                    )
                }
                ?.distinctBy { it.path }
                ?.sortedWith(compareByDescending<FileEntry> { it.isDirectory }.thenBy { it.name.lowercase() })
                ?: emptyList()
        }.getOrDefault(emptyList())
    }

    suspend fun createFolder(parent: File, name: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val safe = sanitizeName(name)
            val target = uniqueFile(parent, safe, "")
            if (!target.mkdirs()) error("Klasör oluşturulamadı")
            target
        }
    }

    suspend fun createTextFile(parent: File, name: String, content: String = ""): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val clean = sanitizeName(name).removeSuffix(".txt")
                val target = uniqueFile(parent, clean, ".txt")
                target.writeText(content)
                target
            }
        }

    suspend fun createZipArchive(parent: File, name: String, sources: List<File> = emptyList()): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                val clean = sanitizeName(name).removeSuffix(".zip")
                val target = uniqueFile(parent, clean, ".zip")
                ZipOutputStream(FileOutputStream(target)).use { zos ->
                    if (sources.isEmpty()) {
                        zos.putNextEntry(ZipEntry("README.txt"))
                        zos.write("PadDesk Arşiv\n".toByteArray())
                        zos.closeEntry()
                    } else {
                        sources.filter { it.exists() }.forEach { src ->
                            addToZip(zos, src, src.name)
                        }
                    }
                }
                target
            }
        }

    private fun addToZip(zos: ZipOutputStream, file: File, entryName: String) {
        if (file.isDirectory) {
            file.listFiles()?.forEach { child ->
                addToZip(zos, child, "$entryName/${child.name}")
            }
            return
        }
        zos.putNextEntry(ZipEntry(entryName))
        FileInputStream(file).use { it.copyTo(zos) }
        zos.closeEntry()
    }

    suspend fun rename(file: File, newName: String): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val dest = File(file.parentFile ?: getRootDirectory(), sanitizeName(newName))
            if (!file.renameTo(dest)) error("Yeniden adlandırılamadı")
            dest
        }
    }

    suspend fun delete(file: File): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching { file.deleteRecursively() }
    }

    suspend fun copyTo(source: File, targetDir: File): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            if (!targetDir.exists()) targetDir.mkdirs()
            val baseName = if (source.isDirectory) source.name else source.nameWithoutExtension
            val ext = if (source.isDirectory || source.extension.isBlank()) "" else ".${source.extension}"
            val dest = uniqueFile(targetDir, baseName, ext)
            if (source.isDirectory) {
                source.copyRecursively(dest, overwrite = false)
            } else {
                source.copyTo(dest, overwrite = false)
            }
            dest
        }
    }

    fun openWithSystem(file: File): Boolean = runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val ext = file.extension.lowercase()
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, file.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    }.getOrDefault(false)

    private fun sanitizeName(raw: String): String =
        raw.trim().replace(Regex("[/\\\\:*?\"<>|]"), "_").ifBlank { "Yeni Öğe" }

    private fun uniqueFile(parent: File, base: String, ext: String): File {
        var candidate = File(parent, "$base$ext")
        var idx = 1
        while (candidate.exists()) {
            candidate = File(parent, "$base ($idx)$ext")
            idx++
        }
        return candidate
    }
}
