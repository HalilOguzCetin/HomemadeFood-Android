package com.homemadefood.app.ui.order

import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Backend'deki RequestedDeliveryAtUtc UTC olarak saklanır.
 * UTC veya UTC offset içeren ISO-8601 değeri Türkiye saatine çevrilir.
 * MySQL datetime(6) timezone taşımadığı için offsetsiz değerler UTC kabul edilir.
 * Tarih yoksa/geçersizse eski siparişlerde planlı teslimat alanı gösterilmez.
 */
internal fun formatRequestedDeliveryAtTurkeyTime(
    requestedDeliveryAtUtc: String?
): String? {
    val raw = requestedDeliveryAtUtc
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: return null

    val instant = runCatching {
        Instant.parse(raw)
    }.recoverCatching {
        OffsetDateTime.parse(raw).toInstant()
    }.recoverCatching {
        LocalDateTime.parse(raw).toInstant(ZoneOffset.UTC)
    }.getOrNull() ?: return null

    val turkishDateTime = DateTimeFormatter.ofPattern(
        "dd MMMM yyyy, HH:mm",
        Locale.forLanguageTag("tr-TR")
    )

    return turkishDateTime.format(
        instant.atZone(ZoneId.of("Europe/Istanbul"))
    )
}
