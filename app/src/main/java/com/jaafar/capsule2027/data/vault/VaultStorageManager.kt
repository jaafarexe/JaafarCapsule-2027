package com.jaafar.capsule2027.data.vault

import android.content.Context
import android.os.StatFs
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Strictly manages app-private internal storage layout:
 * - files/vault/.nomedia + yyyy-MM-dd.enc (HARD INVARIANT #4: ZERO gallery leakage)
 * - files/temp/capture_pending.mp4 (ephemeral staging clip; shredded immediately after seal)
 * - files/recap/jaafarcapsule_2027_recap.mp4 (created ONLY after unlock)
 * - cache/recap_work/ (ephemeral streaming-decrypted clips; wiped aggressively)
 */
@Singleton
class VaultStorageManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val vaultDir: File get() = File(context.filesDir, "vault")
    val tempDir: File get() = File(context.filesDir, "temp")
    val recapDir: File get() = File(context.filesDir, "recap")
    val recapWorkDir: File get() = File(context.cacheDir, "recap_work")

    fun ensureVaultAndNoMedia() {
        if (!vaultDir.exists()) vaultDir.mkdirs()
        val noMedia = File(vaultDir, ".nomedia")
        if (!noMedia.exists()) {
            noMedia.createNewFile()
        }
    }

    fun pendingCaptureFile(): File {
        if (!tempDir.exists()) tempDir.mkdirs()
        return File(tempDir, "capture_pending.mp4")
    }

    fun encryptedFileFor(dateKey: String): File {
        ensureVaultAndNoMedia()
        return File(vaultDir, "$dateKey.enc")
    }

    fun tempEncryptedFileFor(dateKey: String): File {
        ensureVaultAndNoMedia()
        return File(vaultDir, "$dateKey.enc.tmp")
    }

    fun recapOutputFile(): File {
        if (!recapDir.exists()) recapDir.mkdirs()
        return File(recapDir, "jaafarcapsule_2027_recap.mp4")
    }

    fun recapWorkFile(name: String): File {
        if (!recapWorkDir.exists()) recapWorkDir.mkdirs()
        return File(recapWorkDir, name)
    }

    fun availableInternalBytes(): Long {
        return try {
            val stat = StatFs(context.filesDir.absolutePath)
            stat.availableBlocksLong * stat.blockSizeLong
        } catch (_: Throwable) {
            Long.MAX_VALUE
        }
    }

    suspend fun atomicMove(tmp: File, dest: File) = withContext(Dispatchers.IO) {
        if (dest.exists()) dest.delete()
        val renamed = tmp.renameTo(dest)
        if (!renamed) {
            tmp.copyTo(dest, overwrite = true)
            shredAndDelete(tmp)
        }
        dest.setReadable(false, false)
        dest.setWritable(false, false)
        dest.setReadable(true, true)
        dest.setWritable(true, true)
    }

    /**
     * Overwrites file content with zeroes (bounded to first 4 MB for speed) then unlinks it.
     */
    suspend fun shredAndDelete(file: File?) = withContext(Dispatchers.IO) {
        if (file == null || !file.exists()) return@withContext
        try {
            if (file.isFile) {
                val len = file.length().coerceAtMost(4L * 1024L * 1024L)
                if (len > 0L) {
                    RandomAccessFile(file, "rw").use { raf ->
                        val zeros = ByteArray(65_536)
                        var written = 0L
                        raf.seek(0L)
                        while (written < len) {
                            val toWrite = minOf(zeros.size.toLong(), len - written).toInt()
                            raf.write(zeros, 0, toWrite)
                            written += toWrite
                        }
                    }
                }
            }
        } catch (_: Throwable) {
            // Proceed to unlink regardless
        } finally {
            file.delete()
        }
    }

    suspend fun cleanupEphemeralDirs() = withContext(Dispatchers.IO) {
        listOf(tempDir, recapWorkDir).forEach { dir ->
            if (dir.exists()) {
                dir.listFiles()?.forEach { child ->
                    if (child.isDirectory) child.deleteRecursively() else shredAndDelete(child)
                }
            }
        }
    }

    suspend fun cleanupRecapWorkDir() = withContext(Dispatchers.IO) {
        if (recapWorkDir.exists()) {
            recapWorkDir.listFiles()?.forEach { child ->
                if (child.isDirectory) child.deleteRecursively() else shredAndDelete(child)
            }
        }
    }
}
