package com.example.domain.time

import com.example.domain.model.Weekday
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

/**
 * Device-timezone-aware calendar and civil date/time utilities (API 24+ compatible).
 * Uses pure civil EpochDay arithmetic for calendar day deltas so 23h/25h DST transitions
 * and timezone shifts never cause off-by-one counts.
 */
object AppTimeZone {
  fun defaultZone(): TimeZone = TimeZone.getDefault()

  fun calendar(
    epochMillis: Long? = null,
    zone: TimeZone = defaultZone(),
  ): GregorianCalendar =
    GregorianCalendar(zone).apply {
      isLenient = false
      if (epochMillis != null) {
        timeInMillis = epochMillis
      }
    }

  fun millisUntilNextMidnight(
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = defaultZone(),
  ): Long {
    val tomorrowStart = IstDate.today(nowMillis, zone).plusDays(1).toEpochMillis(0, 0, zone)
    return (tomorrowStart - nowMillis).coerceAtLeast(1_000L)
  }
}

/**
 * Legacy accessor preserved for source compatibility across callers; delegates to device timezone.
 */
object IstTimeZone {
  val zone: TimeZone
    get() = AppTimeZone.defaultZone()

  fun calendar(
    epochMillis: Long? = null,
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): GregorianCalendar = AppTimeZone.calendar(epochMillis, zone)
}

data class IstDate(
  val year: Int,
  val month: Int, // 1..12
  val day: Int, // 1..31
) : Comparable<IstDate> {

  init {
    require(month in 1..12) { "Invalid month: $month" }
    val maxDay = lastDayOfMonth(year, month)
    require(day in 1..maxDay) { "Invalid day $day for $year-$month" }
  }

  override fun compareTo(other: IstDate): Int {
    if (year != other.year) return year.compareTo(other.year)
    if (month != other.month) return month.compareTo(other.month)
    return day.compareTo(other.day)
  }

  /**
   * Pure proleptic Gregorian civil day number (1970-01-01 == 0) via Howard Hinnant's algorithm.
   * Immune to DST length variations or timezone offset changes.
   */
  fun toEpochDay(): Long {
    var y = year.toLong()
    val m = month.toLong()
    val d = day.toLong()
    y -= if (m <= 2L) 1L else 0L
    val era = Math.floorDiv(y, 400L)
    val yoe = y - era * 400L
    val doy = (153L * (m + if (m > 2L) -3L else 9L) + 2L) / 5L + d - 1L
    val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
    return era * 146097L + doe - 719468L
  }

  fun weekday(zone: TimeZone = AppTimeZone.defaultZone()): Weekday {
    val cal = toCalendar(12, 0, zone)
    return Weekday.fromCalendarDayOfWeek(cal.get(Calendar.DAY_OF_WEEK))
  }

  fun plusDays(days: Int): IstDate {
    val cal =
      GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 12)
        add(Calendar.DAY_OF_MONTH, days)
      }
    return IstDate(
      year = cal.get(Calendar.YEAR),
      month = cal.get(Calendar.MONTH) + 1,
      day = cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun plusMonthsClamped(months: Int): IstDate {
    val totalMonths = (year * 12 + (month - 1)) + months
    val targetYear = Math.floorDiv(totalMonths, 12)
    val targetMonth = Math.floorMod(totalMonths, 12) + 1
    val clampedDay = day.coerceAtMost(lastDayOfMonth(targetYear, targetMonth))
    return IstDate(targetYear, targetMonth, clampedDay)
  }

  fun plusYearsClamped(years: Int): IstDate {
    val targetYear = year + years
    val clampedDay = day.coerceAtMost(lastDayOfMonth(targetYear, month))
    return IstDate(targetYear, month, clampedDay)
  }

  fun daysUntil(other: IstDate): Int = (other.toEpochDay() - this.toEpochDay()).toInt()

  fun formatShort(): String = "$day ${MONTH_NAMES[month - 1]} $year"

  fun formatWithWeekday(): String = "${weekday().shortLabel}, ${formatShort()}"

  fun formatCompactWithWeekday(referenceYear: Int = today().year): String =
    if (year == referenceYear) {
      "${weekday().shortLabel}, $day ${MONTH_NAMES[month - 1]}"
    } else {
      "${weekday().shortLabel}, $day ${MONTH_NAMES[month - 1]} $year"
    }

  fun formatMonthYearFull(): String = "${FULL_MONTH_NAMES[month - 1]} $year"

  fun formatDayMonth(): String = "$day ${MONTH_NAMES[month - 1]}"

  fun toEpochMillis(
    hour: Int,
    minute: Int,
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): Long = toCalendar(hour, minute, zone).timeInMillis

  private fun toCalendar(
    hour: Int,
    minute: Int,
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): GregorianCalendar =
    GregorianCalendar(zone).apply {
      clear()
      set(Calendar.YEAR, year)
      set(Calendar.MONTH, month - 1)
      set(Calendar.DAY_OF_MONTH, day)
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

  companion object {
    private val MONTH_NAMES =
      listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    private val FULL_MONTH_NAMES =
      listOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
      )

    fun today(
      nowMillis: Long = System.currentTimeMillis(),
      zone: TimeZone = AppTimeZone.defaultZone(),
    ): IstDate = fromEpochMillis(nowMillis, zone)

    fun fromEpochMillis(
      epochMillis: Long,
      zone: TimeZone = AppTimeZone.defaultZone(),
    ): IstDate {
      val cal = AppTimeZone.calendar(epochMillis, zone)
      return IstDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH),
      )
    }

    fun isLeapYear(year: Int): Boolean =
      (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun lastDayOfMonth(year: Int, month: Int): Int =
      when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> error("Invalid month: $month")
      }
  }
}

data class IstTime(
  val hour: Int, // 0..23
  val minute: Int, // 0..59
) : Comparable<IstTime> {

  init {
    require(hour in 0..23) { "Invalid hour: $hour" }
    require(minute in 0..59) { "Invalid minute: $minute" }
  }

  override fun compareTo(other: IstTime): Int {
    if (hour != other.hour) return hour.compareTo(other.hour)
    return minute.compareTo(other.minute)
  }

  fun format12Hour(): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val displayHour =
      when (val h = hour % 12) {
        0 -> 12
        else -> h
      }
    return "%d:%02d %s".format(displayHour, minute, amPm)
  }

  companion object {
    fun fromEpochMillis(
      epochMillis: Long,
      zone: TimeZone = AppTimeZone.defaultZone(),
    ): IstTime {
      val cal = AppTimeZone.calendar(epochMillis, zone)
      return IstTime(
        hour = cal.get(Calendar.HOUR_OF_DAY),
        minute = cal.get(Calendar.MINUTE),
      )
    }
  }
}

data class IstDateTime(
  val date: IstDate,
  val time: IstTime,
) : Comparable<IstDateTime> {

  fun toEpochMillis(zone: TimeZone = AppTimeZone.defaultZone()): Long =
    date.toEpochMillis(time.hour, time.minute, zone)

  override fun compareTo(other: IstDateTime): Int {
    val dateCmp = date.compareTo(other.date)
    if (dateCmp != 0) return dateCmp
    return time.compareTo(other.time)
  }

  companion object {
    fun fromEpochMillis(
      epochMillis: Long,
      zone: TimeZone = AppTimeZone.defaultZone(),
    ): IstDateTime =
      IstDateTime(
        date = IstDate.fromEpochMillis(epochMillis, zone),
        time = IstTime.fromEpochMillis(epochMillis, zone),
      )
  }
}
