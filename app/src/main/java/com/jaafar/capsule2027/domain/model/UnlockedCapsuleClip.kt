package com.jaafar.capsule2027.domain.model

import java.io.File

/**
 * Post-unlock ONLY model emitted exclusively by VaultRepository after
 * VaultLockGuard.requireUnlocked() passes.
 * decryptedFile always points inside cacheDir/recap_work/ and is shredded after use.
 */
data class UnlockedCapsuleClip(
    val dateKey: String,
    val dayOfYear: Int,
    val mood: Mood,
    val note: String,
    val decryptedFile: File,
    val recordedAtEpochMs: Long
)
