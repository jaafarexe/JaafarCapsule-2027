package com.jaafar.capsule2027.data.vault

import android.os.SystemClock
import androidx.room.withTransaction
import com.jaafar.capsule2027.BuildConfig
import com.jaafar.capsule2027.core.clock.VaultClock
import com.jaafar.capsule2027.data.local.CapsuleDatabase
import com.jaafar.capsule2027.data.local.dao.CapsuleDao
import com.jaafar.capsule2027.data.local.entity.CapsuleEntryEntity
import com.jaafar.capsule2027.data.preferences.SettingsRepository
import com.jaafar.capsule2027.domain.model.CapsuleMetadata
import com.jaafar.capsule2027.domain.model.Mood
import com.jaafar.capsule2027.domain.model.UnlockedCapsuleClip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single public vault boundary preserving compile-time domain separation:
 * - Pre-unlock APIs emit CapsuleMetadata ONLY (zero filePath, zero Uri).
 * - Post-unlock APIs enforce VaultLockGuard.requireUnlocked() and decrypt strictly into cache/recap_work/.
 */
@Singleton
class VaultRepository @Inject constructor(
    private val database: CapsuleDatabase,
    private val dao: CapsuleDao,
    private val cryptoManager: VaultCryptoManager,
    private val storageManager: VaultStorageManager,
    private val lockGuard: VaultLockGuard,
    private val clock: VaultClock,
    private val settingsRepository: SettingsRepository
) {
    fun observeAllMetadata(): Flow<List<CapsuleMetadata>> =
        dao.observeAll().map { rows -> rows.map(::toSafeMetadata) }

    fun observeTotalSizeBytes(): Flow<Long> = dao.observeTotalSizeBytes()

    fun observeCount(): Flow<Int> = dao.observeCount()

    suspend fun getTodayMetadata(): CapsuleMetadata? {
        val zone = resolveZone()
        val today = clock.trustedNow(zone).toLocalDate()
        val row = dao.getByDate(today.toString()) ?: return null
        return toSafeMetadata(row)
    }

    suspend fun hasRecordedToday(): Boolean = getTodayMetadata() != null

    suspend fun sealPendingCapture(
        mood: Mood,
        note: String,
        durationMs: Long,
        codec: String,
        cameraLens: String
    ): CapsuleMetadata = withContext(Dispatchers.IO) {
        val pendingFile = storageManager.pendingCaptureFile()
        require(pendingFile.exists() && pendingFile.length() > 0L) {
            "Pending capture file missing"
        }

        val zone = resolveZone()
        val now = clock.trustedNow(zone)
        val dateKey = now.toLocalDate().toString()
        val encTmp = storageManager.tempEncryptedFileFor(dateKey)
        val encDest = storageManager.encryptedFileFor(dateKey)
        val sanitizedNote = note.trim().replace("\n", " ").take(140)

        try {
            cryptoManager.encryptFile(pendingFile, encTmp)
            storageManager.atomicMove(encTmp, encDest)

            val entity = CapsuleEntryEntity(
                dateKey = dateKey,
                year = now.year,
                dayOfYear = now.dayOfYear.coerceIn(1, 365),
                fileName = encDest.name,
                fileSizeBytes = encDest.length(),
                durationMs = durationMs.coerceAtMost(1000L),
                codec = codec,
                isEncrypted = true,
                mood = mood.name,
                note = sanitizedNote,
                cameraLens = cameraLens,
                recordedAtEpochMs = now.toInstant().toEpochMilli(),
                elapsedRealtimeMs = SystemClock.elapsedRealtime(),
                isUploaded = false
            )
            database.withTransaction {
                dao.upsert(entity)
            }
            toSafeMetadata(entity)
        } finally {
            if (encTmp.exists()) encTmp.delete()
            storageManager.shredAndDelete(pendingFile)
        }
    }

    /**
     * UNLOCKED ONLY: Decrypts clips strictly into ephemeral cache/recap_work/.
     */
    suspend fun getUnlockedClips(): List<UnlockedCapsuleClip> = withContext(Dispatchers.IO) {
        lockGuard.requireUnlocked()
        val rows = dao.getAll()
        val clips = mutableListOf<UnlockedCapsuleClip>()
        for (row in rows) {
            val enc = File(storageManager.vaultDir, row.fileName)
            if (!enc.exists()) continue
            val tempOut = storageManager.recapWorkFile("${row.dateKey}.mp4")
            if (!tempOut.exists()) {
                cryptoManager.decryptFile(enc, tempOut)
            }
            clips.add(
                UnlockedCapsuleClip(
                    dateKey = row.dateKey,
                    dayOfYear = row.dayOfYear,
                    mood = Mood.fromKey(row.mood),
                    note = row.note,
                    decryptedFile = tempOut,
                    recordedAtEpochMs = row.recordedAtEpochMs
                )
            )
        }
        clips
    }

    suspend fun getUnlockedClipForDate(dateKey: String): UnlockedCapsuleClip? = withContext(Dispatchers.IO) {
        lockGuard.requireUnlocked()
        val row = dao.getByDate(dateKey) ?: return@withContext null
        val enc = File(storageManager.vaultDir, row.fileName)
        if (!enc.exists()) return@withContext null
        val tempOut = storageManager.recapWorkFile("preview_${row.dateKey}.mp4")
        cryptoManager.decryptFile(enc, tempOut)
        UnlockedCapsuleClip(
            dateKey = row.dateKey,
            dayOfYear = row.dayOfYear,
            mood = Mood.fromKey(row.mood),
            note = row.note,
            decryptedFile = tempOut,
            recordedAtEpochMs = row.recordedAtEpochMs
        )
    }

    suspend fun getAllMetadataUnlocked(): List<CapsuleMetadata> {
        lockGuard.requireUnlocked()
        return dao.getAll().map(::toSafeMetadata)
    }

    suspend fun shredRecapWork() {
        storageManager.cleanupRecapWorkDir()
    }

    fun getRecapOutputFile(): File = storageManager.recapOutputFile()

    /**
     * DEBUG-ONLY QA seeder (no-op in release builds). Inserts 5 encrypted metadata entries
     * with small valid synthetic encrypted blobs so unlocked UI & timeline can be exercised.
     */
    suspend fun seedDebugDemoEntries() = withContext(Dispatchers.IO) {
        if (!BuildConfig.ALLOW_DEBUG_UNLOCK) return@withContext
        val samples = listOf(
            Triple("2027-01-01", Mood.EXCITED, "بداية سنة جديدة ومشروع كبسولة 2027"),
            Triple("2027-01-02", Mood.CALM, "قهوة الصباح بهدوء والجو لطيف بدمشق"),
            Triple("2027-01-03", Mood.PROUD, "أنجزت خطوة مهمة كنت مؤجلها من فترة"),
            Triple("2027-01-04", Mood.TIRED, "يوم طويل لكنه مليان تعلّم وامتنان"),
            Triple("2027-01-05", Mood.HAPPY, "ضحكة حلوة مع العيلة بتغيّر المزاج كله")
        )
        samples.forEachIndexed { idx, (dateKey, mood, note) ->
            val tmpPlain = storageManager.recapWorkFile("seed_$idx.bin")
            tmpPlain.writeBytes(ByteArray(4096) { (it * 31 + idx).toByte() })
            val encTmp = storageManager.tempEncryptedFileFor(dateKey)
            val encDest = storageManager.encryptedFileFor(dateKey)
            try {
                cryptoManager.encryptFile(tmpPlain, encTmp)
                storageManager.atomicMove(encTmp, encDest)
                val parsed = LocalDate.parse(dateKey)
                dao.upsert(
                    CapsuleEntryEntity(
                        dateKey = dateKey,
                        year = parsed.year,
                        dayOfYear = parsed.dayOfYear,
                        fileName = encDest.name,
                        fileSizeBytes = encDest.length(),
                        durationMs = 1000L,
                        codec = "H264",
                        isEncrypted = true,
                        mood = mood.name,
                        note = note,
                        cameraLens = if (idx % 2 == 0) "BACK" else "FRONT",
                        recordedAtEpochMs = System.currentTimeMillis() - (5 - idx) * 86_400_000L,
                        elapsedRealtimeMs = SystemClock.elapsedRealtime(),
                        isUploaded = false
                    )
                )
            } finally {
                storageManager.shredAndDelete(tmpPlain)
                if (encTmp.exists()) encTmp.delete()
            }
        }
    }

    private suspend fun resolveZone(): ZoneId {
        val id = settingsRepository.settingsFlow.first().timezoneId
        return try {
            ZoneId.of(id)
        } catch (_: Throwable) {
            ZoneId.of("Asia/Damascus")
        }
    }

    private fun toSafeMetadata(row: CapsuleEntryEntity): CapsuleMetadata = CapsuleMetadata(
        dateKey = row.dateKey,
        dayOfYear = row.dayOfYear,
        recorded = true,
        mood = Mood.fromKey(row.mood),
        notePreview = row.note.takeIf { it.isNotBlank() }
    )
}
