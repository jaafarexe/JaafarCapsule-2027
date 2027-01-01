package com.jaafar.capsule2027.core.clock

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

interface VaultClock {
    suspend fun trustedNowInstant(): Instant
    suspend fun trustedNow(zoneId: ZoneId): ZonedDateTime
    suspend fun isForwardJumpDetected(): Boolean
}
