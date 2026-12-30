package com.hossamelrifaei.boks.ui

import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

private const val SQM_PER_SQFT = 0.09290304

// "1250000.50" or "1,250,000.50". A comma anywhere else is refused, because
// in some countries "1,5" means one and a half.
private val AMOUNT = Regex("""^(\d{1,15}|\d{1,3}(,\d{3}){1,4})(\.\d{1,3})?$""")

/** Turns digits from an Arabic keyboard into 0-9 and drops spaces. */
private fun plainDigits(typed: String) = buildString {
    for (char in typed) {
        val digit = char.digitToIntOrNull()
        when {
            digit != null -> append(digit)
            char == '٫' -> append('.')
            char == '٬' -> append(',')
            !char.isWhitespace() -> append(char)
        }
    }
}

/** The amount as the server wants it, or null when it is not a valid amount. */
internal fun parseMoney(typed: String): String? {
    val text = plainDigits(typed)
    if (!AMOUNT.matches(text)) return null
    return text.replace(",", "").takeIf { thousandths(it) > 0 }
}

/** Whole square feet to square metres with two decimals, or null. */
internal fun sqftToSqm(typed: String): String? {
    val text = plainDigits(typed).replace(",", "")
    if (text.length > 9) return null
    val sqft = text.toLongOrNull()?.takeIf { it > 0 } ?: return null
    val hundredths = (sqft * SQM_PER_SQFT * 100).roundToLong()
    return "${hundredths / 100}.${(hundredths % 100).toString().padStart(2, '0')}"
}

internal fun sqmToSqft(sqm: String): Long = (sqm.toDouble() / SQM_PER_SQFT).roundToLong()

internal fun formatNumber(amount: String): String {
    val sign = if (amount.startsWith("-")) "-" else ""
    val whole = amount.removePrefix("-").substringBefore('.')
    val decimals = amount.substringAfter('.', "")
    val grouped = whole.reversed().chunked(3).joinToString(",").reversed()
    return sign + grouped + if (decimals.isEmpty()) "" else "." + decimals.padEnd(2, '0')
}

internal fun formatMoney(currency: String, amount: String) = "$currency ${formatNumber(amount)}"

/** For example "+AED 350,000 (+28.0%)". */
internal fun formatGain(currency: String, bought: String, now: String): String {
    val paid = thousandths(bought)
    val gain = thousandths(now) - paid
    val sign = if (gain < 0) "-" else "+"
    val size = abs(gain)
    val decimals = (size % 1000).toString().padStart(3, '0').trimEnd('0')
    val amount = (size / 1000).toString() + if (decimals.isEmpty()) "" else ".$decimals"
    val tenths = (size.toDouble() / paid * 1000).roundToLong()
    return "$sign${formatMoney(currency, amount)} ($sign${tenths / 10}.${tenths % 10}%)"
}

/** For example "+AED 350,000" or "-AED 500". */
internal fun formatChange(currency: String, amount: String) =
    if (amount.startsWith("-")) "-" + formatMoney(currency, amount.drop(1))
    else "+" + formatMoney(currency, amount)

/** Exact, unlike a Double. The server's largest amount still fits. */
private fun thousandths(amount: String): Long =
    amount.substringBefore('.').toLong() * 1000 +
        amount.substringAfter('.', "").padEnd(3, '0').take(3).toLong()

@OptIn(ExperimentalTime::class)
internal fun millisToDate(millis: Long): String =
    Instant.fromEpochMilliseconds(millis).toString().take(10)

@OptIn(ExperimentalTime::class)
internal fun dateToMillis(date: String): Long =
    Instant.parse("${date}T00:00:00Z").toEpochMilliseconds()

@OptIn(ExperimentalTime::class)
internal fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()
