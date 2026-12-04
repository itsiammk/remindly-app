package com.example

import com.example.domain.model.DeliveryChannel
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import com.example.domain.time.BulkBatchDefaults
import com.example.domain.time.BulkDuplicateReason
import com.example.domain.time.BulkLineOutcome
import com.example.domain.time.BulkReminderParser
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BulkReminderParserTest {

  @Test
  fun `parses plain lines bulleted lines and date time segments accurately in IST`() {
    val now = IstDate(2026, 11, 22).toEpochMillis(8, 30)
    val defaults =
      BulkBatchDefaults(
        category = ReminderCategory.BIRTHDAY,
        date = IstDate(2026, 11, 25),
        hasExplicitTime = false,
        time = IstTime(9, 0),
        defaultTime = IstTime(0, 0),
        repeatRule = RepeatRuleType.YEARLY,
        channel = DeliveryChannel.NOTIFICATION,
      )

    val input =
      """
      - Mom's Birthday, 12 Dec 1972
      * Riya Birthday, 5/12
      1. Electricity Bill | 1 Dec | 10:30 AM
      Call Dentist
      
      Tomorrow standup, tomorrow, 9 am
      """.trimIndent()

    val drafts = BulkReminderParser.parseLines(input, defaults, nowMillis = now)
    assertEquals(5, drafts.size)

    assertEquals("Mom's Birthday", drafts[0].title)
    assertEquals(IstDate(1972, 12, 12), drafts[0].date)
    assertTrue(drafts[0].yearKnown)
    assertFalse(drafts[0].hasExplicitTime)

    assertEquals("Riya Birthday", drafts[1].title)
    assertEquals(IstDate(2026, 12, 5), drafts[1].date)
    assertFalse(drafts[1].yearKnown)

    assertEquals("Electricity Bill", drafts[2].title)
    assertEquals(IstDate(2026, 12, 1), drafts[2].date)
    assertTrue(drafts[2].hasExplicitTime)
    assertEquals(IstTime(10, 30), drafts[2].time)

    assertEquals("Call Dentist", drafts[3].title)
    assertEquals(IstDate(2026, 11, 25), drafts[3].date)
    assertFalse(drafts[3].hasExplicitTime)

    assertEquals("Tomorrow standup", drafts[4].title)
    assertEquals(IstDate(2026, 11, 23), drafts[4].date)
    assertTrue(drafts[4].hasExplicitTime)
    assertEquals(IstTime(9, 0), drafts[4].time)
  }

  @Test
  fun `analyzeLines parses spaces dashes Hindi names 29 Feb and flags invalid or duplicate lines`() {
    val now = IstDate(2026, 11, 22).toEpochMillis(9, 0) // 2026 is a non-leap year
    val defaults =
      BulkBatchDefaults(
        category = ReminderCategory.BIRTHDAY,
        repeatRule = RepeatRuleType.YEARLY,
      )

    val existing =
      listOf(
        Reminder(
          id = 1L,
          title = "Rahul",
          category = ReminderCategory.BIRTHDAY,
          anchorYear = 2026,
          anchorMonth = 3,
          anchorDay = 14,
          repeatRule = RepeatRuleType.YEARLY,
        )
      )

    val raw =
      """
      Rahul, 14 Mar
      Priya 22/07/1995
      Amit - 14 March 1995
      प्रिया शर्मा, 14 Mar 1995
      Leap Friend, 29 Feb
      Priya 22/07/1995
      Suresh
      Rohan 31 Feb
      """.trimIndent()

    val analysis =
      BulkReminderParser.analyzeLines(
        rawText = raw,
        defaults = defaults,
        existingReminders = existing,
        nowMillis = now,
      )

    assertEquals(8, analysis.lines.size)

    // Line 0: Duplicate of already saved Rahul (14 Mar)
    val l0 = analysis.lines[0].outcome as BulkLineOutcome.Valid
    assertEquals(BulkDuplicateReason.ALREADY_SAVED, l0.duplicateReason)

    // Line 1: Space separator DD/MM/YYYY
    val l1 = analysis.lines[1].outcome as BulkLineOutcome.Valid
    assertEquals("Priya", l1.draft.title)
    assertEquals(IstDate(1995, 7, 22), l1.draft.date)
    assertTrue(l1.draft.yearKnown)
    assertNull(l1.duplicateReason)

    // Line 2: Dash separator with full month name
    val l2 = analysis.lines[2].outcome as BulkLineOutcome.Valid
    assertEquals("Amit", l2.draft.title)
    assertEquals(IstDate(1995, 3, 14), l2.draft.date)
    assertTrue(l2.draft.yearKnown)

    // Line 3: Hindi Devanagari name
    val l3 = analysis.lines[3].outcome as BulkLineOutcome.Valid
    assertEquals("प्रिया शर्मा", l3.draft.title)
    assertEquals(IstDate(1995, 3, 14), l3.draft.date)

    // Line 4: 29 Feb without year in non-leap 2026 anchors to leap year with yearKnown=false
    val l4 = analysis.lines[4].outcome as BulkLineOutcome.Valid
    assertEquals(2, l4.draft.date.month)
    assertEquals(29, l4.draft.date.day)
    assertFalse(l4.draft.yearKnown)

    // Line 5: Duplicate in pasted list
    val l5 = analysis.lines[5].outcome as BulkLineOutcome.Valid
    assertEquals(BulkDuplicateReason.DUPLICATE_IN_LIST, l5.duplicateReason)

    // Line 6 & 7: Invalid lines flagged cleanly
    assertTrue(analysis.lines[6].isInvalid)
    assertTrue(analysis.lines[7].isInvalid)
    assertEquals(2, analysis.invalidLines.size)
    assertEquals(2, analysis.duplicateCount)
    assertEquals(4, analysis.validNonDuplicateDrafts.size)

    // Inline fix line 6 ("Suresh" -> "Suresh, 18 Aug") updates analysis cleanly
    val fixedRaw = BulkReminderParser.replaceLine(raw, 6, "Suresh, 18 Aug")
    val reanalyzed =
      BulkReminderParser.analyzeLines(fixedRaw, defaults, existing, nowMillis = now)
    assertEquals(1, reanalyzed.invalidLines.size)
    assertEquals(5, reanalyzed.validNonDuplicateDrafts.size)
  }
}
