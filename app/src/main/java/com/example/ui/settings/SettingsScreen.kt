package com.example.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ImportExport
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.alarm.AlarmSoundPlayer
import com.example.alarm.PermissionAndOemHelper
import com.example.domain.model.AlarmSoundOption
import com.example.domain.model.AppDisplaySize
import com.example.domain.model.AppFontFamily
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppThemeMode
import com.example.domain.model.DeliveryChannel
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderBucket
import com.example.domain.model.ReminderCategory
import com.example.domain.model.RepeatRuleType
import com.example.domain.model.VibrationPatternOption
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.security.AppLockManager
import com.example.ui.components.IstTimePickerDialog
import com.example.ui.components.ReminderCard
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.AmbientOrbBackground
import com.example.ui.theme.AnimatedCheckmark
import com.example.ui.theme.FadingSnapChipLazyRow
import com.example.ui.theme.GlassIconButton
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSwitch
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.RemindlyTokens
import com.example.ui.theme.rememberAppFontFamily
import com.example.ui.theme.tabular
import com.example.ui.theme.visualPaletteFor
import com.example.widget.RemindlyWidgetUpdater
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  viewModel: SettingsViewModel,
  onNavigateBack: () -> Unit,
  onOpenReliabilityCheck: () -> Unit,
  onOpenBackupShare: () -> Unit,
  onOpenHistory: () -> Unit,
  onOpenRecycleBin: () -> Unit,
  onReplayOnboarding: () -> Unit,
  onScrolledChanged: (Boolean) -> Unit = {},
  showBackButton: Boolean = true,
  extraBottomPadding: Dp = RemindlyTokens.Spacing.bottomNavClearance,
) {
  val context = LocalContext.current
  val strings = LocalStrings.current
  val palette = LocalRemindlyPalette.current
  val haptic = LocalHapticFeedback.current
  val prefs by viewModel.preferences.collectAsStateWithLifecycle()
  val deletedCount by viewModel.deletedRemindersCount.collectAsStateWithLifecycle()
  val historyCount by viewModel.historyCount.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  var showDefaultTimePicker by remember { mutableStateOf(false) }
  var showSoundPicker by remember { mutableStateOf(false) }
  var showPinDialog by remember { mutableStateOf(false) }
  var refreshTick by remember { mutableIntStateOf(0) }
  val reliabilityStatus =
    remember(refreshTick) { PermissionAndOemHelper.inspectStatus(context) }
  val biometricAvailable = remember(context) { AppLockManager.canUseBiometric(context) }
  var hiddenTestTapCount by remember { mutableIntStateOf(0) }
  var showHiddenTestSection by remember { mutableStateOf(false) }

  // 5 collapsible sections — only Appearance expanded by default
  var appearanceExpanded by rememberSaveable { mutableStateOf(true) }
  var notificationsExpanded by rememberSaveable { mutableStateOf(false) }
  var languagePrivacyExpanded by rememberSaveable { mutableStateOf(false) }
  var backupDataExpanded by rememberSaveable { mutableStateOf(false) }
  var aboutExpanded by rememberSaveable { mutableStateOf(false) }

  val soundPlayer = remember(context) { AlarmSoundPlayer(context) }
  val scrollState = rememberScrollState()

  LaunchedEffect(scrollState) {
    snapshotFlow { scrollState.value > 12 }
      .distinctUntilChanged()
      .collect { scrolled -> onScrolledChanged(scrolled) }
  }

  LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
    refreshTick++
  }

  DisposableEffect(Unit) {
    onDispose { soundPlayer.stop() }
  }

  var previewTitle by rememberSaveable { mutableStateOf("Ananya's Birthday") }
  var previewNote by rememberSaveable { mutableStateOf("Order dark chocolate cake") }
  var previewCategoryName by rememberSaveable { mutableStateOf(ReminderCategory.BIRTHDAY.name) }
  var isEditingPreview by rememberSaveable { mutableStateOf(false) }
  val previewCategory =
    remember(previewCategoryName) {
      ReminderCategory.entries.firstOrNull { it.name == previewCategoryName }
        ?: ReminderCategory.BIRTHDAY
    }

  val nowMillis = remember { System.currentTimeMillis() }
  val previewReminder =
    remember(previewTitle, previewNote, previewCategory, prefs.defaultHour, prefs.defaultMinute) {
      val today = IstDate.today(nowMillis)
      Reminder(
        id = 999L,
        title = previewTitle.ifBlank { "Ananya's Birthday" },
        note = previewNote,
        category = previewCategory,
        anchorYear = today.year - 24,
        anchorMonth = today.month,
        anchorDay = today.day,
        yearKnown = true,
        hasExplicitTime = false,
        hour = prefs.defaultHour,
        minute = prefs.defaultMinute,
        repeatRule = RepeatRuleType.YEARLY,
        nextOccurrenceEpochMillis = today.toEpochMillis(prefs.defaultHour, prefs.defaultMinute),
      )
    }

  val effectiveBottomPadding = maxOf(extraBottomPadding, RemindlyTokens.Spacing.bottomNavClearance)
  val activeFontFamily = rememberAppFontFamily(prefs.fontFamily)

  AmbientOrbBackground {
    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
      ) {
        // Header
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          if (showBackButton) {
            GlassIconButton(
              icon = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = strings.back,
              size = 48.dp,
              onClick = onNavigateBack,
              modifier = Modifier.testTag("settings_back_button"),
            )
          }
          Text(
            text = strings.settingsTitle,
            style = MaterialTheme.typography.displaySmall,
            color = palette.textPrimary,
          )
        }

        // Single Sticky Editable Live Preview Card pinned at the top
        GlassSurface(
          level = GlassLevel.BAR,
          shape = RoundedCornerShape(RemindlyTokens.Radius.md),
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 20.dp, end = 20.dp, bottom = 10.dp)
              .testTag("font_live_preview_box"),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text(
                  text = strings.themePreviewTitle.uppercase(),
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = activeFontFamily,
                    fontWeight = FontWeight.Bold,
                  ),
                  color = palette.primaryAccent,
                )
                Text(
                  text = "${prefs.themeMode.label} • ${prefs.fontFamily.label} • ${prefs.displaySize.label}",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = activeFontFamily),
                  color = palette.textSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                val isCustomPreview =
                  previewTitle != "Ananya's Birthday" ||
                    previewNote != "Order dark chocolate cake" ||
                    previewCategory != ReminderCategory.BIRTHDAY
                if (isEditingPreview && isCustomPreview) {
                  Text(
                    text = strings.previewResetLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.textSecondary,
                    modifier =
                      Modifier.clip(RoundedCornerShape(8.dp))
                        .clickable {
                          previewTitle = "Ananya's Birthday"
                          previewNote = "Order dark chocolate cake"
                          previewCategoryName = ReminderCategory.BIRTHDAY.name
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                        .testTag("settings_reset_preview_button"),
                  )
                }

                Box(
                  modifier =
                    Modifier.clip(RoundedCornerShape(10.dp))
                      .background(
                        if (isEditingPreview) palette.primaryAccent
                        else palette.primaryAccent.copy(alpha = 0.14f)
                      )
                      .clickable { isEditingPreview = !isEditingPreview }
                      .padding(horizontal = 10.dp, vertical = 5.dp)
                      .testTag("settings_edit_preview_button"),
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = if (isEditingPreview) Icons.Rounded.Check else Icons.Outlined.Edit,
                      contentDescription = strings.editPreviewLabel,
                      tint = if (isEditingPreview) palette.onPrimaryAccent else palette.primaryAccent,
                      modifier = Modifier.size(13.dp),
                    )
                    Text(
                      text = if (isEditingPreview) strings.done else strings.editPreviewLabel,
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                      color = if (isEditingPreview) palette.onPrimaryAccent else palette.primaryAccent,
                    )
                  }
                }
              }
            }

            AnimatedVisibility(
              visible = isEditingPreview,
              enter = fadeIn(tween(150)) + expandVertically(tween(180)),
              exit = fadeOut(tween(120)) + shrinkVertically(tween(160)),
            ) {
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.cardSolidFallback)
                    .border(1.dp, palette.primaryAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = strings.previewNameLabel.uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.textSecondary,
                )
                BasicTextField(
                  value = previewTitle,
                  onValueChange = { previewTitle = it },
                  singleLine = true,
                  textStyle = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = activeFontFamily,
                    color = palette.textPrimary,
                  ),
                  cursorBrush = SolidColor(palette.primaryAccent),
                  modifier = Modifier.fillMaxWidth().testTag("settings_preview_title_input"),
                )
                GlassDivider()
                Text(
                  text = strings.previewNoteLabel.uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.textSecondary,
                )
                BasicTextField(
                  value = previewNote,
                  onValueChange = { previewNote = it },
                  singleLine = true,
                  textStyle = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = activeFontFamily,
                    color = palette.textPrimary,
                  ),
                  cursorBrush = SolidColor(palette.primaryAccent),
                  modifier = Modifier.fillMaxWidth().testTag("settings_preview_note_input"),
                )
                Row(
                  modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  ReminderCategory.entries.forEach { cat ->
                    val selected = previewCategory == cat
                    Box(
                      modifier =
                        Modifier.clip(RoundedCornerShape(10.dp))
                          .background(
                            if (selected) palette.primaryAccent.copy(alpha = 0.18f)
                            else palette.background.copy(alpha = 0.45f)
                          )
                          .border(
                            1.dp,
                            if (selected) palette.primaryAccent else palette.glassBorderBottom,
                            RoundedCornerShape(10.dp),
                          )
                          .clickable { previewCategoryName = cat.name }
                          .padding(horizontal = 9.dp, vertical = 4.dp),
                    ) {
                      Text(
                        text = strings.categoryName(cat),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) palette.primaryAccent else palette.textSecondary,
                      )
                    }
                  }
                }
              }
            }

            ReminderCard(
              reminder = previewReminder,
              bucket = ReminderBucket.TODAY,
              nowMillis = nowMillis,
              onClick = { isEditingPreview = !isEditingPreview },
              onMarkDone = {},
              onTogglePause = {},
              onDelete = {},
              showActionsMenu = false,
            )

            Text(
              text = "${previewReminder.title} • ${strings.liveFontPreviewSample}",
              style =
                MaterialTheme.typography.labelMedium.copy(
                  fontFamily = activeFontFamily,
                  fontWeight = FontWeight.Medium,
                ),
              color = palette.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Persistent top warning banner pinned above scroll list when Notifications / Exact Alarm / Battery missing
        if (!reliabilityStatus.allReliabilityChecksPassed) {
          GlassSurface(
            level = GlassLevel.CARD,
            shape = RoundedCornerShape(RemindlyTokens.Radius.card),
            tintOverlay = palette.warningColor,
            accentBorder = palette.warningColor.copy(alpha = 0.55f),
            onClick = onOpenReliabilityCheck,
            modifier =
              Modifier.fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 10.dp)
                .testTag("settings_warning_banner"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = palette.warningColor,
                modifier = Modifier.size(20.dp),
              )
              Text(
                text = strings.settingsWarningBanner,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = palette.textPrimary,
                modifier = Modifier.weight(1f),
              )
              GlassPillButton(
                text = strings.fix,
                isPrimary = true,
                onClick = onOpenReliabilityCheck,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("settings_warning_fix_button"),
              )
            }
          }
        }

        Column(
          modifier =
            Modifier.weight(1f)
              .fillMaxWidth()
              .verticalScroll(scrollState)
              .padding(start = 20.dp, end = 20.dp, top = 4.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {

        // 1. APPEARANCE (expanded by default)
        SettingsCollapsibleSection(
          title = strings.sectionAppearance,
          summary = "${prefs.themeMode.label} • ${prefs.fontFamily.label} • ${prefs.displaySize.label}",
          icon = Icons.Outlined.Palette,
          expanded = appearanceExpanded,
          onToggle = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            appearanceExpanded = !appearanceExpanded
          },
          headerTestTag = "section_appearance",
        ) {
          val systemDark = isSystemInDarkTheme()

          // Theme Mode Carousel (snap-scroll with right-edge fade + auto-scroll selected into view)
          Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = strings.themeModeTitle,
              style = MaterialTheme.typography.titleSmall,
              color = palette.textPrimary,
              modifier = Modifier.padding(horizontal = 16.dp),
            )

            FadingSnapChipLazyRow(
              selectedIndex = AppThemeMode.entries.indexOf(prefs.themeMode),
              contentPadding = PaddingValues(start = 16.dp, end = 28.dp, top = 2.dp, bottom = 2.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(AppThemeMode.entries, key = { it.name }) { mode ->
                ThemeMiniPreviewCard(
                  mode = mode,
                  selected = prefs.themeMode == mode,
                  systemDark = systemDark,
                  onClick = { viewModel.setThemeMode(mode) },
                )
              }
            }
          }

          GlassDivider()

          // Font Style & Display Size controls (live preview is pinned sticky at the top)
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .padding(16.dp)
                .testTag("typography_display_section"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {

            // Font Style Picker
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Outlined.TextFields,
                  contentDescription = null,
                  tint = palette.primaryAccent,
                )
                Column {
                  Text(
                    text = strings.fontStyleTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                  )
                  Text(
                    text = strings.fontStyleSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                  )
                }
              }

              FadingSnapChipLazyRow(
                selectedIndex = AppFontFamily.entries.indexOf(prefs.fontFamily),
                contentPadding = PaddingValues(start = 0.dp, end = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(AppFontFamily.entries, key = { it.name }) { font ->
                  val selected = prefs.fontFamily == font
                  val chipFontFamily = rememberAppFontFamily(font)
                  val chipFill by
                    animateColorAsState(
                      targetValue =
                        if (selected) palette.primaryAccent.copy(alpha = 0.16f)
                        else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.10f else 0.50f),
                      animationSpec = tween(160),
                      label = "font_chip_fill",
                    )
                  val chipBorder by
                    animateColorAsState(
                      targetValue = if (selected) palette.primaryAccent else palette.glassBorderBottom,
                      animationSpec = tween(160),
                      label = "font_chip_border",
                    )
                  val chipText by
                    animateColorAsState(
                      targetValue = if (selected) palette.primaryAccent else palette.textPrimary,
                      animationSpec = tween(160),
                      label = "font_chip_text",
                    )
                  Box(
                    modifier =
                      Modifier.clip(RoundedCornerShape(RemindlyTokens.Radius.chip))
                        .background(chipFill)
                        .border(1.dp, chipBorder, RoundedCornerShape(RemindlyTokens.Radius.chip))
                        .clickable {
                          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                          viewModel.setFontFamily(font)
                        }
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("font_family_${font.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = font.label,
                      style =
                        MaterialTheme.typography.labelMedium.copy(
                          fontFamily = chipFontFamily,
                          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                      color = chipText,
                      maxLines = 1,
                    )
                  }
                }
              }
            }

            // Display Size Segmented Control (S / M / L / XL never clips or wraps, scales live below)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                  Text(
                    text = strings.displaySizeTitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                  )
                  Text(
                    text = strings.displaySizeSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                  )
                }
                Text(
                  text = prefs.displaySize.label,
                  style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                  color = palette.primaryAccent,
                )
              }

              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(RemindlyTokens.Radius.chip))
                    .background(palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.14f else 0.55f))
                    .border(1.dp, palette.glassBorderBottom, RoundedCornerShape(RemindlyTokens.Radius.chip))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                AppDisplaySize.entries.forEach { sizeOption ->
                  val selected = prefs.displaySize == sizeOption
                  val shortCode =
                    when (sizeOption) {
                      AppDisplaySize.SMALL -> "S"
                      AppDisplaySize.MEDIUM -> "M"
                      AppDisplaySize.LARGE -> "L"
                      AppDisplaySize.EXTRA_LARGE -> "XL"
                    }
                  val segBrush =
                    if (selected) palette.accentBrush
                    else androidx.compose.ui.graphics.SolidColor(Color.Transparent)
                  val segFg by
                    animateColorAsState(
                      targetValue = if (selected) palette.onAccentGradient else palette.textPrimary,
                      animationSpec = tween(160),
                      label = "display_seg_fg",
                    )
                  Box(
                    modifier =
                      Modifier.weight(1f)
                        .clip(RoundedCornerShape(RemindlyTokens.Radius.xs))
                        .background(segBrush)
                        .clickable {
                          haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                          viewModel.setDisplaySize(sizeOption)
                        }
                        .minimumInteractiveComponentSize()
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .testTag("display_size_${sizeOption.name.lowercase()}"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Text(
                      text = shortCode,
                      style =
                        MaterialTheme.typography.labelLarge.copy(
                          fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                      color = segFg,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }

          GlassDivider()

          // Low power visuals
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = strings.lowPowerVisualsTitle,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary,
              )
              Text(
                text = strings.lowPowerVisualsSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
            GlassSwitch(
              checked = prefs.lowPowerVisuals,
              onCheckedChange = viewModel::setLowPowerVisuals,
              modifier = Modifier.testTag("low_power_visuals_switch"),
            )
          }

          GlassDivider()

          // Home Screen Widget row
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Widgets,
              contentDescription = null,
              tint = palette.primaryAccent,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = strings.homeWidgetTitle,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary,
              )
              Text(
                text = strings.homeWidgetSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
            TextButton(
              onClick = {
                RemindlyWidgetUpdater.requestUpdate(context)
                val pinned = RemindlyWidgetUpdater.requestPin(context)
                scope.launch {
                  snackbarHostState.showSnackbar(
                    if (pinned) strings.widgetPinRequested else strings.widgetPinUnsupported
                  )
                }
              },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("pin_widget_button"),
            ) {
              Text(strings.pinWidgetButton, color = palette.primaryAccent)
            }
          }
        }

        // 2. NOTIFICATIONS & ALARMS
        SettingsCollapsibleSection(
          title = strings.sectionNotificationsAlarms,
          summary =
            "${IstTime(prefs.defaultHour, prefs.defaultMinute).format12Hour()} • ${
              if (prefs.defaultDeliveryChannel == DeliveryChannel.ALARM) strings.alarmLabel else strings.notifyLabel
            }",
          icon = Icons.Outlined.NotificationsActive,
          expanded = notificationsExpanded,
          onToggle = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            notificationsExpanded = !notificationsExpanded
          },
          headerTestTag = "section_notifications_alarms",
        ) {
          // Date-only default time
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { showDefaultTimePicker = true }
                .minimumInteractiveComponentSize()
                .padding(16.dp)
                .testTag("default_time_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = palette.primaryAccent,
              )
              Column {
                Text(
                  text = "Date-only time • ${IstTime(prefs.defaultHour, prefs.defaultMinute).format12Hour()}",
                  style = MaterialTheme.typography.bodyLarge.tabular(),
                  color = palette.textPrimary,
                )
                Text(
                  text = stringResource(R.string.settings_default_time),
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
            }
            Text(
              text = strings.tapToCustomize,
              style = MaterialTheme.typography.labelLarge,
              color = palette.primaryAccent,
            )
          }

          GlassDivider()

          // Default delivery channel
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "Default alert type",
              style = MaterialTheme.typography.bodyLarge,
              color = palette.textPrimary,
            )
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.14f else 0.55f))
                  .border(1.dp, palette.glassBorderBottom, RoundedCornerShape(12.dp))
                  .padding(4.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              listOf(
                Triple(DeliveryChannel.NOTIFICATION, "Notification", "default_channel_notify") to Icons.Outlined.NotificationsNone,
                Triple(DeliveryChannel.ALARM, "Ringing Alarm", "default_channel_alarm") to Icons.Outlined.Alarm,
              ).forEach { (meta, icon) ->
                val (ch, label, tag) = meta
                val selected = prefs.defaultDeliveryChannel == ch
                val segBg by
                  animateColorAsState(
                    targetValue = if (selected) palette.primaryAccent else Color.Transparent,
                    animationSpec = tween(160),
                    label = "channel_seg_bg",
                  )
                val segFg by
                  animateColorAsState(
                    targetValue = if (selected) palette.onPrimaryAccent else palette.textPrimary,
                    animationSpec = tween(160),
                    label = "channel_seg_fg",
                  )
                Row(
                  modifier =
                    Modifier.weight(1f)
                      .clip(RoundedCornerShape(10.dp))
                      .background(segBg)
                      .clickable { viewModel.setDefaultDeliveryChannel(ch) }
                      .minimumInteractiveComponentSize()
                      .padding(horizontal = 10.dp, vertical = 8.dp)
                      .testTag(tag),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                ) {
                  Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) palette.onPrimaryAccent else palette.textSecondary,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = segFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }

          GlassDivider()

          // Default checked offsets
          Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Text(
              text = "Default alerts for new reminders",
              style = MaterialTheme.typography.bodyLarge,
              color = palette.textPrimary,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
            DefaultOffsetCheckboxRow(
              label = "On the day at reminder time",
              checked = prefs.defaultIncludeAtTimeForTimed,
              onCheckedChange = viewModel::setDefaultAtTimeForTimed,
              testTag = "default_offset_at_time",
            )
            DefaultOffsetCheckboxRow(
              label = "1 day before",
              checked = prefs.defaultInclude1DayBefore,
              onCheckedChange = viewModel::setDefaultOffset1DayBefore,
              testTag = "default_offset_1d",
            )
            DefaultOffsetCheckboxRow(
              label = "4 hours before",
              checked = prefs.defaultInclude4HoursBefore,
              onCheckedChange = viewModel::setDefaultOffset4HoursBefore,
              testTag = "default_offset_4h",
            )
            DefaultOffsetCheckboxRow(
              label = "5 minutes before",
              checked = prefs.defaultInclude5MinutesBefore,
              onCheckedChange = viewModel::setDefaultOffset5MinutesBefore,
              testTag = "default_offset_5m",
            )
            DefaultOffsetCheckboxRow(
              label = "8:00 AM fallback on the day",
              checked = prefs.defaultIncludeFallback8Am,
              onCheckedChange = viewModel::setDefaultOffsetFallback8Am,
              testTag = "default_offset_fallback",
            )
          }

          GlassDivider()

          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = "Cancel remaining alerts when Done",
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary,
              )
              Text(
                text = "Stop later offsets for this occurrence once marked Done",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
            GlassSwitch(
              checked = prefs.cancelRemainingOffsetsOnDone,
              onCheckedChange = viewModel::setCancelRemainingOffsetsOnDone,
              modifier = Modifier.testTag("cancel_offsets_on_done_switch"),
            )
          }

          GlassDivider()

          // Alarm ringtone + preview
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { showSoundPicker = true }
                .minimumInteractiveComponentSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("alarm_sound_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = palette.primaryAccent,
              )
              Column {
                Text(
                  text = strings.alarmRingtoneLabel,
                  style = MaterialTheme.typography.bodyLarge,
                  color = palette.textPrimary,
                )
                Text(
                  text = "${prefs.alarmSound.label} • ${prefs.alarmSound.subtitle}",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
            }
            GlassIconButton(
              icon = Icons.Rounded.PlayArrow,
              contentDescription = "Preview alarm sound",
              size = 48.dp,
              tint = palette.primaryAccent,
              onClick = { soundPlayer.preview(prefs.alarmSound, prefs.vibrationPattern, scope) },
              modifier = Modifier.testTag("preview_sound_button"),
            )
          }

          GlassDivider()

          // Vibration pattern
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = strings.vibrationPatternLabel,
              style = MaterialTheme.typography.bodyLarge,
              color = palette.textPrimary,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              VibrationPatternOption.entries.forEach { option ->
                GlassChoiceChip(
                  label = option.label,
                  selected = prefs.vibrationPattern == option,
                  onClick = { viewModel.setVibrationPattern(option) },
                  modifier = Modifier.testTag("vibration_${option.name.lowercase()}"),
                )
              }
            }
          }

          GlassDivider()

          // Snooze duration (FlowRow prevents overflow/clipping at large fonts)
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = strings.snoozeDurationLabel,
              style = MaterialTheme.typography.bodyLarge,
              color = palette.textPrimary,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(5, 10, 15, 30).forEach { mins ->
                GlassChoiceChip(
                  label = "$mins min",
                  selected = prefs.snoozeDurationMinutes == mins,
                  onClick = { viewModel.setSnoozeDurationMinutes(mins) },
                  modifier = Modifier.testTag("snooze_${mins}m"),
                )
              }
            }
          }

          GlassDivider()

          // Bypass Do Not Disturb
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
              Text(
                text = strings.bypassDndLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary,
              )
              Text(
                text =
                  if (reliabilityStatus.dndBypassGranted)
                    "Granted by system • alarms ring during DND"
                  else "Tap switch to grant Do Not Disturb access",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
            GlassSwitch(
              checked = prefs.alarmBypassDnd,
              onCheckedChange = { checked ->
                viewModel.setAlarmBypassDnd(checked)
                if (checked && !PermissionAndOemHelper.isDndPolicyGranted(context)) {
                  PermissionAndOemHelper.openDndAccessSettings(context)
                }
              },
              modifier = Modifier.testTag("bypass_dnd_switch"),
            )
          }

          GlassDivider()

          SettingsNavigationRow(
            icon = Icons.Outlined.VerifiedUser,
            iconTint =
              if (reliabilityStatus.allReliabilityChecksPassed) palette.primaryAccent
              else palette.dangerColor,
            title = strings.reliabilityRowTitle,
            subtitle =
              if (reliabilityStatus.allReliabilityChecksPassed)
                "All reliability checks OK • View ${reliabilityStatus.manufacturerLabel} guide"
              else "Action needed for reliable alarms & battery setup",
            onClick = onOpenReliabilityCheck,
            modifier = Modifier.testTag("settings_reliability_row"),
          )
        }

        // 3. LANGUAGE & PRIVACY
        SettingsCollapsibleSection(
          title = strings.sectionLanguagePrivacy,
          summary = "${prefs.appLanguage.nativeLabel} • ${if (prefs.appLockEnabled) "PIN Locked" else "Unlocked"}",
          icon = Icons.Outlined.Shield,
          expanded = languagePrivacyExpanded,
          onToggle = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            languagePrivacyExpanded = !languagePrivacyExpanded
          },
          headerTestTag = "section_language_privacy",
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = null,
                tint = palette.primaryAccent,
              )
              Column {
                Text(
                  text = strings.languageLabel,
                  style = MaterialTheme.typography.bodyLarge,
                  color = palette.textPrimary,
                )
                Text(
                  text = strings.languageSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
            }
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.14f else 0.55f))
                  .border(1.dp, palette.glassBorderBottom, RoundedCornerShape(12.dp))
                  .padding(4.dp),
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              AppLanguage.entries.forEach { language ->
                val selected = prefs.appLanguage == language
                val segBg by
                  animateColorAsState(
                    targetValue = if (selected) palette.primaryAccent else Color.Transparent,
                    animationSpec = tween(160),
                    label = "lang_seg_bg",
                  )
                val segFg by
                  animateColorAsState(
                    targetValue = if (selected) palette.onPrimaryAccent else palette.textPrimary,
                    animationSpec = tween(160),
                    label = "lang_seg_fg",
                  )
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .clip(RoundedCornerShape(10.dp))
                      .background(segBg)
                      .clickable { viewModel.setAppLanguage(language) }
                      .minimumInteractiveComponentSize()
                      .padding(vertical = 8.dp)
                      .testTag("language_${language.tag}"),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = language.nativeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = segFg,
                  )
                }
              }
            }
          }

          GlassDivider()

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { showPinDialog = true }
                .minimumInteractiveComponentSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("settings_app_lock_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = palette.primaryAccent,
              )
              Column {
                Text(
                  text = strings.appLockLabel,
                  style = MaterialTheme.typography.bodyLarge,
                  color = palette.textPrimary,
                )
                Text(
                  text =
                    if (prefs.appLockEnabled)
                      strings.appLockEnabledSubtitle(prefs.appLockUseBiometric && biometricAvailable)
                    else strings.appLockDisabledSubtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
            }
            GlassSwitch(
              checked = prefs.appLockEnabled,
              onCheckedChange = { checked ->
                if (checked) {
                  showPinDialog = true
                } else {
                  viewModel.disableAppLock()
                }
              },
              modifier = Modifier.testTag("app_lock_switch"),
            )
          }

          AnimatedVisibility(visible = prefs.appLockEnabled) {
            Column(modifier = Modifier.fillMaxWidth()) {
              GlassDivider()
              if (biometricAvailable) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Text(
                    text = strings.useFingerprintFace,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f),
                  )
                  GlassSwitch(
                    checked = prefs.appLockUseBiometric,
                    onCheckedChange = viewModel::setAppLockUseBiometric,
                    modifier = Modifier.testTag("app_lock_biometric_switch"),
                  )
                }
                GlassDivider()
              }

              Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Text(
                  text = strings.lockTimeoutLabel,
                  style = MaterialTheme.typography.bodyLarge,
                  color = palette.textPrimary,
                )
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  listOf(
                    0 to strings.lockTimeoutImmediate,
                    60 to strings.lockTimeout1Min,
                    300 to strings.lockTimeout5Min,
                  ).forEach { (secs, label) ->
                    GlassChoiceChip(
                      label = label,
                      selected = prefs.appLockTimeoutSeconds == secs,
                      onClick = { viewModel.setAppLockTimeoutSeconds(secs) },
                      modifier = Modifier.testTag("lock_timeout_$secs"),
                    )
                  }
                }
              }
            }
          }
        }

        // 4. BACKUP & DATA
        SettingsCollapsibleSection(
          title = strings.sectionBackupData,
          summary =
            prefs.lastBackupEpochMillis?.let { ts ->
              "Last backup: ${IstDate.fromEpochMillis(ts).formatCompactWithWeekday()}"
            } ?: "$historyCount logs • $deletedCount in bin",
          icon = Icons.Outlined.FolderZip,
          expanded = backupDataExpanded,
          onToggle = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            backupDataExpanded = !backupDataExpanded
          },
          headerTestTag = "section_backup_data",
        ) {
          SettingsNavigationRow(
            icon = Icons.Outlined.ImportExport,
            iconTint = palette.primaryAccent,
            title = strings.backupRowTitle,
            subtitle =
              prefs.lastBackupEpochMillis?.let { ts ->
                "Last backup: ${IstDate.fromEpochMillis(ts).formatShort()}"
              } ?: "Save offline backups, share via apps, or restore",
            onClick = onOpenBackupShare,
            modifier = Modifier.testTag("settings_backup_row"),
          )
          GlassDivider()
          SettingsNavigationRow(
            icon = Icons.Outlined.History,
            iconTint = palette.primaryAccent,
            title = strings.historyTitle,
            subtitle =
              if (historyCount > 0) "$historyCount • ${strings.historySubtitle}"
              else strings.historySubtitle,
            onClick = onOpenHistory,
            modifier = Modifier.testTag("settings_history_row"),
          )
          GlassDivider()
          SettingsNavigationRow(
            icon = Icons.Outlined.DeleteOutline,
            iconTint = palette.primaryAccent,
            title = strings.recycleBinTitle,
            subtitle =
              if (deletedCount > 0) strings.recycleBinCountSubtitle(deletedCount)
              else strings.recycleBinEmptySubtitle,
            badgeCount = if (deletedCount > 0) deletedCount else null,
            onClick = onOpenRecycleBin,
            modifier = Modifier.testTag("settings_recycle_bin_row"),
          )
        }

        // 5. ABOUT
        SettingsCollapsibleSection(
          title = strings.sectionAbout,
          summary = "v1.0 • 100% Offline",
          icon = Icons.Outlined.Info,
          expanded = aboutExpanded,
          onToggle = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            aboutExpanded = !aboutExpanded
          },
          headerTestTag = "section_about",
        ) {
          SettingsNavigationRow(
            icon = Icons.Outlined.School,
            iconTint = palette.primaryAccent,
            title = strings.replayWalkthroughTitle,
            subtitle = "Review Remindly basics and permissions",
            onClick = onReplayOnboarding,
            modifier = Modifier.testTag("replay_walkthrough_row"),
          )
          GlassDivider()
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable {
                  hiddenTestTapCount++
                  if (hiddenTestTapCount >= 3) {
                    showHiddenTestSection = true
                  }
                }
                .minimumInteractiveComponentSize()
                .padding(16.dp)
                .testTag("offline_badge"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.Lock,
              contentDescription = null,
              tint = palette.primaryAccent,
              modifier = Modifier.size(20.dp),
            )
            Column {
              Text(
                text = stringResource(R.string.settings_offline_badge),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textPrimary,
              )
              Text(
                text =
                  if (showHiddenTestSection) "v1.0 • 1-minute test unlocked"
                  else "v1.0 • Tap 3× for 1-minute reliability test",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
              )
            }
          }

          AnimatedVisibility(visible = showHiddenTestSection) {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(palette.primaryAccent.copy(alpha = 0.09f))
                  .border(1.dp, palette.primaryAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                  .padding(14.dp)
                  .testTag("hidden_test_panel"),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "1-Minute Reliability Test",
                style = MaterialTheme.typography.titleSmall,
                color = palette.primaryAccent,
              )
              Text(
                text =
                  "Schedule a test alert 1 minute from now, then lock your screen to verify delivery.",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                GlassPillButton(
                  text = "Notify (1m)",
                  icon = Icons.Outlined.NotificationsActive,
                  isPrimary = false,
                  onClick = {
                    val fireAt = viewModel.scheduleTestInOneMinute(DeliveryChannel.NOTIFICATION)
                    val timeLabel = IstTime.fromEpochMillis(fireAt).format12Hour()
                    scope.launch {
                      snackbarHostState.showSnackbar("Test notification scheduled for $timeLabel")
                    }
                  },
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                  modifier = Modifier.weight(1f).testTag("test_notif_1m"),
                )
                GlassPillButton(
                  text = "Alarm (1m)",
                  icon = Icons.Outlined.Alarm,
                  isPrimary = false,
                  onClick = {
                    val fireAt = viewModel.scheduleTestInOneMinute(DeliveryChannel.ALARM)
                    val timeLabel = IstTime.fromEpochMillis(fireAt).format12Hour()
                    scope.launch {
                      snackbarHostState.showSnackbar("Test alarm scheduled for $timeLabel")
                    }
                  },
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                  modifier = Modifier.weight(1f).testTag("test_alarm_1m"),
                )
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(effectiveBottomPadding))
        }
      }

      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = effectiveBottomPadding),
      )
    }
  }

  if (showDefaultTimePicker) {
    IstTimePickerDialog(
      initialTime = IstTime(prefs.defaultHour, prefs.defaultMinute),
      title = "Default time",
      onTimeSelected = viewModel::setDefaultTime,
      onDismiss = { showDefaultTimePicker = false },
    )
  }

  if (showSoundPicker) {
    Dialog(
      onDismissRequest = {
        soundPlayer.stop()
        showSoundPicker = false
      },
    ) {
      GlassSurface(level = GlassLevel.DIALOG, shape = RoundedCornerShape(24.dp)) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = strings.alarmRingtoneLabel,
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
          )
          Column {
            AlarmSoundOption.entries.forEach { option ->
              val selected = prefs.alarmSound == option
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                      viewModel.setAlarmSound(option)
                      soundPlayer.preview(option, prefs.vibrationPattern, scope)
                    }
                    .minimumInteractiveComponentSize()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                RadioButton(
                  selected = selected,
                  onClick = null,
                  colors =
                    RadioButtonDefaults.colors(
                      selectedColor = palette.primaryAccent,
                      unselectedColor = palette.textSecondary,
                    ),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = option.label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.textPrimary,
                  )
                  Text(
                    text = option.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                  )
                }
              }
            }
          }
          GlassPillButton(
            text = strings.done,
            isPrimary = true,
            onClick = {
              soundPlayer.stop()
              showSoundPicker = false
            },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }

  if (showPinDialog) {
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { showPinDialog = false }) {
      GlassSurface(level = GlassLevel.DIALOG, shape = RoundedCornerShape(24.dp)) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = strings.setPinTitle,
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
          )

          GlassPinInputBox(
            label = strings.enterNewPinHint,
            value = pin1,
            onValueChange = { input ->
              if (input.length <= 4 && input.all { it.isDigit() }) {
                pin1 = input
                pinError = null
              }
            },
            modifier = Modifier.testTag("pin_setup_field_1"),
          )

          GlassPinInputBox(
            label = strings.confirmPinHint,
            value = pin2,
            onValueChange = { input ->
              if (input.length <= 4 && input.all { it.isDigit() }) {
                pin2 = input
                pinError = null
              }
            },
            modifier = Modifier.testTag("pin_setup_field_2"),
          )

          if (pinError != null) {
            Text(
              text = pinError.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = palette.dangerColor,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GlassPillButton(
              text = strings.cancel,
              isPrimary = false,
              onClick = { showPinDialog = false },
              modifier = Modifier.weight(1f),
            )
            GlassPillButton(
              text = if (prefs.appLockEnabled) strings.changePin else strings.enableAppLock,
              isPrimary = true,
              onClick = {
                when {
                  pin1.length != 4 -> pinError = strings.pinTooShortError
                  pin1 != pin2 -> pinError = strings.pinMismatchError
                  else -> {
                    viewModel.configurePinLock(
                      pin = pin1,
                      useBiometric = prefs.appLockUseBiometric && biometricAvailable,
                      timeoutSeconds = prefs.appLockTimeoutSeconds,
                    )
                    showPinDialog = false
                  }
                }
              },
              modifier = Modifier.weight(1f).testTag("pin_setup_confirm_button"),
            )
          }

          if (prefs.appLockEnabled) {
            TextButton(
              onClick = {
                viewModel.disableAppLock()
                showPinDialog = false
              },
              modifier = Modifier.align(Alignment.CenterHorizontally),
            ) {
              Text(strings.disableAppLock, color = palette.dangerColor)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SettingsCollapsibleSection(
  title: String,
  summary: String,
  icon: ImageVector,
  expanded: Boolean,
  onToggle: () -> Unit,
  headerTestTag: String,
  content: @Composable ColumnScope.() -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val chevronRotation by
    animateFloatAsState(
      targetValue = if (expanded) 180f else 0f,
      animationSpec = tween(160),
      label = "section_chevron_rot",
    )

  GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(16.dp)) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clickable(onClick = onToggle)
            .minimumInteractiveComponentSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(headerTestTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier.size(36.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(palette.primaryAccent.copy(alpha = 0.14f)),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.primaryAccent,
            modifier = Modifier.size(19.dp),
          )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
          )
          if (!expanded) {
            Text(
              text = summary,
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Icon(
          imageVector = Icons.Rounded.KeyboardArrowDown,
          contentDescription = null,
          tint = palette.textSecondary,
          modifier = Modifier.graphicsLayer { rotationZ = chevronRotation },
        )
      }

      AnimatedVisibility(
        visible = expanded,
        enter = expandVertically(tween(180)) + fadeIn(tween(150)),
        exit = shrinkVertically(tween(160)) + fadeOut(tween(130)),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          GlassDivider()
          content()
        }
      }
    }
  }
}

@Composable
private fun ThemeMiniPreviewCard(
  mode: AppThemeMode,
  selected: Boolean,
  systemDark: Boolean,
  onClick: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val previewPalette = remember(mode, systemDark) { visualPaletteFor(mode, systemDark) }

  val borderColor by
    animateColorAsState(
      targetValue = if (selected) palette.primaryAccent else palette.glassBorderBottom,
      animationSpec = tween(160),
      label = "theme_preview_border",
    )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
    modifier =
      Modifier.width(132.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .padding(4.dp)
        .testTag("theme_mode_${mode.name.lowercase()}"),
  ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(98.dp)
            .clip(RoundedCornerShape(RemindlyTokens.Radius.sm))
            .background(previewPalette.background)
            .border(
              width = if (selected) 2.dp else 1.dp,
              color = borderColor,
              shape = RoundedCornerShape(RemindlyTokens.Radius.sm),
            ),
      ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(previewPalette.orbPrimary.copy(alpha = 0.65f), Color.Transparent),
              center = Offset(size.width * 0.25f, size.height * 0.28f),
              radius = size.minDimension * 0.58f,
            ),
          center = Offset(size.width * 0.25f, size.height * 0.28f),
          radius = size.minDimension * 0.58f,
        )
        drawCircle(
          brush =
            Brush.radialGradient(
              colors = listOf(previewPalette.orbSecondary.copy(alpha = 0.55f), Color.Transparent),
              center = Offset(size.width * 0.80f, size.height * 0.72f),
              radius = size.minDimension * 0.52f,
            ),
          center = Offset(size.width * 0.80f, size.height * 0.72f),
          radius = size.minDimension * 0.52f,
        )
      }

      Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.width(42.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(previewPalette.textPrimary.copy(alpha = 0.75f)),
          )
          if (selected) {
            Box(
              modifier =
                Modifier.size(18.dp)
                  .clip(CircleShape)
                  .background(palette.accentBrush),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = palette.onAccentGradient,
                modifier = Modifier.size(11.dp),
              )
            }
          } else {
            Box(
              modifier =
                Modifier.size(14.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(previewPalette.primaryAccent),
            )
          }
        }

        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(44.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(
                previewPalette.cardGlassBase.copy(alpha = if (previewPalette.isDark) 0.20f else 0.78f)
              )
              .border(1.dp, previewPalette.glassBorderBottom, RoundedCornerShape(8.dp))
              .padding(horizontal = 8.dp, vertical = 7.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
              modifier =
                Modifier.fillMaxWidth(0.75f)
                  .height(7.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(previewPalette.textPrimary.copy(alpha = 0.85f)),
            )
            Box(
              modifier =
                Modifier.fillMaxWidth(0.45f)
                  .height(5.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(previewPalette.primaryAccent.copy(alpha = 0.85f)),
            )
          }
        }
      }
    }

    Text(
      text = mode.label,
      style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
      ),
      color = if (selected) palette.primaryAccent else palette.textPrimary,
      textAlign = TextAlign.Center,
      softWrap = true,
      maxLines = 2,
    )
  }
}

@Composable
private fun SettingsNavigationRow(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  badgeCount: Int? = null,
) {
  val palette = LocalRemindlyPalette.current
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize()
        .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = iconTint,
    )
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodyLarge,
        color = palette.textPrimary,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = palette.textSecondary,
      )
    }
    if (badgeCount != null) {
      Box(
        modifier =
          Modifier.clip(RoundedCornerShape(12.dp))
            .background(palette.primaryAccent.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp),
      ) {
        Text(
          text = badgeCount.toString(),
          style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
          color = palette.primaryAccent,
        )
      }
    }
    Icon(
      imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = palette.textSecondary,
    )
  }
}

@Composable
private fun GlassChoiceChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalRemindlyPalette.current
  val chipFill by
    animateColorAsState(
      targetValue =
        if (selected) palette.primaryAccent.copy(alpha = 0.16f)
        else palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.10f else 0.50f),
      animationSpec = tween(160),
      label = "choice_chip_fill",
    )
  val chipBorder by
    animateColorAsState(
      targetValue = if (selected) palette.primaryAccent else palette.glassBorderBottom,
      animationSpec = tween(160),
      label = "choice_chip_border",
    )
  val chipText by
    animateColorAsState(
      targetValue = if (selected) palette.primaryAccent else palette.textPrimary,
      animationSpec = tween(160),
      label = "choice_chip_text",
    )
  Box(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .background(chipFill)
        .border(1.dp, chipBorder, RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .minimumInteractiveComponentSize()
        .padding(horizontal = 13.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = chipText,
      maxLines = 1,
    )
  }
}

@Composable
private fun DefaultOffsetCheckboxRow(
  label: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  val palette = LocalRemindlyPalette.current
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable { onCheckedChange(!checked) }
        .minimumInteractiveComponentSize()
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    AnimatedCheckmark(checked = checked, size = 22.dp)
    Text(
      text = label,
      style = MaterialTheme.typography.bodyLarge,
      color = palette.textPrimary,
    )
  }
}

@Composable
private fun GlassPinInputBox(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalRemindlyPalette.current
  GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(12.dp)) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = palette.textSecondary,
      )
      BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        textStyle = MaterialTheme.typography.titleMedium.tabular().copy(color = palette.textPrimary),
        cursorBrush = SolidColor(palette.primaryAccent),
        modifier = modifier.fillMaxWidth().padding(top = 4.dp),
      )
    }
  }
}

@Composable
private fun GlassDivider() {
  val palette = LocalRemindlyPalette.current
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .padding(horizontal = 16.dp)
        .height(1.dp)
        .background(palette.glassBorderBottom)
  )
}
