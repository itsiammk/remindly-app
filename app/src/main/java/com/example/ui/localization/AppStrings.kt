package com.example.ui.localization

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.example.domain.model.AppLanguage
import com.example.domain.model.HistoryEventType
import com.example.domain.model.ReminderBucket
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import java.util.Locale

data class RemindlyGroupExtraStrings(
  // Multi-select & Bulk alerts
  val selectLabel: String,
  val bulkEditAlertsLabel: String,
  val bulkEditAlertsTitle: String,
  val bulkEditAlertsSubtitle: (Int) -> String,
  val bulkAlertsApplyButton: (Int) -> String,
  val bulkAlertsUpdatedSnackbar: (Int) -> String,
  // Groups
  val groupsLabel: String,
  val allGroupsLabel: String,
  val newGroupLabel: String,
  val editGroupLabel: String,
  val manageGroupsLabel: String,
  val addToGroupLabel: String,
  val groupNameLabel: String,
  val groupNamePlaceholder: String,
  val groupQuickPicksLabel: String,
  val groupColorLabel: String,
  val groupAlertsTitle: String,
  val groupApplyAlertsToMembers: String,
  val groupMembersTitle: (Int) -> String,
  val groupSearchContactsPlaceholder: String,
  val groupNoContactsYet: String,
  val groupNoGroupsYet: String,
  val groupSaveButton: String,
  val groupDeleteConfirmTitle: String,
  val groupDeleteConfirmBody: (String) -> String,
  val groupRemoveFromGroup: String,
  val groupOptionalFieldLabel: String,
  val groupNoneLabel: String,
  val groupAddedMembersSnackbar: (Int, String) -> String,
  val groupSavedSnackbar: (String) -> String,
  // Editable Live Previews
  val editPreviewLabel: String,
  val previewNameLabel: String,
  val previewNoteLabel: String,
  val previewResetLabel: String,
  val editEntryLabel: String,
)

data class RemindlyStrings(
  val appName: String,
  val tagline: String,
  val back: String,
  val settingsTitle: String,
  val addReminder: String,
  val searchReminders: String,
  val searchPlaceholder: String,
  val clearSearch: String,
  val sortLabel: String,
  val filterAll: String,
  val fix: String,
  val alarmPermissionBanner: String,
  val emptyTitle: String,
  val emptySubtitle: String,
  val emptySearchTitle: String,
  val emptySearchSubtitle: String,
  val clearFilters: String,
  val createFirstReminder: String,
  val saveReminder: String,
  val updateReminder: String,
  val newReminder: String,
  val editReminder: String,
  val done: String,
  val pause: String,
  val resume: String,
  val edit: String,
  val delete: String,
  val undo: String,
  val cancel: String,
  val restore: String,
  val deleteForever: String,
  val skipOccurrence: String,
  val moveOccurrence: String,
  val missedBadge: String,
  val pausedBadge: String,
  val movedBadge: String,
  val alarmLabel: String,
  val notifyLabel: String,
  val sectionActivityAndRecovery: String,
  val historyTitle: String,
  val historySubtitle: String,
  val historyEmptyTitle: String,
  val historyEmptySubtitle: String,
  val clearHistory: String,
  val clearHistoryConfirmTitle: String,
  val clearHistoryConfirmBody: String,
  val recycleBinTitle: String,
  val recycleBinEmptySubtitle: String,
  val recycleBinCountSubtitle: (Int) -> String,
  val recycleBinEmptyStateTitle: String,
  val recycleBinEmptyStateBody: String,
  val emptyBinAction: String,
  val emptyBinConfirmTitle: String,
  val emptyBinConfirmBody: String,
  val permanentDeleteTitle: String,
  val permanentDeleteBody: (String) -> String,
  val deletedAtPrefix: String,
  val sectionSecurityAndLanguage: String,
  val languageLabel: String,
  val languageSubtitle: String,
  val appLockLabel: String,
  val appLockEnabledSubtitle: (Boolean) -> String,
  val appLockDisabledSubtitle: String,
  val setPinTitle: String,
  val enterNewPinHint: String,
  val confirmPinHint: String,
  val pinMismatchError: String,
  val pinTooShortError: String,
  val enableAppLock: String,
  val changePin: String,
  val disableAppLock: String,
  val useFingerprintFace: String,
  val lockScreenTitle: String,
  val lockScreenSubtitle: String,
  val lockScreenWrongPin: String,
  val unlockWithBiometric: String,
  val usePinButton: String,
  val lockTimeoutLabel: String,
  val lockTimeoutImmediate: String,
  val lockTimeout1Min: String,
  val lockTimeout5Min: String,
  val homeWidgetSectionTitle: String,
  val homeWidgetTitle: String,
  val homeWidgetSubtitle: String,
  val pinWidgetButton: String,
  val widgetPinUnsupported: String,
  val widgetPinRequested: String,
  val widgetRefreshDone: String,
  val widgetTitle: String,
  val widgetEmpty: String,
  val reliabilitySectionTitle: String,
  val reliabilityRowTitle: String,
  val backupSectionTitle: String,
  val backupRowTitle: String,
  val alarmsAndSoundsSectionTitle: String,
  val alarmRingtoneLabel: String,
  val vibrationPatternLabel: String,
  val snoozeDurationLabel: String,
  val bypassDndLabel: String,
  val themePreviewTitle: String,
  val themeModeTitle: String,
  val accentColorTitle: String,
  val defaultsSectionTitle: String,
  val replayWalkthroughTitle: String,
  val offlineBadgeText: String,
  val navHome: String,
  val navCalendar: String,
  val navSettings: String,
  val nextUpLabel: String,
  val slideToDone: String,
  val lowPowerVisualsTitle: String,
  val lowPowerVisualsSubtitle: String,
  val calendarEmptyDay: String,
  val selectedCountLabel: (Int) -> String,
  val previewTimelineTitle: String,
  val singleModeLabel: String,
  val bulkModeLabel: String,
  val bulkAddTitle: String,
  val bulkQuickListTab: String,
  val bulkCardBuilderTab: String,
  val bulkPasteHint: String,
  val bulkBatchDefaultsLabel: String,
  val bulkAddRow: String,
  val bulkParseToCards: String,
  val bulkReadyCount: (Int) -> String,
  val bulkSaveCount: (Int) -> String,
  val bulkAddedSnackbar: (Int) -> String,
  val bulkEmptyError: String,
  val bulkAddAllCount: (Int) -> String,
  val bulkFixInvalidBanner: (Int) -> String,
  val bulkDuplicateWarning: (Int) -> String,
  val bulkOptionalDefaultsToggle: String,
  val sendWish: String,
  val sendWishDialogTitle: String,
  val sendWishViaWhatsApp: String,
  val sendWishViaSms: String,
  val sendWishOtherApps: String,
  val deleteConfirmTitle: String,
  val deleteConfirmBody: (String) -> String,
  val deleteMultipleConfirmTitle: (Int) -> String,
  val deleteMultipleConfirmBody: (Int) -> String,
  val fontStyleTitle: String,
  val fontStyleSubtitle: String,
  val displaySizeTitle: String,
  val displaySizeSubtitle: String,
  val liveFontPreviewSample: String,
  val wished: String,
  val addOne: String,
  val advancedSection: String,
  val advancedSectionSubtitle: String,
  val pasteFromClipboard: String,
  val alreadyExists: String,
  val duplicateInList: String,
  val includeAnyway: String,
  val skippedLabel: String,
  val switchToRowBuilder: String,
  val switchToQuickPaste: String,
  val addOnThisDate: String,
  val todayButton: String,
  val nameFieldLabel: String,
  val nameFieldPlaceholder: String,
  val nextAlertLabel: (String) -> String,
  val bulkSaveBirthdays: (Int) -> String,
  val sectionAppearance: String,
  val sectionNotificationsAlarms: String,
  val sectionLanguagePrivacy: String,
  val sectionBackupData: String,
  val sectionAbout: String,
  val settingsWarningBanner: String,
  val tapToCustomize: String,
  val hideCustomize: String,
  val todayMonthSummary: (Int, Int) -> String,
  val todayHeroSubtitle: String,
  val importFromContacts: String,
  val contactsExplainTitle: String,
  val contactsExplainBody: String,
  val contactsExplainAllow: String,
  val contactsChecklistTitle: String,
  val contactsChecklistSubtitle: (Int) -> String,
  val contactsChecklistEmptyTitle: String,
  val contactsChecklistEmptyBody: String,
  val contactsChecklistLoading: String,
  val contactsImportButton: (Int) -> String,
  val contactsImportedSnackbar: (Int) -> String,
  val contactsPermissionDenied: String,
  val addYearLink: String,
  val removeYearLink: String,
  val monthLabel: String,
  val dayLabel: String,
  val yearLabel: String,
  val selectBirthdayTitle: String,
  val repeatAlwaysYearlyHint: String,
  val wishTemplateLabel: String,
  val copyMessage: String,
  val copiedToClipboard: String,
  val bulkExamplesTitle: String,
  val bulkValidStatus: String,
  val bulkFixStatus: String,
  val bulkDuplicateStatus: String,
  val calendarShowMonth: String,
  val calendarWeekCollapsed: String,
  val onboardingSkip: String,
  val onboardingNext: String,
  val onboardingGetStarted: String,
  val onboardingAddFirstBirthday: String,
  val timezoneAdvancedLabel: (String) -> String,
  val sortAndFilterLabel: String,
  val enterNameToSave: String,
  val selectDateToSave: String,
  val selectDayAndMonth: String,
  val wishAllCount: (Int) -> String,
  val wishAllDialogTitle: String,
  val daySingular: String,
  val daysPlural: String,
  val groupExtra: RemindlyGroupExtraStrings,
) {
  val selectLabel: String get() = groupExtra.selectLabel
  val bulkEditAlertsLabel: String get() = groupExtra.bulkEditAlertsLabel
  val bulkEditAlertsTitle: String get() = groupExtra.bulkEditAlertsTitle
  val bulkEditAlertsSubtitle: (Int) -> String get() = groupExtra.bulkEditAlertsSubtitle
  val bulkAlertsApplyButton: (Int) -> String get() = groupExtra.bulkAlertsApplyButton
  val bulkAlertsUpdatedSnackbar: (Int) -> String get() = groupExtra.bulkAlertsUpdatedSnackbar
  val groupsLabel: String get() = groupExtra.groupsLabel
  val allGroupsLabel: String get() = groupExtra.allGroupsLabel
  val newGroupLabel: String get() = groupExtra.newGroupLabel
  val editGroupLabel: String get() = groupExtra.editGroupLabel
  val manageGroupsLabel: String get() = groupExtra.manageGroupsLabel
  val addToGroupLabel: String get() = groupExtra.addToGroupLabel
  val groupNameLabel: String get() = groupExtra.groupNameLabel
  val groupNamePlaceholder: String get() = groupExtra.groupNamePlaceholder
  val groupQuickPicksLabel: String get() = groupExtra.groupQuickPicksLabel
  val groupColorLabel: String get() = groupExtra.groupColorLabel
  val groupAlertsTitle: String get() = groupExtra.groupAlertsTitle
  val groupApplyAlertsToMembers: String get() = groupExtra.groupApplyAlertsToMembers
  val groupMembersTitle: (Int) -> String get() = groupExtra.groupMembersTitle
  val groupSearchContactsPlaceholder: String get() = groupExtra.groupSearchContactsPlaceholder
  val groupNoContactsYet: String get() = groupExtra.groupNoContactsYet
  val groupNoGroupsYet: String get() = groupExtra.groupNoGroupsYet
  val groupSaveButton: String get() = groupExtra.groupSaveButton
  val groupDeleteConfirmTitle: String get() = groupExtra.groupDeleteConfirmTitle
  val groupDeleteConfirmBody: (String) -> String get() = groupExtra.groupDeleteConfirmBody
  val groupRemoveFromGroup: String get() = groupExtra.groupRemoveFromGroup
  val groupOptionalFieldLabel: String get() = groupExtra.groupOptionalFieldLabel
  val groupNoneLabel: String get() = groupExtra.groupNoneLabel
  val groupAddedMembersSnackbar: (Int, String) -> String get() = groupExtra.groupAddedMembersSnackbar
  val groupSavedSnackbar: (String) -> String get() = groupExtra.groupSavedSnackbar
  val editPreviewLabel: String get() = groupExtra.editPreviewLabel
  val previewNameLabel: String get() = groupExtra.previewNameLabel
  val previewNoteLabel: String get() = groupExtra.previewNoteLabel
  val previewResetLabel: String get() = groupExtra.previewResetLabel
  val editEntryLabel: String get() = groupExtra.editEntryLabel

  fun bucketTitle(bucket: ReminderBucket): String =
    when (this) {
      HindiStrings ->
        when (bucket) {
          ReminderBucket.MISSED -> "छूट गए"
          ReminderBucket.TODAY -> "आज"
          ReminderBucket.TOMORROW -> "कल"
          ReminderBucket.THIS_WEEK -> "इस सप्ताह"
          ReminderBucket.LATER -> "बाद में"
          ReminderBucket.PAUSED -> "रोके गए"
        }
      else ->
        when (bucket) {
          ReminderBucket.MISSED -> "Missed"
          ReminderBucket.TODAY -> "Today"
          ReminderBucket.TOMORROW -> "Tomorrow"
          ReminderBucket.THIS_WEEK -> "This Week"
          ReminderBucket.LATER -> "Later"
          ReminderBucket.PAUSED -> "Paused"
        }
    }

  fun categoryName(category: ReminderCategory): String =
    when (this) {
      HindiStrings ->
        when (category) {
          ReminderCategory.BIRTHDAY -> "जन्मदिन"
          ReminderCategory.ANNIVERSARY -> "सालगिरह"
          ReminderCategory.BILL -> "बिल"
          ReminderCategory.MEDICINE -> "दवाई"
          ReminderCategory.OTHER -> "अन्य"
        }
      else ->
        when (category) {
          ReminderCategory.BIRTHDAY -> "Birthday"
          ReminderCategory.ANNIVERSARY -> "Anniversary"
          ReminderCategory.BILL -> "Bill"
          ReminderCategory.MEDICINE -> "Medicine"
          ReminderCategory.OTHER -> "Other"
        }
    }

  fun repeatName(rule: RepeatRuleType): String =
    when (this) {
      HindiStrings ->
        when (rule) {
          RepeatRuleType.NONE -> "दोहराव नहीं"
          RepeatRuleType.DAILY -> "रोज़ाना"
          RepeatRuleType.WEEKLY -> "साप्ताहिक"
          RepeatRuleType.MONTHLY -> "मासिक"
          RepeatRuleType.YEARLY -> "वार्षिक"
          RepeatRuleType.EVERY_N_DAYS -> "हर N दिन में"
        }
      else ->
        when (rule) {
          RepeatRuleType.NONE -> "One-time"
          RepeatRuleType.DAILY -> "Daily"
          RepeatRuleType.WEEKLY -> "Weekly"
          RepeatRuleType.MONTHLY -> "Monthly"
          RepeatRuleType.YEARLY -> "Yearly"
          RepeatRuleType.EVERY_N_DAYS -> "Every N days"
        }
    }

  fun historyEventLabel(eventType: HistoryEventType): String =
    when (this) {
      HindiStrings ->
        when (eventType) {
          HistoryEventType.FIRED_NOTIFICATION -> "नोटिफिकेशन भेजा गया"
          HistoryEventType.FIRED_ALARM -> "अलार्म बजा"
          HistoryEventType.COMPLETED -> "पूरा हुआ"
          HistoryEventType.SNOOZED -> "स्नूज़ किया गया"
          HistoryEventType.SKIPPED -> "इस बार छोड़ा गया"
          HistoryEventType.MOVED -> "समय बदला गया"
          HistoryEventType.MISSED -> "छूट गया"
        }
      else ->
        when (eventType) {
          HistoryEventType.FIRED_NOTIFICATION -> "Notification sent"
          HistoryEventType.FIRED_ALARM -> "Alarm rang"
          HistoryEventType.COMPLETED -> "Marked done"
          HistoryEventType.SNOOZED -> "Snoozed"
          HistoryEventType.SKIPPED -> "Skipped once"
          HistoryEventType.MOVED -> "Moved once"
          HistoryEventType.MISSED -> "Missed"
        }
    }
}

val EnglishStrings =
  RemindlyStrings(
    appName = "Remindly",
    tagline = "Never miss what matters",
    back = "Back",
    settingsTitle = "Settings & Defaults",
    addReminder = "Add Reminder",
    searchReminders = "Search reminders",
    searchPlaceholder = "Search reminders or notes…",
    clearSearch = "Clear search",
    sortLabel = "Sort",
    filterAll = "All",
    fix = "Fix",
    alarmPermissionBanner = "Alarm permission needed so reminders ring on time",
    emptyTitle = "Nothing scheduled yet",
    emptySubtitle = "Tap + to add a birthday, bill, medicine, or important date in seconds.",
    emptySearchTitle = "No matching reminders",
    emptySearchSubtitle = "Try a different keyword or clear your category filter.",
    clearFilters = "Clear filters",
    createFirstReminder = "Create your first reminder",
    saveReminder = "Save Reminder",
    updateReminder = "Update Reminder",
    newReminder = "New Reminder",
    editReminder = "Edit Reminder",
    done = "Done",
    pause = "Pause",
    resume = "Resume",
    edit = "Edit",
    delete = "Delete",
    undo = "Undo",
    cancel = "Cancel",
    restore = "Restore",
    deleteForever = "Delete forever",
    skipOccurrence = "Skip this occurrence",
    moveOccurrence = "Move this occurrence",
    missedBadge = "MISSED",
    pausedBadge = "Paused",
    movedBadge = "Moved",
    alarmLabel = "Alarm",
    notifyLabel = "Notify",
    sectionActivityAndRecovery = "Activity & Recovery",
    historyTitle = "Firing & Action History",
    historySubtitle = "See when alerts rang, completed, snoozed, or were missed",
    historyEmptyTitle = "No reminder activity yet",
    historyEmptySubtitle = "Alerts, completions, snoozes, and skips will appear here automatically.",
    clearHistory = "Clear log",
    clearHistoryConfirmTitle = "Clear history log?",
    clearHistoryConfirmBody = "This removes all past firing records. Your active reminders are unaffected.",
    recycleBinTitle = "Recycle Bin",
    recycleBinEmptySubtitle = "Deleted reminders can be restored here",
    recycleBinCountSubtitle = { count -> "$count deleted ${if (count == 1) "reminder" else "reminders"} • Tap to restore" },
    recycleBinEmptyStateTitle = "Recycle Bin is empty",
    recycleBinEmptyStateBody = "When you delete a reminder, it stays here safely until you restore or remove it permanently.",
    emptyBinAction = "Empty bin",
    emptyBinConfirmTitle = "Empty Recycle Bin?",
    emptyBinConfirmBody = "All deleted reminders in the bin will be permanently removed and cannot be recovered.",
    permanentDeleteTitle = "Delete permanently?",
    permanentDeleteBody = { title -> "\"$title\" will be permanently removed and cannot be recovered." },
    deletedAtPrefix = "Deleted",
    sectionSecurityAndLanguage = "Language & Privacy Lock",
    languageLabel = "App language",
    languageSubtitle = "Switch between English and हिन्दी across screens & widget",
    appLockLabel = "App Lock (PIN / Fingerprint)",
    appLockEnabledSubtitle = { bio -> if (bio) "Locked with 4-digit PIN & Biometric" else "Locked with 4-digit PIN" },
    appLockDisabledSubtitle = "Protect your reminders when opening the app",
    setPinTitle = "Set 4-digit App PIN",
    enterNewPinHint = "Enter 4-digit PIN",
    confirmPinHint = "Confirm 4-digit PIN",
    pinMismatchError = "PINs do not match",
    pinTooShortError = "Enter a 4-digit PIN",
    enableAppLock = "Enable App Lock",
    changePin = "Change PIN",
    disableAppLock = "Turn off",
    useFingerprintFace = "Unlock with Fingerprint / Face",
    lockScreenTitle = "Remindly is Locked",
    lockScreenSubtitle = "Enter your 4-digit PIN or use fingerprint to continue",
    lockScreenWrongPin = "Incorrect PIN. Try again.",
    unlockWithBiometric = "Use Fingerprint",
    usePinButton = "Use PIN",
    lockTimeoutLabel = "Re-lock after leaving app",
    lockTimeoutImmediate = "Immediately",
    lockTimeout1Min = "1 min",
    lockTimeout5Min = "5 min",
    homeWidgetSectionTitle = "Home Screen Widget",
    homeWidgetTitle = "Remindly Upcoming Widget",
    homeWidgetSubtitle = "See Missed & Today's reminders on your phone home screen",
    pinWidgetButton = "Add to Home Screen",
    widgetPinUnsupported = "Long-press your phone home screen and add the Remindly widget.",
    widgetPinRequested = "Follow the system prompt to place the Remindly widget.",
    widgetRefreshDone = "Widget refreshed",
    widgetTitle = "Upcoming Reminders",
    widgetEmpty = "All caught up",
    reliabilitySectionTitle = "Reliability & Permissions",
    reliabilityRowTitle = "Reliability Check & Phone Setup",
    backupSectionTitle = "Backup & Sharing",
    backupRowTitle = "Export, Share & Import (.remind)",
    alarmsAndSoundsSectionTitle = "Alarms & Sounds",
    alarmRingtoneLabel = "Alarm ringtone",
    vibrationPatternLabel = "Vibration pattern",
    snoozeDurationLabel = "Snooze duration",
    bypassDndLabel = "Alarms bypass Do Not Disturb",
    themePreviewTitle = "Live Preview",
    themeModeTitle = "Theme Mode",
    accentColorTitle = "Accent Palette",
    defaultsSectionTitle = "Defaults for New Reminders",
    replayWalkthroughTitle = "Replay welcome walkthrough",
    offlineBadgeText = "100% Offline • Local device time",
    navHome = "Home",
    navCalendar = "Calendar",
    navSettings = "Settings",
    nextUpLabel = "Next up",
    slideToDone = "Slide to done",
    lowPowerVisualsTitle = "Low power visuals",
    lowPowerVisualsSubtitle = "Disable blur & ambient motion to save battery",
    calendarEmptyDay = "Nothing scheduled on this day",
    selectedCountLabel = { count -> "$count selected" },
    previewTimelineTitle = "Scheduled alert timeline",
    singleModeLabel = "Single",
    bulkModeLabel = "Bulk",
    bulkAddTitle = "Bulk add",
    bulkQuickListTab = "Quick list",
    bulkCardBuilderTab = "Row builder",
    bulkPasteHint = "One person per line:\nRahul, 14 Mar\nPriya 22/07/1995\nAmit - 14 March 1995",
    bulkBatchDefaultsLabel = "Default tag & schedule",
    bulkAddRow = "Add another row",
    bulkParseToCards = "Customize rows",
    bulkReadyCount = { count -> "$count ready" },
    bulkSaveCount = { count -> if (count == 1) "Add 1 reminder" else "Add $count reminders" },
    bulkAddedSnackbar = { count -> if (count == 1) "Added 1 reminder" else "Added $count reminders" },
    bulkEmptyError = "Add at least one valid entry (e.g. Rahul, 14 Mar)",
    bulkAddAllCount = { count -> if (count > 0) "Add all ($count)" else "Add all" },
    bulkFixInvalidBanner = { count ->
      if (count == 1) "1 line needs fixing — edit it below" else "$count lines need fixing — edit them below"
    },
    bulkDuplicateWarning = { count ->
      if (count == 1) "1 duplicate entry will be skipped" else "$count duplicate entries will be skipped"
    },
    bulkOptionalDefaultsToggle = "Change default tag or time",
    sendWish = "Send wish",
    sendWishDialogTitle = "Send wish",
    sendWishViaWhatsApp = "WhatsApp",
    sendWishViaSms = "SMS",
    sendWishOtherApps = "Other apps",
    deleteConfirmTitle = "Delete reminder?",
    deleteConfirmBody = { title -> "\"$title\" will be moved to the Recycle Bin." },
    deleteMultipleConfirmTitle = { count -> "Delete $count reminders?" },
    deleteMultipleConfirmBody = { count -> "$count selected reminders will be moved to the Recycle Bin." },
    fontStyleTitle = "Font style",
    fontStyleSubtitle = "Clean typography for English & हिन्दी names",
    displaySizeTitle = "Display size",
    displaySizeSubtitle = "Scales text & spacing app-wide without restarting",
    liveFontPreviewSample = "Priya Sharma • प्रिया शर्मा",
    wished = "Wished",
    addOne = "Add one",
    advancedSection = "Advanced",
    advancedSectionSubtitle = "Specific time, custom alerts & notes",
    pasteFromClipboard = "Paste from clipboard",
    alreadyExists = "Already exists",
    duplicateInList = "Duplicate in list",
    includeAnyway = "Add anyway",
    skippedLabel = "Skipped",
    switchToRowBuilder = "Switch to row builder",
    switchToQuickPaste = "Back to quick paste",
    addOnThisDate = "Add on this date",
    todayButton = "Today",
    nameFieldLabel = "Name",
    nameFieldPlaceholder = "e.g. Priya Sharma, प्रिया शर्मा",
    nextAlertLabel = { summary -> "Next alert: $summary" },
    bulkSaveBirthdays = { count -> if (count == 1) "Add 1 birthday" else "Add $count birthdays" },
    sectionAppearance = "Appearance",
    sectionNotificationsAlarms = "Notifications & Alarms",
    sectionLanguagePrivacy = "Language & Privacy",
    sectionBackupData = "Backup & Data",
    sectionAbout = "About",
    settingsWarningBanner = "Alerts may be delayed — tap Fix to complete setup",
    tapToCustomize = "Change",
    hideCustomize = "Hide",
    todayMonthSummary = { todayCount, monthCount ->
      "$todayCount today · $monthCount this month"
    },
    todayHeroSubtitle = "Celebrating today",
    importFromContacts = "Import from contacts",
    contactsExplainTitle = "Import birthdays from Contacts",
    contactsExplainBody = "Remindly reads birthday events from your phone's contacts locally on this device to pre-fill a review checklist. Nothing is ever uploaded or shared.",
    contactsExplainAllow = "Continue",
    contactsChecklistTitle = "Birthdays in your Contacts",
    contactsChecklistSubtitle = { count -> "$count ready to import" },
    contactsChecklistEmptyTitle = "No birthdays found in Contacts",
    contactsChecklistEmptyBody = "Add birthdays to your phone contacts or use Bulk Add to paste a list.",
    contactsChecklistLoading = "Scanning phone contacts locally…",
    contactsImportButton = { count -> if (count == 1) "Import 1 birthday" else "Import $count birthdays" },
    contactsImportedSnackbar = { count -> if (count == 1) "Imported 1 birthday" else "Imported $count birthdays" },
    contactsPermissionDenied = "Contacts permission wasn't granted. You can still add or paste birthdays.",
    addYearLink = "+ Add birth year",
    removeYearLink = "Remove year",
    monthLabel = "Month",
    dayLabel = "Day",
    yearLabel = "Birth year",
    selectBirthdayTitle = "Select birthday",
    repeatAlwaysYearlyHint = "Repeats yearly automatically",
    wishTemplateLabel = "Template",
    copyMessage = "Copy",
    copiedToClipboard = "Copied wish to clipboard",
    bulkExamplesTitle = "Tap an example to try:",
    bulkValidStatus = "Ready",
    bulkFixStatus = "Needs fix",
    bulkDuplicateStatus = "Duplicate",
    calendarShowMonth = "Month view",
    calendarWeekCollapsed = "Week strip",
    onboardingSkip = "Skip",
    onboardingNext = "Continue",
    onboardingGetStarted = "Go to Home",
    onboardingAddFirstBirthday = "Add first birthday",
    timezoneAdvancedLabel = { zoneId -> "Device timezone: $zoneId" },
    sortAndFilterLabel = "Sort / Filter",
    enterNameToSave = "Enter a name to save",
    selectDateToSave = "Choose day & month to save",
    selectDayAndMonth = "Select day & month",
    wishAllCount = { count -> "Wish all ($count)" },
    wishAllDialogTitle = "Send birthday wishes",
    daySingular = "day",
    daysPlural = "days",
    groupExtra =
      RemindlyGroupExtraStrings(
        selectLabel = "Select",
        bulkEditAlertsLabel = "Alerts",
        bulkEditAlertsTitle = "When to remind you",
        bulkEditAlertsSubtitle = { count ->
          "Updates alerts for $count selected • names, birthdates & repeats stay unchanged"
        },
        bulkAlertsApplyButton = { count -> "Apply to $count selected" },
        bulkAlertsUpdatedSnackbar = { count ->
          if (count == 1) "Updated alerts for 1 reminder" else "Updated alerts for $count reminders"
        },
        groupsLabel = "Groups",
        allGroupsLabel = "All groups",
        newGroupLabel = "New group",
        editGroupLabel = "Edit group",
        manageGroupsLabel = "Manage groups",
        addToGroupLabel = "Group",
        groupNameLabel = "Group name",
        groupNamePlaceholder = "e.g. Office, College, School…",
        groupQuickPicksLabel = "Quick presets",
        groupColorLabel = "Tag color",
        groupAlertsTitle = "When to remind you (Group default)",
        groupApplyAlertsToMembers = "Apply these alerts to all group members",
        groupMembersTitle = { count -> "Members ($count selected)" },
        groupSearchContactsPlaceholder = "Search contacts / reminders…",
        groupNoContactsYet = "No saved reminders yet. You can add members later.",
        groupNoGroupsYet = "Create groups like Office, College, or School to manage reminders together.",
        groupSaveButton = "Save group",
        groupDeleteConfirmTitle = "Delete group?",
        groupDeleteConfirmBody = { name -> "Remove \"$name\"? Members will stay saved without a group." },
        groupRemoveFromGroup = "Remove from group",
        groupOptionalFieldLabel = "Group (optional)",
        groupNoneLabel = "No group",
        groupAddedMembersSnackbar = { count, groupName ->
          if (count == 1) "Added 1 reminder to $groupName" else "Added $count reminders to $groupName"
        },
        groupSavedSnackbar = { name -> "Saved group \"$name\"" },
        editPreviewLabel = "Edit preview",
        previewNameLabel = "Preview name",
        previewNoteLabel = "Preview note",
        previewResetLabel = "Reset",
        editEntryLabel = "Edit entry",
      ),
  )

val HindiStrings =
  RemindlyStrings(
    appName = "Remindly",
    tagline = "जो ज़रूरी है, उसे कभी न भूलें",
    back = "वापस",
    settingsTitle = "सेटिंग्स और डिफ़ॉल्ट",
    addReminder = "रिमाइंडर जोड़ें",
    searchReminders = "रिमाइंडर खोजें",
    searchPlaceholder = "रिमाइंडर या नोट्स खोजें…",
    clearSearch = "खोज साफ़ करें",
    sortLabel = "क्रम",
    filterAll = "सभी",
    fix = "ठीक करें",
    alarmPermissionBanner = "समय पर अलार्म बजने के लिए अनुमति ज़रूरी है",
    emptyTitle = "अभी कोई रिमाइंडर नहीं",
    emptySubtitle = "जन्मदिन, बिल, दवाई या खास तारीख सेकंडों में जोड़ने के लिए + दबाएं।",
    emptySearchTitle = "कोई मिलता रिमाइंडर नहीं",
    emptySearchSubtitle = "दूसरा शब्द आज़माएं या श्रेणी फ़िल्टर हटाएं।",
    clearFilters = "फ़िल्टर हटाएं",
    createFirstReminder = "पहला रिमाइंडर बनाएं",
    saveReminder = "रिमाइंडर सहेजें",
    updateReminder = "रिमाइंडर अपडेट करें",
    newReminder = "नया रिमाइंडर",
    editReminder = "रिमाइंडर बदलें",
    done = "पूरा हुआ",
    pause = "रोकें",
    resume = "फिर शुरू करें",
    edit = "बदलें",
    delete = "हटाएं",
    undo = "वापस लाएं",
    cancel = "रद्द करें",
    restore = "वापस लाएं",
    deleteForever = "हमेशा के लिए हटाएं",
    skipOccurrence = "सिर्फ़ इस बार छोड़ें",
    moveOccurrence = "सिर्फ़ इस बार समय बदलें",
    missedBadge = "छूट गया",
    pausedBadge = "रोका गया",
    movedBadge = "बदला गया",
    alarmLabel = "अलार्म",
    notifyLabel = "सूचना",
    sectionActivityAndRecovery = "गतिविधि और रीसायकल बिन",
    historyTitle = "अलर्ट और गतिविधि लॉग",
    historySubtitle = "जानें कि कब अलार्म बजा, पूरा हुआ, स्नूज़ हुआ या छूटा",
    historyEmptyTitle = "अभी कोई गतिविधि नहीं",
    historyEmptySubtitle = "बजे हुए अलर्ट, पूरे किए गए कार्य और स्नूज़ यहाँ दिखेंगे।",
    clearHistory = "लॉग साफ़ करें",
    clearHistoryConfirmTitle = "इतिहास लॉग साफ़ करें?",
    clearHistoryConfirmBody = "इससे पुराने रिकॉर्ड हट जाएंगे। आपके सक्रिय रिमाइंडर सुरक्षित रहेंगे।",
    recycleBinTitle = "रीसायकल बिन",
    recycleBinEmptySubtitle = "हटाए गए रिमाइंडर यहाँ से वापस लाएं",
    recycleBinCountSubtitle = { count -> "$count हटाए गए रिमाइंडर • वापस लाने के लिए टैप करें" },
    recycleBinEmptyStateTitle = "रीसायकल बिन खाली है",
    recycleBinEmptyStateBody = "हटाए गए रिमाइंडर यहाँ सुरक्षित रहते हैं जब तक आप उन्हें वापस न लाएं या हमेशा के लिए न हटाएं।",
    emptyBinAction = "बिन खाली करें",
    emptyBinConfirmTitle = "रीसायकल बिन खाली करें?",
    emptyBinConfirmBody = "बिन के सभी रिमाइंडर हमेशा के लिए हट जाएंगे और वापस नहीं आएंगे।",
    permanentDeleteTitle = "हमेशा के लिए हटाएं?",
    permanentDeleteBody = { title -> "\"$title\" हमेशा के लिए हट जाएगा और वापस नहीं लाया जा सकेगा।" },
    deletedAtPrefix = "हटाया गया",
    sectionSecurityAndLanguage = "भाषा और ऐप लॉक",
    languageLabel = "ऐप की भाषा",
    languageSubtitle = "English और हिन्दी के बीच तुरंत बदलें",
    appLockLabel = "ऐप लॉक (PIN / फ़िंगरप्रिंट)",
    appLockEnabledSubtitle = { bio -> if (bio) "4-अंक PIN और फ़िंगरप्रिंट से सुरक्षित" else "4-अंक PIN से सुरक्षित" },
    appLockDisabledSubtitle = "ऐप खोलते समय अपने रिमाइंडर सुरक्षित रखें",
    setPinTitle = "4-अंकों का ऐप PIN सेट करें",
    enterNewPinHint = "4-अंक का PIN डालें",
    confirmPinHint = "PIN की पुष्टि करें",
    pinMismatchError = "दोनों PIN मेल नहीं खाते",
    pinTooShortError = "4-अंक का PIN दर्ज करें",
    enableAppLock = "ऐप लॉक चालू करें",
    changePin = "PIN बदलें",
    disableAppLock = "बंद करें",
    useFingerprintFace = "फ़िंगरप्रिंट / फेस से अनलॉक करें",
    lockScreenTitle = "Remindly लॉक है",
    lockScreenSubtitle = "आगे बढ़ने के लिए 4-अंक PIN डालें या फ़िंगरप्रिंट उपयोग करें",
    lockScreenWrongPin = "गलत PIN, फिर से प्रयास करें।",
    unlockWithBiometric = "फ़िंगरप्रिंट से खोलें",
    usePinButton = "PIN डालें",
    lockTimeoutLabel = "ऐप छोड़ने के बाद लॉक समय",
    lockTimeoutImmediate = "तुरंत",
    lockTimeout1Min = "1 मिनट",
    lockTimeout5Min = "5 मिनट",
    homeWidgetSectionTitle = "होम स्क्रीन विजेट",
    homeWidgetTitle = "Remindly आगामी विजेट",
    homeWidgetSubtitle = "फ़ोन की होम स्क्रीन पर आज और छूटे हुए रिमाइंडर देखें",
    pinWidgetButton = "होम स्क्रीन पर जोड़ें",
    widgetPinUnsupported = "अपने फ़ोन की होम स्क्रीन पर देर तक दबाएं और Remindly विजेट जोड़ें।",
    widgetPinRequested = "विजेट जोड़ने के लिए स्क्रीन पर दिए निर्देश का पालन करें।",
    widgetRefreshDone = "विजेट अपडेट किया गया",
    widgetTitle = "आगामी रिमाइंडर",
    widgetEmpty = "कोई बाकी रिमाइंडर नहीं",
    reliabilitySectionTitle = "भरोसेमंद अलार्म और अनुमतियाँ",
    reliabilityRowTitle = "रिलायबिलिटी जांच और फ़ोन सेटअप",
    backupSectionTitle = "बैकअप और शेयरिंग",
    backupRowTitle = "एक्सपोर्ट, शेयर और इम्पोर्ट (.remind)",
    alarmsAndSoundsSectionTitle = "अलार्म और आवाज़",
    alarmRingtoneLabel = "अलार्म रिंगटोन",
    vibrationPatternLabel = "वाइब्रेशन पैटर्न",
    snoozeDurationLabel = "स्नूज़ अवधि",
    bypassDndLabel = "Do Not Disturb में भी अलार्म बजे",
    themePreviewTitle = "लाइव झलक",
    themeModeTitle = "थीम मोड",
    accentColorTitle = "रंग पैलेट",
    defaultsSectionTitle = "नए रिमाइंडर के डिफ़ॉल्ट",
    replayWalkthroughTitle = "स्वागत परिचय फिर देखें",
    offlineBadgeText = "100% ऑफ़लाइन • फ़ोन का स्थानीय समय",
    navHome = "होम",
    navCalendar = "कैलेंडर",
    navSettings = "सेटिंग्स",
    nextUpLabel = "अगला रिमाइंडर",
    slideToDone = "पूरा करने के लिए स्लाइड करें",
    lowPowerVisualsTitle = "कम बैटरी विज़ुअल मोड",
    lowPowerVisualsSubtitle = "बैटरी बचाने के लिए ब्लर और एनिमेशन बंद करें",
    calendarEmptyDay = "इस दिन कोई रिमाइंडर नहीं है",
    selectedCountLabel = { count -> "$count चुने गए" },
    previewTimelineTitle = "अलर्ट टाइमलाइन झलक",
    singleModeLabel = "एकल",
    bulkModeLabel = "बल्क",
    bulkAddTitle = "बल्क जोड़ें",
    bulkQuickListTab = "त्वरित सूची",
    bulkCardBuilderTab = "कार्ड बिल्डर",
    bulkPasteHint = "हर पंक्ति में एक नाम और तारीख:\nराहुल, 14 Mar\nप्रिया 22/07/1995\nअमित - 14 March 1995",
    bulkBatchDefaultsLabel = "डिफ़ॉल्ट टैग और दोहराव",
    bulkAddRow = "एक और पंक्ति जोड़ें",
    bulkParseToCards = "पंक्तियाँ अलग-अलग बदलें",
    bulkReadyCount = { count -> "$count तैयार" },
    bulkSaveCount = { count -> "$count रिमाइंडर जोड़ें" },
    bulkAddedSnackbar = { count -> "$count रिमाइंडर जोड़े गए" },
    bulkEmptyError = "कम से कम एक सही नाम और तारीख लिखें (जैसे राहुल, 14 Mar)",
    bulkAddAllCount = { count -> if (count > 0) "सभी जोड़ें ($count)" else "सभी जोड़ें" },
    bulkFixInvalidBanner = { count ->
      if (count == 1) "1 पंक्ति समझ नहीं आई — नीचे सुधारें" else "$count पंक्तियाँ समझ नहीं आईं — नीचे सुधारें"
    },
    bulkDuplicateWarning = { count ->
      if (count == 1) "1 दोहरी प्रविष्टि छोड़ दी जाएगी" else "$count दोहरी प्रविष्टियाँ छोड़ दी जाएँगी"
    },
    bulkOptionalDefaultsToggle = "डिफ़ॉल्ट टैग या समय बदलें",
    sendWish = "शुभकामना भेजें",
    sendWishDialogTitle = "शुभकामना संदेश भेजें",
    sendWishViaWhatsApp = "WhatsApp",
    sendWishViaSms = "SMS",
    sendWishOtherApps = "अन्य ऐप",
    deleteConfirmTitle = "रिमाइंडर हटाएं?",
    deleteConfirmBody = { title -> "\"$title\" रीसायकल बिन में भेज दिया जाएगा।" },
    deleteMultipleConfirmTitle = { count -> "$count रिमाइंडर हटाएं?" },
    deleteMultipleConfirmBody = { count -> "चुने गए $count रिमाइंडर रीसायकल बिन में भेज दिए जाएंगे।" },
    fontStyleTitle = "फ़ॉन्ट शैली",
    fontStyleSubtitle = "English और हिन्दी देवनागरी नामों के लिए",
    displaySizeTitle = "डिस्प्ले का आकार",
    displaySizeSubtitle = "बिना रीस्टार्ट के पूरे ऐप में तुरंत लागू होता है",
    liveFontPreviewSample = "Priya Sharma • प्रिया शर्मा",
    wished = "बधाई दी",
    addOne = "एक जोड़ें",
    advancedSection = "अतिरिक्त विकल्प",
    advancedSectionSubtitle = "निश्चित समय, अतिरिक्त अलर्ट और नोट्स",
    pasteFromClipboard = "क्लिपबोर्ड से पेस्ट करें",
    alreadyExists = "पहले से मौजूद",
    duplicateInList = "सूची में दोहराया गया",
    includeAnyway = "फिर भी जोड़ें",
    skippedLabel = "छोड़ा गया",
    switchToRowBuilder = "पंक्ति बिल्डर खोलें",
    switchToQuickPaste = "त्वरित पेस्ट पर वापस",
    addOnThisDate = "इस तारीख पर जोड़ें",
    todayButton = "आज",
    nameFieldLabel = "नाम",
    nameFieldPlaceholder = "जैसे प्रिया शर्मा, Priya",
    nextAlertLabel = { summary -> "अगला अलर्ट: $summary" },
    bulkSaveBirthdays = { count -> "$count जन्मदिन जोड़ें" },
    sectionAppearance = "रूप और थीम",
    sectionNotificationsAlarms = "सूचनाएं और अलार्म",
    sectionLanguagePrivacy = "भाषा और गोपनीयता",
    sectionBackupData = "बैकअप और डेटा",
    sectionAbout = "ऐप के बारे में",
    settingsWarningBanner = "अलर्ट देर से आ सकते हैं — सेटअप पूरा करने के लिए ठीक करें दबाएं",
    tapToCustomize = "बदलें",
    hideCustomize = "छुपाएं",
    todayMonthSummary = { todayCount, monthCount ->
      "आज $todayCount · इस महीने $monthCount"
    },
    todayHeroSubtitle = "आज का खास दिन",
    importFromContacts = "कॉन्टैक्ट्स से जोड़ें",
    contactsExplainTitle = "कॉन्टैक्ट्स से जन्मदिन जोड़ें",
    contactsExplainBody = "Remindly केवल आपके फ़ोन के कॉन्टैक्ट्स से जन्मदिन पढ़ता है ताकि आप सूची देखकर चुन सकें। कोई डेटा कहीं अपलोड नहीं होता।",
    contactsExplainAllow = "आगे बढ़ें",
    contactsChecklistTitle = "आपके कॉन्टैक्ट्स में जन्मदिन",
    contactsChecklistSubtitle = { count -> "$count जोड़ने के लिए तैयार" },
    contactsChecklistEmptyTitle = "कॉन्टैक्ट्स में कोई जन्मदिन नहीं मिला",
    contactsChecklistEmptyBody = "फ़ोन कॉन्टैक्ट्स में जन्मदिन जोड़ें या बल्क जोड़ें का उपयोग करें।",
    contactsChecklistLoading = "फ़ोन कॉन्टैक्ट्स स्कैन हो रहे हैं…",
    contactsImportButton = { count -> "$count जन्मदिन जोड़ें" },
    contactsImportedSnackbar = { count -> "$count जन्मदिन जोड़े गए" },
    contactsPermissionDenied = "कॉन्टैक्ट्स अनुमति नहीं दी गई। आप फिर भी जन्मदिन टाइप या पेस्ट कर सकते हैं।",
    addYearLink = "+ जन्म वर्ष जोड़ें",
    removeYearLink = "वर्ष हटाएं",
    monthLabel = "महीना",
    dayLabel = "दिन",
    yearLabel = "जन्म वर्ष",
    selectBirthdayTitle = "जन्मदिन चुनें",
    repeatAlwaysYearlyHint = "हर साल अपने आप दोहराया जाएगा",
    wishTemplateLabel = "संदेश शैली",
    copyMessage = "कॉपी करें",
    copiedToClipboard = "संदेश क्लिपबोर्ड पर कॉपी हो गया",
    bulkExamplesTitle = "आज़माने के लिए उदाहरण पर टैप करें:",
    bulkValidStatus = "तैयार",
    bulkFixStatus = "सुधारें",
    bulkDuplicateStatus = "दोहराव",
    calendarShowMonth = "महीना देखें",
    calendarWeekCollapsed = "सप्ताह पट्टी",
    onboardingSkip = "छोड़ें",
    onboardingNext = "आगे बढ़ें",
    onboardingGetStarted = "होम पर जाएं",
    onboardingAddFirstBirthday = "पहला जन्मदिन जोड़ें",
    timezoneAdvancedLabel = { zoneId -> "डिवाइस समय क्षेत्र: $zoneId" },
    sortAndFilterLabel = "क्रम / फ़िल्टर",
    enterNameToSave = "सहेजने के लिए नाम लिखें",
    selectDateToSave = "सहेजने के लिए तारीख चुनें",
    selectDayAndMonth = "दिन और महीना चुनें",
    wishAllCount = { count -> "सभी को बधाई दें ($count)" },
    wishAllDialogTitle = "जन्मदिन की शुभकामनाएं भेजें",
    daySingular = "दिन",
    daysPlural = "दिन",
    groupExtra =
      RemindlyGroupExtraStrings(
        selectLabel = "चुनें",
        bulkEditAlertsLabel = "अलर्ट",
        bulkEditAlertsTitle = "कब याद दिलाएं",
        bulkEditAlertsSubtitle = { count ->
          "चुने गए $count के अलर्ट बदलेंगे • नाम, जन्मतिथि और दोहराव नहीं बदलेंगे"
        },
        bulkAlertsApplyButton = { count -> "चुने गए $count पर लागू करें" },
        bulkAlertsUpdatedSnackbar = { count -> "$count रिमाइंडर के अलर्ट अपडेट किए गए" },
        groupsLabel = "समूह",
        allGroupsLabel = "सभी समूह",
        newGroupLabel = "नया समूह",
        editGroupLabel = "समूह बदलें",
        manageGroupsLabel = "समूह प्रबंधन",
        addToGroupLabel = "समूह",
        groupNameLabel = "समूह का नाम",
        groupNamePlaceholder = "जैसे Office, College, School…",
        groupQuickPicksLabel = "त्वरित नाम",
        groupColorLabel = "टैग रंग",
        groupAlertsTitle = "समूह के लिए कब याद दिलाएं",
        groupApplyAlertsToMembers = "ये अलर्ट समूह के सभी सदस्यों पर लागू करें",
        groupMembersTitle = { count -> "सदस्य ($count चुने गए)" },
        groupSearchContactsPlaceholder = "संपर्क / रिमाइंडर खोजें…",
        groupNoContactsYet = "अभी कोई रिमाइंडर नहीं है। आप बाद में जोड़ सकते हैं।",
        groupNoGroupsYet = "Office, College या School जैसे समूह बनाएं ताकि सब एक साथ संभल सकें।",
        groupSaveButton = "समूह सहेजें",
        groupDeleteConfirmTitle = "समूह हटाएं?",
        groupDeleteConfirmBody = { name -> "\"$name\" समूह हटाएं? सभी सदस्य बिना समूह के सुरक्षित रहेंगे।" },
        groupRemoveFromGroup = "समूह से हटाएं",
        groupOptionalFieldLabel = "समूह (वैकल्पिक)",
        groupNoneLabel = "कोई समूह नहीं",
        groupAddedMembersSnackbar = { count, groupName -> "$count रिमाइंडर \"$groupName\" में जोड़े गए" },
        groupSavedSnackbar = { name -> "समूह \"$name\" सहेजा गया" },
        editPreviewLabel = "झलक बदलें",
        previewNameLabel = "झलक नाम",
        previewNoteLabel = "झलक नोट",
        previewResetLabel = "रीसेट",
        editEntryLabel = "प्रविष्टि बदलें",
      ),
  )

fun stringsForLanguage(language: AppLanguage): RemindlyStrings =
  when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.HINDI -> HindiStrings
  }

val LocalStrings = compositionLocalOf { EnglishStrings }

@Composable
fun ProvideAppLanguage(
  language: AppLanguage,
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalStrings provides stringsForLanguage(language)) {
    content()
  }
}

fun Context.localizedContext(language: AppLanguage): Context {
  val locale = Locale(language.tag)
  val config = Configuration(resources.configuration)
  config.setLocale(locale)
  return createConfigurationContext(config)
}
