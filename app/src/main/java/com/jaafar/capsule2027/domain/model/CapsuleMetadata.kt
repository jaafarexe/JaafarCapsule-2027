package com.jaafar.capsule2027.domain.model

/**
 * HARD INVARIANT #3 (Compile-time domain separation):
 * Safe for ALL pre-unlock UI screens and ViewModels.
 * Contains ZERO file paths, ZERO file names, and ZERO URIs.
 */
data class CapsuleMetadata(
    val dateKey: String,
    val dayOfYear: Int,
    val recorded: Boolean,
    val mood: Mood?,
    val notePreview: String?
)
