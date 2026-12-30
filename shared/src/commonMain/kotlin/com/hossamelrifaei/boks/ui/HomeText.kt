package com.hossamelrifaei.boks.ui

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/** The date where the phone is. */
@OptIn(ExperimentalTime::class)
internal fun today(): LocalDate =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

/** True for anything overdue or due within a week. */
internal fun isDueSoon(dueOn: String?, today: LocalDate = today()): Boolean =
    dueOn != null && LocalDate.parse(dueOn) <= today.plus(7, DateTimeUnit.DAY)

/** The first name. People who typed their email as a name see the part before the @. */
internal fun firstName(name: String) =
    name.trim().substringBefore(' ').substringBefore('@')

/** For example "BM" for "Badr Mohamed". */
internal fun initials(name: String): String {
    val words = name.split(' ').filter { it.isNotBlank() }
    return listOfNotNull(words.firstOrNull(), words.drop(1).lastOrNull())
        .joinToString("") { it.take(1).uppercase() }
}
