package com.example.domain.time

import com.example.domain.model.DeliveryChannel
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import com.example.domain.model.Weekday
import java.util.Locale

data class BulkBatchDefaults(
  val category: ReminderCategory = ReminderCategory.BIRTHDAY,
  val date: IstDate = IstDate.today(),
  val hasExplicitTime: Boolean = false,
  val time: IstTime = IstTime(9, 0),
  val defaultTime: IstTime = IstTime(0, 0),
  val repeatRule: RepeatRuleType = RepeatRuleType.YEARLY,
  val repeatInterval: Int = 2,
  val selectedWeekdays: Set<Weekday> = setOf(IstDate.today().weekday()),
  val channel: DeliveryChannel = DeliveryChannel.NOTIFICATION,
)

data class BulkReminderDraft(
  val title: String,
  val category: ReminderCategory,
  val date: IstDate,
  val yearKnown: Boolean,
  val hasExplicitTime: Boolean,
  val time: IstTime,
  val repeatRule: RepeatRuleType,
  val repeatInterval: Int,
  val selectedWeekdays: Set<Weekday>,
  val channel: DeliveryChannel,
  val note: String = "",
) {
  fun toReminder(defaultTime: IstTime): Reminder {
    val hourToUse = if (hasExplicitTime) time.hour else defaultTime.hour
    val minuteToUse = if (hasExplicitTime) time.minute else defaultTime.minute
    val weekdayMask =
      if (repeatRule == RepeatRuleType.WEEKLY) {
        Weekday.maskOf(selectedWeekdays.ifEmpty { setOf(date.weekday()) })
      } else {
        0
      }
    return Reminder(
      title = title.trim(),
      note = note.trim(),
      category = category,
      anchorYear = date.year,
      anchorMonth = date.month,
      anchorDay = date.day,
      yearKnown = yearKnown,
      hasExplicitTime = hasExplicitTime,
      hour = hourToUse,
      minute = minuteToUse,
      repeatRule = repeatRule,
      repeatInterval = if (repeatRule == RepeatRuleType.EVERY_N_DAYS) repeatInterval.coerceAtLeast(1) else 1,
      repeatDaysOfWeekMask = weekdayMask,
      isActive = true,
    )
  }
}

enum class BulkDuplicateReason(val label: String) {
  ALREADY_SAVED("Already saved"),
  DUPLICATE_IN_LIST("Duplicate in list"),
}

sealed interface BulkLineOutcome {
  data class Valid(
    val draft: BulkReminderDraft,
    val duplicateReason: BulkDuplicateReason? = null,
  ) : BulkLineOutcome

  data class Invalid(
    val reason: String,
  ) : BulkLineOutcome
}

data class BulkLineAnalysis(
  val lineIndex: Int,
  val rawLine: String,
  val outcome: BulkLineOutcome,
) {
  val isValid: Boolean
    get() = outcome is BulkLineOutcome.Valid

  val isInvalid: Boolean
    get() = outcome is BulkLineOutcome.Invalid

  val isDuplicate: Boolean
    get() = (outcome as? BulkLineOutcome.Valid)?.duplicateReason != null
}

data class BulkParseAnalysis(
  val lines: List<BulkLineAnalysis> = emptyList(),
) {
  val validNonDuplicateDrafts: List<BulkReminderDraft>
    get() =
      lines.mapNotNull { entry ->
        val valid = entry.outcome as? BulkLineOutcome.Valid
        if (valid != null && valid.duplicateReason == null) valid.draft else null
      }

  val allValidDraftsIncludingDuplicates: List<BulkReminderDraft>
    get() = lines.mapNotNull { (it.outcome as? BulkLineOutcome.Valid)?.draft }

  val invalidLines: List<BulkLineAnalysis>
    get() = lines.filter { it.isInvalid }

  val duplicateCount: Int
    get() = lines.count { it.isDuplicate }
}

/**
 * Pure offline, deterministic parser for multi-line bulk reminder entry.
 *
 * Accepts commas, spaces, dashes, pipes, or bullets as separators:
 * - "Rahul, 14 Mar"
 * - "Rahul 14 Mar"
 * - "Rahul - 14 Mar"
 * - "Priya 22/07/1995"
 * - "Amit - 14 March 1995"
 * - "Mom's Birthday, 12 Dec 1972"
 * - "Electricity Bill | 1 Dec | 10:30 AM"
 */
object BulkReminderParser {

  private val BULLET_PREFIX_REGEX = Regex("""^(?:[-*•]+|\d+[.)])\s+""")

  private val MONTH_MAP =
    mapOf(
      "jan" to 1,
      "january" to 1,
      "feb" to 2,
      "february" to 2,
      "mar" to 3,
      "march" to 3,
      "apr" to 4,
      "april" to 4,
      "may" to 5,
      "jun" to 6,
      "june" to 6,
      "jul" to 7,
      "july" to 7,
      "aug" to 8,
      "august" to 8,
      "sep" to 9,
      "sept" to 9,
      "september" to 9,
      "oct" to 10,
      "october" to 10,
      "nov" to 11,
      "november" to 11,
      "dec" to 12,
      "december" to 12,
    )

  private val MONTH_PATTERN = MONTH_MAP.keys.sortedByDescending { it.length }.joinToString("|")

  private val TIME_12H_REGEX =
    Regex("""^(\d{1,2})(?::(\d{2}))?\s*(am|pm)$""", RegexOption.IGNORE_CASE)
  private val TIME_24H_REGEX = Regex("""^(\d{1,2}):(\d{2})$""")

  private val NUMERIC_DATE_WHOLE_REGEX =
    Regex("""^(\d{1,2})[./-](\d{1,2})(?:[./-](\d{2,4}))?$""")
  private val DAY_MONTH_YEAR_WHOLE_REGEX =
    Regex("""^(\d{1,2})\s+($MONTH_PATTERN)(?:,?\s+(\d{2,4}))?$""", RegexOption.IGNORE_CASE)
  private val MONTH_DAY_YEAR_WHOLE_REGEX =
    Regex("""^($MONTH_PATTERN)\s+(\d{1,2})(?:,?\s+(\d{2,4}))?$""", RegexOption.IGNORE_CASE)

  private val EMBEDDED_NUMERIC_DATE_REGEX =
    Regex("""(?<!\d)(\d{1,2})[./-](\d{1,2})(?:[./-](\d{2,4}))?(?!\d)""")
  private val EMBEDDED_DAY_MONTH_REGEX =
    Regex("""(?<!\d)(\d{1,2})\s+($MONTH_PATTERN)(?:,?\s+(\d{2,4}))?(?![A-Za-z0-9])""", RegexOption.IGNORE_CASE)
  private val EMBEDDED_MONTH_DAY_REGEX =
    Regex("""(?<![A-Za-z])($MONTH_PATTERN)\s+(\d{1,2})(?:,?\s+(\d{2,4}))?(?!\d)""", RegexOption.IGNORE_CASE)

  private val EMBEDDED_TIME_12H_REGEX =
    Regex("""(?<!\d)(\d{1,2}(?::\d{2})?\s*(?:am|pm))(?![A-Za-z0-9])""", RegexOption.IGNORE_CASE)
  private val EMBEDDED_TIME_24H_REGEX =
    Regex("""(?<!\d)(\d{1,2}:\d{2})(?!\d)""")

  private sealed interface DateParseAttempt {
    data class Matched(val date: IstDate, val yearKnown: Boolean) : DateParseAttempt

    data class InvalidDate(val token: String) : DateParseAttempt

    data object NotADate : DateParseAttempt
  }

  /**
   * Backwards-compatible parser that defaults lines without an explicit date to [defaults.date]
   * unless an explicitly malformed date token is present.
   */
  fun parseLines(
    rawText: String,
    defaults: BulkBatchDefaults,
    nowMillis: Long = System.currentTimeMillis(),
    zone: java.util.TimeZone = AppTimeZone.defaultZone(),
  ): List<BulkReminderDraft> {
    val todayDate = IstDate.today(nowMillis, zone)
    return rawText
      .lineSequence()
      .map { it.trim().replace(BULLET_PREFIX_REGEX, "").trim() }
      .filter { it.isNotEmpty() }
      .mapNotNull { line ->
        when (val result = parseSingleLine(line, defaults, todayDate, requireExplicitDate = false)) {
          is BulkLineOutcome.Valid -> result.draft
          is BulkLineOutcome.Invalid -> null
        }
      }
      .toList()
  }

  /**
   * Analyzes every non-blank line for the Bulk Add UI:
   * - Requires both a person/title and a valid date.
   * - Flags lines it couldn't understand with a clear reason for inline correction.
   * - Detects duplicates (`same normalized name + month/day`) against [existingReminders] and earlier pasted lines.
   */
  fun analyzeLines(
    rawText: String,
    defaults: BulkBatchDefaults,
    existingReminders: List<Reminder> = emptyList(),
    nowMillis: Long = System.currentTimeMillis(),
    zone: java.util.TimeZone = AppTimeZone.defaultZone(),
  ): BulkParseAnalysis {
    val todayDate = IstDate.today(nowMillis, zone)
    val existingKeys =
      existingReminders
        .filter { !it.isDeleted }
        .map { duplicateKey(it.title, it.anchorMonth, it.anchorDay) }
        .toSet()

    val seenBatchKeys = mutableSetOf<String>()
    val entries = mutableListOf<BulkLineAnalysis>()

    rawText.lines().forEachIndexed { lineIdx, rawLineOriginal ->
      val cleaned = rawLineOriginal.trim().replace(BULLET_PREFIX_REGEX, "").trim()
      if (cleaned.isEmpty()) return@forEachIndexed

      val outcome =
        when (val parsed = parseSingleLine(cleaned, defaults, todayDate, requireExplicitDate = true)) {
          is BulkLineOutcome.Invalid -> parsed
          is BulkLineOutcome.Valid -> {
            val key = duplicateKey(parsed.draft.title, parsed.draft.date.month, parsed.draft.date.day)
            val dupReason =
              when {
                key in existingKeys -> BulkDuplicateReason.ALREADY_SAVED
                !seenBatchKeys.add(key) -> BulkDuplicateReason.DUPLICATE_IN_LIST
                else -> null
              }
            parsed.copy(duplicateReason = dupReason)
          }
        }

      entries.add(
        BulkLineAnalysis(
          lineIndex = lineIdx,
          rawLine = rawLineOriginal.trim(),
          outcome = outcome,
        )
      )
    }

    return BulkParseAnalysis(lines = entries)
  }

  fun replaceLine(rawText: String, lineIndex: Int, replacement: String): String {
    val mutable = rawText.lines().toMutableList()
    if (lineIndex in mutable.indices) {
      mutable[lineIndex] = replacement
    }
    return mutable.joinToString("\n")
  }

  fun duplicateKey(title: String, month: Int, day: Int): String {
    val normalizedName = title.trim().lowercase(Locale.ROOT).replace(Regex("""\s+"""), " ")
    return "$normalizedName|$month|$day"
  }

  private fun parseSingleLine(
    line: String,
    defaults: BulkBatchDefaults,
    todayIst: IstDate,
    requireExplicitDate: Boolean,
  ): BulkLineOutcome {
    // Split explicit separators first: comma, pipe, bullet, or spaced dash (" - ", " – ", " — ")
    val segments =
      line
        .split(Regex("""\s*(?:,|\||•|\s+[–—-]\s+)\s*"""))
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    if (segments.isEmpty()) {
      return BulkLineOutcome.Invalid("Line is empty")
    }

    var parsedDate: IstDate? = null
    var parsedYearKnown = false
    var parsedTime: IstTime? = null
    var invalidDateToken: String? = null
    val titleParts = mutableListOf<String>()

    for (segment in segments) {
      // 1. Try whole-segment date match
      if (parsedDate == null) {
        when (val wholeDate = tryParseWholeDate(segment, todayIst)) {
          is DateParseAttempt.Matched -> {
            parsedDate = wholeDate.date
            parsedYearKnown = wholeDate.yearKnown
            continue
          }
          is DateParseAttempt.InvalidDate -> {
            invalidDateToken = wholeDate.token
            continue
          }
          DateParseAttempt.NotADate -> Unit
        }
      }

      // 2. Try whole-segment time match
      if (parsedTime == null) {
        val wholeTime = tryParseTime(segment)
        if (wholeTime != null) {
          parsedTime = wholeTime
          continue
        }
      }

      // 3. Scan inside mixed segment for space- or inline-dash-separated date/time (e.g. "Priya 22/07/1995" or "Rahul-14 Mar")
      var working = segment

      if (parsedTime == null) {
        val (remainingAfterTime, extractedTime) = extractEmbeddedTime(working)
        if (extractedTime != null) {
          parsedTime = extractedTime
          working = remainingAfterTime
        }
      }

      if (parsedDate == null && working.isNotEmpty()) {
        val (remainingAfterDate, dateAttempt) = extractEmbeddedDate(working, todayIst)
        when (dateAttempt) {
          is DateParseAttempt.Matched -> {
            parsedDate = dateAttempt.date
            parsedYearKnown = dateAttempt.yearKnown
            working = remainingAfterDate
          }
          is DateParseAttempt.InvalidDate -> {
            invalidDateToken = dateAttempt.token
          }
          DateParseAttempt.NotADate -> Unit
        }
      }

      val cleanedTitlePart = cleanTitleFragment(working)
      if (cleanedTitlePart.isNotEmpty()) {
        titleParts.add(cleanedTitlePart)
      }
    }

    if (invalidDateToken != null) {
      return BulkLineOutcome.Invalid("Invalid date \"$invalidDateToken\"")
    }

    val title = titleParts.joinToString(", ").trim()
    if (title.isEmpty()) {
      return BulkLineOutcome.Invalid("Add a name (e.g. Rahul, 14 Mar)")
    }

    if (requireExplicitDate && parsedDate == null) {
      return BulkLineOutcome.Invalid("Missing date — try \"${title}, 14 Mar\" or \"${title} 22/07/1995\"")
    }

    val effectiveDate = parsedDate ?: defaults.date
    val effectiveYearKnown =
      if (parsedDate != null) {
        parsedYearKnown
      } else {
        defaults.category == ReminderCategory.BIRTHDAY ||
          defaults.category == ReminderCategory.ANNIVERSARY
      }

    val effectiveHasTime = parsedTime != null || defaults.hasExplicitTime
    val effectiveTime = parsedTime ?: defaults.time

    return BulkLineOutcome.Valid(
      draft =
        BulkReminderDraft(
          title = title,
          category = defaults.category,
          date = effectiveDate,
          yearKnown = effectiveYearKnown,
          hasExplicitTime = effectiveHasTime,
          time = effectiveTime,
          repeatRule = defaults.repeatRule,
          repeatInterval = defaults.repeatInterval,
          selectedWeekdays =
            if (defaults.repeatRule == RepeatRuleType.WEEKLY) {
              defaults.selectedWeekdays.ifEmpty { setOf(effectiveDate.weekday()) }
            } else {
              setOf(effectiveDate.weekday())
            },
          channel = defaults.channel,
        )
    )
  }

  private fun cleanTitleFragment(raw: String): String =
    raw.trim()
      .trim(',', '-', '–', '—', '|', '•', ':')
      .replace(Regex("""\s{2,}"""), " ")
      .trim()

  private fun extractEmbeddedTime(segment: String): Pair<String, IstTime?> {
    EMBEDDED_TIME_12H_REGEX.find(segment)?.let { match ->
      val t = tryParseTime(match.groupValues[1])
      if (t != null) {
        val remainder = segment.removeRange(match.range)
        return cleanTitleFragment(remainder) to t
      }
    }
    EMBEDDED_TIME_24H_REGEX.find(segment)?.let { match ->
      val t = tryParseTime(match.groupValues[1])
      if (t != null) {
        val remainder = segment.removeRange(match.range)
        return cleanTitleFragment(remainder) to t
      }
    }
    return segment to null
  }

  private fun extractEmbeddedDate(
    segment: String,
    todayIst: IstDate,
  ): Pair<String, DateParseAttempt> {
    // Numeric DD/MM[/YYYY] or DD-MM[-YYYY] or DD.MM[.YYYY]
    EMBEDDED_NUMERIC_DATE_REGEX.find(segment)?.let { match ->
      val token = match.value
      val d = match.groupValues[1].toIntOrNull()
      val m = match.groupValues[2].toIntOrNull()
      val rawY = match.groupValues[3]
      val attempt = validateParsedDate(day = d, month = m, rawYear = rawY, token = token, todayIst = todayIst)
      if (attempt is DateParseAttempt.Matched) {
        val remainder = segment.removeRange(match.range)
        return cleanTitleFragment(remainder) to attempt
      }
      if (attempt is DateParseAttempt.InvalidDate) {
        return segment to attempt
      }
    }

    // "14 Mar [1995]" or "14 March 1995"
    EMBEDDED_DAY_MONTH_REGEX.find(segment)?.let { match ->
      val token = match.value
      val d = match.groupValues[1].toIntOrNull()
      val m = MONTH_MAP[match.groupValues[2].lowercase(Locale.ROOT)]
      val rawY = match.groupValues[3]
      val attempt = validateParsedDate(day = d, month = m, rawYear = rawY, token = token, todayIst = todayIst)
      if (attempt is DateParseAttempt.Matched) {
        val remainder = segment.removeRange(match.range)
        return cleanTitleFragment(remainder) to attempt
      }
      if (attempt is DateParseAttempt.InvalidDate) {
        return segment to attempt
      }
    }

    // "Mar 14 [1995]" or "March 14, 1995"
    EMBEDDED_MONTH_DAY_REGEX.find(segment)?.let { match ->
      val token = match.value
      val m = MONTH_MAP[match.groupValues[1].lowercase(Locale.ROOT)]
      val d = match.groupValues[2].toIntOrNull()
      val rawY = match.groupValues[3]
      val attempt = validateParsedDate(day = d, month = m, rawYear = rawY, token = token, todayIst = todayIst)
      if (attempt is DateParseAttempt.Matched) {
        val remainder = segment.removeRange(match.range)
        return cleanTitleFragment(remainder) to attempt
      }
      if (attempt is DateParseAttempt.InvalidDate) {
        return segment to attempt
      }
    }

    return segment to DateParseAttempt.NotADate
  }

  private fun tryParseWholeDate(token: String, todayIst: IstDate): DateParseAttempt {
    val clean = token.trim()
    val lower = clean.lowercase(Locale.ROOT)
    when (lower) {
      "today" -> return DateParseAttempt.Matched(todayIst, false)
      "tomorrow", "tmrw" -> return DateParseAttempt.Matched(todayIst.plusDays(1), false)
    }

    NUMERIC_DATE_WHOLE_REGEX.matchEntire(lower)?.let { match ->
      val day = match.groupValues[1].toIntOrNull()
      val month = match.groupValues[2].toIntOrNull()
      val rawYear = match.groupValues[3]
      return validateParsedDate(day, month, rawYear, clean, todayIst)
    }

    DAY_MONTH_YEAR_WHOLE_REGEX.matchEntire(lower)?.let { match ->
      val day = match.groupValues[1].toIntOrNull()
      val month = MONTH_MAP[match.groupValues[2]]
      val rawYear = match.groupValues[3]
      return validateParsedDate(day, month, rawYear, clean, todayIst)
    }

    MONTH_DAY_YEAR_WHOLE_REGEX.matchEntire(lower)?.let { match ->
      val month = MONTH_MAP[match.groupValues[1]]
      val day = match.groupValues[2].toIntOrNull()
      val rawYear = match.groupValues[3]
      return validateParsedDate(day, month, rawYear, clean, todayIst)
    }

    return DateParseAttempt.NotADate
  }

  private fun validateParsedDate(
    day: Int?,
    month: Int?,
    rawYear: String,
    token: String,
    todayIst: IstDate,
  ): DateParseAttempt {
    if (day == null || month == null || month !in 1..12) {
      return DateParseAttempt.InvalidDate(token)
    }
    val yearKnown = rawYear.isNotEmpty()
    val year =
      if (rawYear.isNotEmpty()) {
        val parsed = rawYear.toIntOrNull() ?: return DateParseAttempt.InvalidDate(token)
        when (rawYear.length) {
          2 -> if (parsed >= 35) 1900 + parsed else 2000 + parsed
          4 -> parsed
          else -> return DateParseAttempt.InvalidDate(token)
        }
      } else {
        // Preserve 29 Feb birthdays accurately even if current year is non-leap
        if (month == 2 && day == 29 && !IstDate.isLeapYear(todayIst.year)) {
          2024
        } else {
          todayIst.year
        }
      }
    if (year !in 1900..2150) return DateParseAttempt.InvalidDate(token)
    val maxDay = IstDate.lastDayOfMonth(year, month)
    if (day !in 1..maxDay) return DateParseAttempt.InvalidDate(token)
    return DateParseAttempt.Matched(IstDate(year, month, day), yearKnown)
  }

  private fun tryParseTime(token: String): IstTime? {
    val clean = token.trim()
    TIME_12H_REGEX.matchEntire(clean)?.let { match ->
      val rawHour = match.groupValues[1].toIntOrNull() ?: return null
      val minute = match.groupValues[2].ifEmpty { "0" }.toIntOrNull() ?: return null
      val amPm = match.groupValues[3].lowercase(Locale.ROOT)
      if (rawHour !in 1..12 || minute !in 0..59) return null
      val hour24 =
        when {
          amPm == "am" && rawHour == 12 -> 0
          amPm == "am" -> rawHour
          amPm == "pm" && rawHour == 12 -> 12
          else -> rawHour + 12
        }
      return IstTime(hour24, minute)
    }

    TIME_24H_REGEX.matchEntire(clean)?.let { match ->
      val hour = match.groupValues[1].toIntOrNull() ?: return null
      val minute = match.groupValues[2].toIntOrNull() ?: return null
      if (hour !in 0..23 || minute !in 0..59) return null
      return IstTime(hour, minute)
    }

    return null
  }
}
