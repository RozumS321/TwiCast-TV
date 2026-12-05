package app.twicast.tv.core.designsystem.theme

import java.time.LocalDate
import java.time.Month

private const val LastJanuaryDay = 14

/**
 * Canvas "Новый год": the garland, the snow and the hat on the logo turn themselves on for all of December and
 * until 14 January. They cost next to nothing to draw, so weak boxes get them too.
 */
fun isFestiveSeason(date: LocalDate): Boolean =
    date.month == Month.DECEMBER ||
        (date.month == Month.JANUARY && date.dayOfMonth <= LastJanuaryDay)
