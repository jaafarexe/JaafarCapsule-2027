package com.jaafar.capsule2027.data.recap

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.jaafar.capsule2027.data.vault.VaultLockGuard
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Exports finalized recap MP4 to Movies/JaafarCapsule2027/.
 * Strictly gated behind VaultLockGuard.requireUnlocked() so zero gallery export
 * can ever happen before 2028-01-01 00:00 Asia/Damascus.
 */
@Singleton
class GalleryExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val lockGuard: VaultLockGuard
) {
    suspend fun exportRecapToGallery(recapFile: File): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            lockGuard.requireUnlocked()
            require(recapFile.exists() && recapFile.length() > 0L) {
                "Recap file does not exist"
            }

            val resolver = context.contentResolver
            val displayName = "JaafarCapsule_2027_Recap.mp4"
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(
                        MediaStore.Video.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_MOVIES}/JaafarCapsule2027"
                    )
                    put(MediaStore.Video.Media.IS_PENDING, 1)
                }
            }

            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("MediaStore insert returned null")

            try {
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(recapFile).use { inp -> inp.copyTo(out) }
                } ?: error("Unable to open MediaStore output stream")

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear()
                    values.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                }
            } catch (t: Throwable) {
                resolver.delete(uri, null, null)
                throw t
            }
            displayName
        }
    }
}
