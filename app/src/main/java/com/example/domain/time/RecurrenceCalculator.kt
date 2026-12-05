package com.example.domain.time

import com.example.domain.model.Reminder
import com.example.domain.model.ReminderBucket
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import com.example.domain.model.Weekday
import java.util.TimeZone

/**
 * Single pure recurrence, bucket classification, countdown, and calendar projection truth.
 * Shared identically by Home, Calendar, Editor preview, Widget, Alarms, Notifications, and UseCases.
 */
object RecurrenceCalculator {

  /**
   * Resolves the effective local time for a reminder (explicit time or user's configured default).
   */
  fun effectiveTime(reminder: Reminder, defaultHour: Int, defaultMinute: Int): IstTime =
    if (reminder.hasExplicitTime) {
      IstTime(reminder.hour, reminder.minute)
    } else {
      IstTime(defaultHour, defaultMinute)
    }

  /**
   * Single canonical pure function returning the next upcoming firing timestamp strictly in the
   * future (> [nowMillis]) for recurring reminders, or exact anchor timestamp for one-time reminders.
   */
  fun nextOccurrence(
    reminder: Reminder,
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = AppTimeZone.defaultZone(),
    defaultHour: Int = 9,
    defaultMinute: Int = 0,
  ): Long {
    val anchorDate = IstDate(reminder.anchorYear, reminder.anchorMonth, reminder.anchorDay)
    val time = effectiveTime(reminder, defaultHour, defaultMinute)
    val anchorMillis = IstDateTime(anchorDate, time).toEpochMillis(zone)
    if (reminder.repeatRule == RepeatRuleType.NONE) {
      return anchorMillis
    }
    return if (anchorMillis > nowMillis) {
      anchorMillis
    } else {
      computeNextOccurrenceEpochMillis(
        reminder = reminder,
        defaultHour = defaultHour,
        defaultMinute = defaultMinute,
        afterEpochMillis = nowMillis,
        zone = zone,
      )
    }
  }

  /**
   * Computes the initial occurrence epoch millis when creating or editing a reminder.
   * For recurring reminders whose anchor date is strictly before today in [zone] (e.g. birth year 1995),
   * advances to the first occurrence on or after today in [zone] while preserving rhythm and
   * keeping same-day date-only birthdays visible in Today.
   */
  fun computeInitialOccurrenceEpochMillis(
    reminder: Reminder,
    defaultHour: Int,
    defaultMinute: Int,
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): Long {
    val anchorDate = IstDate(reminder.anchorYear, reminder.anchorMonth, reminder.anchorDay)
    val today = IstDate.today(nowMillis, zone)
    if (reminder.repeatRule != RepeatRuleType.NONE) {
      if (anchorDate < today) {
        val startOfTodayMinusOne = today.toEpochMillis(0, 0, zone) - 1L
        return computeNextOccurrenceEpochMillis(
          reminder = reminder,
          defaultHour = defaultHour,
          defaultMinute = defaultMinute,
          afterEpochMillis = startOfTodayMinusOne,
          zone = zone,
        )
      }
      if (reminder.hasExplicitTime) {
        return nextOccurrence(
          reminder = reminder,
          nowMillis = nowMillis,
          zone = zone,
          defaultHour = defaultHour,
          defaultMinute = defaultMinute,
        )
      }
    }
    return computeNextOccurrenceEpochMillis(
      reminder = reminder,
      defaultHour = defaultHour,
      defaultMinute = defaultMinute,
      afterEpochMillis = null,
      zone = zone,
    )
  }

  /**
   * Computes the next occurrence epoch millis in [zone].
   *
   * If [afterEpochMillis] is null, returns the occurrence directly from the anchor date.
   * If [afterEpochMillis] is provided, returns the earliest occurrence strictly after [afterEpochMillis].
   */
  fun computeNextOccurrenceEpochMillis(
    reminder: Reminder,
    defaultHour: Int,
    defaultMinute: Int,
    afterEpochMillis: Long? = reminder.lastCompletedOccurrenceEpochMillis,
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): Long {
    val anchorDate = IstDate(reminder.anchorYear, reminder.anchorMonth, reminder.anchorDay)
    val time = effectiveTime(reminder, defaultHour, defaultMinute)
    val anchorDateTime = IstDateTime(anchorDate, time)
    val anchorMillis = anchorDateTime.toEpochMillis(zone)

    if (reminder.repeatRule == RepeatRuleType.NONE) {
      return anchorMillis
    }

    val thresholdMillis = afterEpochMillis ?: return anchorMillis
    if (anchorMillis > thresholdMillis) {
      return anchorMillis
    }

    return when (reminder.repeatRule) {
      RepeatRuleType.NONE -> anchorMillis

      RepeatRuleType.DAILY -> {
        val diffDays =
          anchorDate.daysUntil(IstDate.fromEpochMillis(thresholdMillis, zone)).coerceAtLeast(0)
        var candidate = IstDateTime(anchorDate.plusDays(diffDays), time)
        if (candidate.toEpochMillis(zone) <= thresholdMillis) {
          candidate = IstDateTime(anchorDate.plusDays(diffDays + 1), time)
        }
        candidate.toEpochMillis(zone)
      }

      RepeatRuleType.EVERY_N_DAYS -> {
        val step = reminder.repeatInterval.coerceAtLeast(1)
        val diffDays =
          anchorDate.daysUntil(IstDate.fromEpochMillis(thresholdMillis, zone)).coerceAtLeast(0)
        var steps = diffDays / step
        var candidate = IstDateTime(anchorDate.plusDays(steps * step), time)
        while (candidate.toEpochMillis(zone) <= thresholdMillis) {
          steps++
          candidate = IstDateTime(anchorDate.plusDays(steps * step), time)
        }
        candidate.toEpochMillis(zone)
      }

      RepeatRuleType.WEEKLY -> {
        val allowedDays =
          Weekday.fromMask(reminder.repeatDaysOfWeekMask).ifEmpty { setOf(anchorDate.weekday(zone)) }
        val thresholdDate = IstDate.fromEpochMillis(thresholdMillis, zone)
        val cursor = if (thresholdDate > anchorDate) thresholdDate else anchorDate
        for (i in 0..8) {
          val candidateDate = cursor.plusDays(i)
          if (candidateDate >= anchorDate && candidateDate.weekday(zone) in allowedDays) {
            val candidateMillis = IstDateTime(candidateDate, time).toEpochMillis(zone)
            if (candidateMillis > thresholdMillis) {
              return candidateMillis
            }
          }
        }
        anchorDate.plusDays(7).toEpochMillis(time.hour, time.minute, zone)
      }

      RepeatRuleType.MONTHLY -> {
        val thresholdDate = IstDate.fromEpochMillis(thresholdMillis, zone)
        var monthsDiff =
          ((thresholdDate.year - anchorDate.year) * 12 + (thresholdDate.month - anchorDate.month))
            .coerceAtLeast(0)
        var candidate = IstDateTime(anchorDate.plusMonthsClamped(monthsDiff), time)
        while (candidate.toEpochMillis(zone) <= thresholdMillis) {
          monthsDiff++
          candidate = IstDateTime(anchorDate.plusMonthsClamped(monthsDiff), time)
        }
        candidate.toEpochMillis(zone)
      }

      RepeatRuleType.YEARLY -> {
        val thresholdDate = IstDate.fromEpochMillis(thresholdMillis, zone)
        var yearsDiff = (thresholdDate.year - anchorDate.year).coerceAtLeast(0)
        var candidate = IstDateTime(anchorDate.plusYearsClamped(yearsDiff), time)
        while (candidate.toEpochMillis(zone) <= thresholdMillis) {
          yearsDiff++
          candidate = IstDateTime(anchorDate.plusYearsClamped(yearsDiff), time)
        }
        candidate.toEpochMillis(zone)
      }
    }
  }

  /**
   * Returns whether [reminder] has been marked wished for its current occurrence year.
   */
  fun isWishedForCurrentOccurrence(
    reminder: Reminder,
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): Boolean {
    val wishedYear = reminder.wishedForYear ?: return false
    if (reminder.nextOccurrenceEpochMillis <= 0L) return false
    val occurrenceYear = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis, zone).year
    return wishedYear == occurrenceYear
  }

  /**
   * Determines which Home section bucket a reminder belongs to in [zone].
   */
  fun classifyBucket(
    reminder: Reminder,
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): ReminderBucket {
    if (!reminder.isActive) return ReminderBucket.PAUSED

    val today = IstDate.today(nowMillis, zone)
    val occurrenceDate = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis, zone)
    val dayDelta = today.daysUntil(occurrenceDate)

    // Date-only reminders (e.g., birthdays) stay in Today for the entire local calendar day
    val isMissed =
      if (reminder.hasExplicitTime) {
        reminder.nextOccurrenceEpochMillis < nowMillis
      } else {
        dayDelta < 0
      }

    return when {
      isMissed -> ReminderBucket.MISSED
      dayDelta == 0 -> ReminderBucket.TODAY
      dayDelta == 1 -> ReminderBucket.TOMORROW
      dayDelta in 2..7 -> ReminderBucket.THIS_WEEK
      else -> ReminderBucket.LATER
    }
  }

  /**
   * Shared civil calendar-day countdown label ("Today", "Tomorrow", "In 46 days", "2d overdue").
   */
  fun daysLeftLabel(
    reminder: Reminder,
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): String {
    val today = IstDate.today(nowMillis, zone)
    val occurrenceDate = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis, zone)
    val dayDelta = today.daysUntil(occurrenceDate)

    return when {
      dayDelta < -1 -> "${-dayDelta}d overdue"
      dayDelta == -1 -> "Yesterday"
      dayDelta == 0 -> {
        if (reminder.hasExplicitTime && reminder.nextOccurrenceEpochMillis < nowMillis) {
          "Earlier today"
        } else {
          "Today"
        }
      }
      dayDelta == 1 -> "Tomorrow"
      else -> "In $dayDelta days"
    }
  }

  /**
   * Compact pill label for Home list rows ("Today", "Tomorrow", "9d", "2d overdue").
   */
  fun compactDaysPillLabel(
    reminder: Reminder,
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): String {
    val today = IstDate.today(nowMillis, zone)
    val occurrenceDate = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis, zone)
    val dayDelta = today.daysUntil(occurrenceDate)

    return when {
      dayDelta < 0 -> "${-dayDelta}d late"
      dayDelta == 0 -> {
        if (reminder.hasExplicitTime && reminder.nextOccurrenceEpochMillis < nowMillis) {
          "Late"
        } else {
          "Today"
        }
      }
      dayDelta == 1 -> "Tomorrow"
      else -> "${dayDelta}d"
    }
  }

  fun daysUntilReminder(
    reminder: Reminder,
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): Int {
    val today = IstDate.today(nowMillis, zone)
    val occurrenceDate = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis, zone)
    return today.daysUntil(occurrenceDate)
  }

  /**
   * Counts active non-paused reminders occurring today and in the same calendar month+year as today.
   */
  fun todayAndThisMonthCounts(
    reminders: List<Reminder>,
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): Pair<Int, Int> {
    val today = IstDate.today(nowMillis, zone)
    var todayCount = 0
    var thisMonthCount = 0
    for (r in reminders) {
      if (!r.isActive || r.isCompleted || r.isDeleted) continue
      val d = IstDate.fromEpochMillis(r.nextOccurrenceEpochMillis, zone)
      if (d == today) todayCount++
      if (d.year == today.year && d.month == today.month && d >= today) {
        thisMonthCount++
      }
    }
    return todayCount to thisMonthCount
  }

  /**
   * Computes age (Birthday) or years completed (Anniversary) on the upcoming occurrence
   * when [Reminder.yearKnown] is true and anchor year is strictly before occurrence year.
   */
  fun milestoneLabel(
    reminder: Reminder,
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): String? {
    if (!reminder.yearKnown) return null
    if (reminder.category != ReminderCategory.BIRTHDAY &&
      reminder.category != ReminderCategory.ANNIVERSARY
    ) {
      return null
    }
    val occurrenceYear = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis, zone).year
    val years = occurrenceYear - reminder.anchorYear
    if (years <= 0) return null

    return when (reminder.category) {
      ReminderCategory.BIRTHDAY -> "Turns $years"
      ReminderCategory.ANNIVERSARY -> "${ordinal(years)} anniversary"
      else -> null
    }
  }

  fun repeatSummary(reminder: Reminder): String =
    when (reminder.repeatRule) {
      RepeatRuleType.NONE -> "One-time"
      RepeatRuleType.DAILY -> "Daily"
      RepeatRuleType.WEEKLY -> {
        val days = Weekday.fromMask(reminder.repeatDaysOfWeekMask)
        if (days.isEmpty()) {
          "Weekly"
        } else if (days.size == 7) {
          "Every day"
        } else {
          days.joinToString(", ") { it.shortLabel }
        }
      }
      RepeatRuleType.MONTHLY -> "Monthly"
      RepeatRuleType.YEARLY -> "Yearly"
      RepeatRuleType.EVERY_N_DAYS ->
        if (reminder.repeatInterval <= 1) "Daily" else "Every ${reminder.repeatInterval} days"
    }

  /**
   * Shared countdown label using local calendar-day boundaries for future/past days and tabular
   * hours/minutes for same-day alerts.
   */
  fun countdownLabel(
    targetEpochMillis: Long,
    nowMillis: Long = System.currentTimeMillis(),
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): String {
    val today = IstDate.today(nowMillis, zone)
    val targetDate = IstDate.fromEpochMillis(targetEpochMillis, zone)
    val dayDelta = today.daysUntil(targetDate)

    if (dayDelta > 1) return "In $dayDelta days"
    if (dayDelta == 1) return "Tomorrow"
    if (dayDelta == -1) return "Yesterday"
    if (dayDelta < -1) return "${-dayDelta}d overdue"

    val diffMillis = targetEpochMillis - nowMillis
    if (diffMillis < -60_000L) {
      val overdueMins = (-diffMillis) / 60_000L
      val hours = overdueMins / 60L
      return if (hours >= 1L) "${hours}h ${overdueMins % 60L}m overdue" else "${overdueMins}m overdue"
    }
    if (diffMillis <= 60_000L) return "now"
    val totalMins = diffMillis / 60_000L
    val hours = totalMins / 60L
    val mins = totalMins % 60L
    return when {
      hours >= 1L -> if (mins > 0L) "in ${hours}h ${mins}m" else "in ${hours}h"
      else -> "in ${mins}m"
    }
  }

  /**
   * Maps each day-of-month in [year]-[month] to active reminders occurring on that day
   * for the Calendar screen.
   */
  fun remindersByDayInMonth(
    reminders: List<Reminder>,
    year: Int,
    month: Int,
    defaultHour: Int,
    defaultMinute: Int,
    zone: TimeZone = AppTimeZone.defaultZone(),
  ): Map<Int, List<Reminder>> {
    val daysInMonth = IstDate.lastDayOfMonth(year, month)
    val monthStartMillis = IstDate(year, month, 1).toEpochMillis(0, 0, zone)
    val monthEndMillis = IstDate(year, month, daysInMonth).toEpochMillis(23, 59, zone) + 59_999L
    val map = mutableMapOf<Int, MutableList<Reminder>>()

    for (reminder in reminders) {
      if (reminder.isDeleted || reminder.isCompleted) continue
      val nextDate = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis, zone)
      if (nextDate.year == year && nextDate.month == month) {
        map.getOrPut(nextDate.day) { mutableListOf() }.add(reminder)
      }

      if (reminder.repeatRule == RepeatRuleType.NONE) continue

      var cursorMillis =
        computeNextOccurrenceEpochMillis(
          reminder = reminder,
          defaultHour = defaultHour,
          defaultMinute = defaultMinute,
          afterEpochMillis = monthStartMillis - 1L,
          zone = zone,
        )
      var guard = 0
      while (cursorMillis <= monthEndMillis && guard < 40) {
        guard++
        val d = IstDate.fromEpochMillis(cursorMillis, zone)
        if (d.year == year && d.month == month) {
          val list = map.getOrPut(d.day) { mutableListOf() }
          if (list.none { it.id == reminder.id }) {
            list.add(reminder)
          }
        }
        cursorMillis =
          computeNextOccurrenceEpochMillis(
            reminder = reminder,
            defaultHour = defaultHour,
            defaultMinute = defaultMinute,
            afterEpochMillis = cursorMillis,
            zone = zone,
          )
      }
    }

    return map.mapValues { (_, list) ->
      list.sortedWith(compareBy<Reminder> { it.hour * 60 + it.minute }.thenBy { it.title.lowercase() })
    }
  }

  private fun ordinal(n: Int): String {
    val mod100 = n % 100
    val suffix =
      if (mod100 in 11..13) {
        "th"
      } else {
        when (n % 10) {
          1 -> "st"
          2 -> "nd"
          3 -> "rd"
          else -> "th"
        }
      }
    return "$n$suffix"
  }
}
