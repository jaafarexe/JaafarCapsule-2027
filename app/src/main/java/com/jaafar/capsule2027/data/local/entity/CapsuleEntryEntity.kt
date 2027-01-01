package com.jaafar.capsule2027.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "capsule_entries")
data class CapsuleEntryEntity(
    @PrimaryKey
    val dateKey: String,           // ISO-8601 local date: "2027-01-01" .. "2027-12-31"
    val year: Int = 2027,
    val dayOfYear: Int,            // 1..365
    val fileName: String,          // Encrypted internal basename only: "2027-01-01.enc"
    val fileSizeBytes: Long,
    val durationMs: Long,          // Target ~1000ms
    val codec: String,             // "H264" or "HEVC"
    val isEncrypted: Boolean = true,
    val mood: String,              // Enum name: "HAPPY", "EXCITED", etc.
    val note: String,              // Single-line Arabic reflection (max 140 chars)
    val cameraLens: String,        // "FRONT" or "BACK"
    val recordedAtEpochMs: Long,
    val elapsedRealtimeMs: Long,
    val isUploaded: Boolean = false // Always false (100% offline)
)
