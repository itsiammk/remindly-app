package com.example.domain.contacts

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.example.domain.model.DeliveryChannel
import com.example.domain.model.OffsetType
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderCategory
import com.example.domain.model.ReminderOffset
import com.example.domain.model.RepeatRuleType
import com.example.domain.time.AppTimeZone
import com.example.domain.time.BulkReminderParser
import com.example.domain.time.IstDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

data class ContactBirthdayCandidate(
  val contactKey: String,
  val name: String,
  val month: Int,
  val day: Int,
  val year: Int?,
  val isAlreadySaved: Boolean,
) {
  val yearKnown: Boolean
    get() = year != null

  fun formattedDate(): String {
    val safeYear =
      year ?: if (month == 2 && day == 29) 2024 else IstDate.today().year
    val d = IstDate(safeYear, month, day)
    return if (yearKnown) d.formatShort() else d.formatDayMonth()
  }
}

sealed interface ContactsImportLoadResult {
  data object PermissionMissing : ContactsImportLoadResult

  data class Loaded(val candidates: List<ContactBirthdayCandidate>) : ContactsImportLoadResult
}

interface ContactsBirthdayImporter {
  fun hasReadContactsPermission(): Boolean

  suspend fun readBirthdayCandidates(
    existingReminders: List<Reminder>,
  ): ContactsImportLoadResult

  fun toReminders(
    candidates: List<ContactBirthdayCandidate>,
    defaultChannel: DeliveryChannel = DeliveryChannel.NOTIFICATION,
  ): List<Reminder>
}

/**
 * Pure parser for Android Contacts birthday date strings (`--MM-DD`, `YYYY-MM-DD`, etc.).
 * Returns Triple(month, day, nullableYear).
 */
fun parseContactBirthdayString(raw: String): Triple<Int, Int, Int?>? {
  val clean = raw.trim()
  if (clean.isEmpty()) return null

  // Standard vCard / Android Contacts unknown-year ISO format: --MM-DD (or --MMDD)
  Regex("""^--(\d{2})-(\d{2})$""").matchEntire(clean)?.let { m ->
    val month = m.groupValues[1].toIntOrNull() ?: return null
    val day = m.groupValues[2].toIntOrNull() ?: return null
    if (month !in 1..12) return null
    val maxDay = if (month == 2) 29 else IstDate.lastDayOfMonth(2024, month)
    if (day !in 1..maxDay) return null
    return Triple(month, day, null)
  }

  // Standard ISO format: YYYY-MM-DD (or YYYY/MM/DD or YYYY-MM-DDTHH:MM:SS...)
  Regex("""^(\d{4})[-/](\d{1,2})[-/](\d{1,2})(?:[T\s].*)?$""").matchEntire(clean)?.let { m ->
    val year = m.groupValues[1].toIntOrNull() ?: return null
    val month = m.groupValues[2].toIntOrNull() ?: return null
    val day = m.groupValues[3].toIntOrNull() ?: return null
    if (year !in 1900..2150 || month !in 1..12) return null
    val maxDay = IstDate.lastDayOfMonth(year, month)
    if (day !in 1..maxDay) return null
    return Triple(month, day, year)
  }

  // Numeric DD/MM/YYYY or MM/DD/YYYY (fallback when OEM Contacts app writes locale strings)
  Regex("""^(\d{1,2})[./-](\d{1,2})(?:[./-](\d{4}))?$""").matchEntire(clean)?.let { m ->
    val first = m.groupValues[1].toIntOrNull() ?: return null
    val second = m.groupValues[2].toIntOrNull() ?: return null
    val year = m.groupValues[3].takeIf { it.isNotEmpty() }?.toIntOrNull()
    val safeYear = year ?: 2024
    if (safeYear !in 1900..2150) return null

    // Interpret as day-month when first > 12 or when second <= 12 & valid DMY
    val (month, day) =
      when {
        first > 12 && second in 1..12 -> second to first
        second > 12 && first in 1..12 -> first to second
        second in 1..12 -> second to first
        else -> return null
      }
    val maxDay = IstDate.lastDayOfMonth(safeYear, month)
    if (day !in 1..maxDay) return null
    return Triple(month, day, year)
  }

  // Named month formats: "14 Mar [1995]" or "Mar 14[, 1995]"
  val monthMap =
    mapOf(
      "jan" to 1, "january" to 1,
      "feb" to 2, "february" to 2,
      "mar" to 3, "march" to 3,
      "apr" to 4, "april" to 4,
      "may" to 5,
      "jun" to 6, "june" to 6,
      "jul" to 7, "july" to 7,
      "aug" to 8, "august" to 8,
      "sep" to 9, "sept" to 9, "september" to 9,
      "oct" to 10, "october" to 10,
      "nov" to 11, "november" to 11,
      "dec" to 12, "december" to 12,
    )
  val monthPat = monthMap.keys.sortedByDescending { it.length }.joinToString("|")
  Regex("""^(\d{1,2})\s+($monthPat)(?:,?\s+(\d{4}))?$""", RegexOption.IGNORE_CASE)
    .matchEntire(clean.lowercase(Locale.ROOT))
    ?.let { m ->
      val day = m.groupValues[1].toIntOrNull() ?: return null
      val month = monthMap[m.groupValues[2]] ?: return null
      val year = m.groupValues[3].takeIf { it.isNotEmpty() }?.toIntOrNull()
      val safeYear = year ?: 2024
      if (safeYear !in 1900..2150 || day !in 1..IstDate.lastDayOfMonth(safeYear, month)) return null
      return Triple(month, day, year)
    }

  Regex("""^($monthPat)\s+(\d{1,2})(?:,?\s+(\d{4}))?$""", RegexOption.IGNORE_CASE)
    .matchEntire(clean.lowercase(Locale.ROOT))
    ?.let { m ->
      val month = monthMap[m.groupValues[1]] ?: return null
      val day = m.groupValues[2].toIntOrNull() ?: return null
      val year = m.groupValues[3].takeIf { it.isNotEmpty() }?.toIntOrNull()
      val safeYear = year ?: 2024
      if (safeYear !in 1900..2150 || day !in 1..IstDate.lastDayOfMonth(safeYear, month)) return null
      return Triple(month, day, year)
    }

  return null
}

fun buildContactBirthdayCandidates(
  rawEntries: List<Pair<String, String>>,
  existingReminders: List<Reminder>,
): List<ContactBirthdayCandidate> {
  val existingKeys =
    existingReminders
      .filter { !it.isDeleted }
      .map { BulkReminderParser.duplicateKey(it.title, it.anchorMonth, it.anchorDay) }
      .toSet()

  val seenContactKeys = mutableSetOf<String>()
  val result = mutableListOf<ContactBirthdayCandidate>()
  for ((rawName, rawDate) in rawEntries) {
    val cleanName = rawName.trim()
    if (cleanName.isEmpty()) continue
    val parsed = parseContactBirthdayString(rawDate) ?: continue
    val (month, day, year) = parsed
    val key = BulkReminderParser.duplicateKey(cleanName, month, day)
    if (!seenContactKeys.add(key)) continue
    result.add(
      ContactBirthdayCandidate(
        contactKey = key,
        name = cleanName,
        month = month,
        day = day,
        year = year,
        isAlreadySaved = key in existingKeys,
      )
    )
  }
  return result.sortedWith(compareBy<ContactBirthdayCandidate> { it.isAlreadySaved }.thenBy { it.month }.thenBy { it.day }.thenBy { it.name.lowercase(Locale.ROOT) })
}

class AndroidContactsBirthdayImporter(
  private val context: Context,
) : ContactsBirthdayImporter {

  override fun hasReadContactsPermission(): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
      PackageManager.PERMISSION_GRANTED

  override suspend fun readBirthdayCandidates(
    existingReminders: List<Reminder>,
  ): ContactsImportLoadResult =
    withContext(Dispatchers.IO) {
      if (!hasReadContactsPermission()) {
        return@withContext ContactsImportLoadResult.PermissionMissing
      }

      val projection =
        arrayOf(
          ContactsContract.Data.DISPLAY_NAME_PRIMARY,
          ContactsContract.CommonDataKinds.Event.START_DATE,
        )
      val selection =
        "${ContactsContract.Data.MIMETYPE} = ? AND ${ContactsContract.CommonDataKinds.Event.TYPE} = ?"
      val selectionArgs =
        arrayOf(
          ContactsContract.CommonDataKinds.Event.CONTENT_ITEM_TYPE,
          ContactsContract.CommonDataKinds.Event.TYPE_BIRTHDAY.toString(),
        )

      val rawPairs = mutableListOf<Pair<String, String>>()
      runCatching {
        context.contentResolver.query(
          ContactsContract.Data.CONTENT_URI,
          projection,
          selection,
          selectionArgs,
          "${ContactsContract.Data.DISPLAY_NAME_PRIMARY} ASC",
        )?.use { cursor ->
          val nameIdx = cursor.getColumnIndex(ContactsContract.Data.DISPLAY_NAME_PRIMARY)
          val dateIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Event.START_DATE)
          while (cursor.moveToNext()) {
            val name = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
            val dateStr = if (dateIdx >= 0) cursor.getString(dateIdx).orEmpty() else ""
            if (name.isNotBlank() && dateStr.isNotBlank()) {
              rawPairs.add(name to dateStr)
            }
          }
        }
      }

      ContactsImportLoadResult.Loaded(
        buildContactBirthdayCandidates(
          rawEntries = rawPairs,
          existingReminders = existingReminders,
        )
      )
    }

  override fun toReminders(
    candidates: List<ContactBirthdayCandidate>,
    defaultChannel: DeliveryChannel,
  ): List<Reminder> {
    val currentYear = IstDate.today(zone = AppTimeZone.defaultZone()).year
    return candidates.map { item ->
      val anchorYear =
        item.year
          ?: if (item.month == 2 && item.day == 29 && !IstDate.isLeapYear(currentYear)) {
            2024
          } else {
            currentYear
          }
      Reminder(
        title = item.name.trim(),
        category = ReminderCategory.BIRTHDAY,
        anchorYear = anchorYear,
        anchorMonth = item.month,
        anchorDay = item.day,
        yearKnown = item.yearKnown,
        hasExplicitTime = false,
        repeatRule = RepeatRuleType.YEARLY,
        isActive = true,
        offsets =
          ReminderOffset.defaultOffsets(
            channel = defaultChannel,
            includeAtTime = true,
            include1DayBefore = true,
          ).filter { it.offsetType == OffsetType.MINUTES_BEFORE && it.offsetValue == 0 || it.offsetType == OffsetType.DAYS_BEFORE && it.offsetValue == 1 },
      )
    }
  }
}
