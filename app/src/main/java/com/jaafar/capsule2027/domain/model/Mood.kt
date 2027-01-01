package com.jaafar.capsule2027.domain.model

enum class Mood(
    val arabicLabel: String,
    val emoji: String,
    val valenceScore: Int,
    val accentHex: Long
) {
    HAPPY("سعيد", "😊", 5, 0xFF34D399),
    EXCITED("متحمس", "🤩", 5, 0xFFFBBF24),
    PROUD("فخور", "🥹", 4, 0xFFA78BFA),
    CALM("رايق", "😌", 4, 0xFF60A5FA),
    NEUTRAL("عادي", "😐", 3, 0xFF94A3B8),
    TIRED("تعبان", "😴", 2, 0xFF818CF8),
    STRESSED("متوتر", "😰", 2, 0xFFFB923C),
    SAD("حزين", "😢", 1, 0xFFF472B6);

    companion object {
        fun fromKey(key: String?): Mood = entries.firstOrNull { it.name == key } ?: NEUTRAL
    }
}
