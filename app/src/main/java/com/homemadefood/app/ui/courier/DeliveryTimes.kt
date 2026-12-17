package com.homemadefood.app.ui.courier

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

// MySQL UTC timestamps may arrive without a trailing Z.
fun deliveryInstant(value: String): Instant? = runCatching { Instant.parse(value) }.getOrNull()
    ?: runCatching { LocalDateTime.parse(value).toInstant(ZoneOffset.UTC) }.getOrNull()

fun deliveryLocalTime(value: String): String = deliveryInstant(value)?.let {
    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of("Europe/Istanbul")).format(it)
} ?: "Saat bilgisi alınamadı"

fun deliverySecondsRemaining(value: String, now: Instant = Instant.now()): Long =
    deliveryInstant(value)?.let { java.time.Duration.between(now, it).seconds.coerceAtLeast(0) } ?: 0
