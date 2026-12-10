package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderGroup
import com.example.domain.model.ReminderOffset
import com.example.domain.model.UserPreferences
import com.example.domain.time.IstDate
import com.example.domain.time.IstTime
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.AnimatedCheckmark
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.RemindlyTokens
import com.example.ui.theme.tabular

enum class GroupColorPreset(val key: String, val color: Color) {
  VIOLET("violet", Color(0xFF8B7CFF)),
  PINK("pink", Color(0xFFFF7AB6)),
  BLUE("blue", Color(0xFF38BDF8)),
  EMERALD("emerald", Color(0xFF34D399)),
  AMBER("amber", Color(0xFFFBBF24));

  companion object {
    fun colorForKey(key: String?): Color =
      entries.firstOrNull { it.key == key }?.color ?: VIOLET.color
  }
}

private val QUICK_GROUP_PRESETS = listOf("Office", "College", "School", "Family", "Friends")

/**
 * Dialog for editing ONLY the "When to remind you" offsets of [selectedReminders].
 * Strictly preserves each reminder's name, DOB/anchor date, repeat rule, time, and notes.
 */
@Composable
fun BulkEditOffsetsDialog(
  selectedReminders: List<Reminder>,
  preferences: UserPreferences,
  onApply: (List<ReminderOffset>) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current

  val initialOffsets =
    remember(selectedReminders, preferences) {
      val seed = selectedReminders.firstOrNull()?.offsets.orEmpty()
      if (seed.isNotEmpty()) {
        ensureStandardChecklistPresent(seed, preferences.defaultDeliveryChannel)
      } else {
        buildChecklistFromPreferences(preferences, includeAtTime = true)
      }
    }
  var offsets by remember { mutableStateOf(initialOffsets) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    GlassSurface(
      level = GlassLevel.DIALOG,
      shape = RoundedCornerShape(RemindlyTokens.Radius.lg),
      tintOverlay = palette.primaryAccent,
      accentBorder = palette.primaryAccent.copy(alpha = 0.28f),
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 24.dp)
          .widthIn(max = 560.dp)
          .testTag("bulk_edit_offsets_dialog"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
          ) {
            Box(
              modifier =
                Modifier.size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(palette.primaryAccent.copy(alpha = 0.16f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Outlined.NotificationsActive,
                contentDescription = null,
                tint = palette.primaryAccent,
                modifier = Modifier.size(20.dp),
              )
            }
            Column {
              Text(
                text = strings.bulkEditAlertsTitle,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
              )
              Text(
                text = strings.bulkEditAlertsSubtitle(selectedReminders.size),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
              )
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.cancel,
              tint = palette.textSecondary,
            )
          }
        }

        // Compact preview of selected people so the user knows who gets updated
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          selectedReminders.take(8).forEach { rem ->
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(10.dp))
                  .background(palette.cardSolidFallback)
                  .border(1.dp, palette.glassBorderBottom, RoundedCornerShape(10.dp))
                  .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
              Text(
                text = rem.title,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textPrimary,
                maxLines = 1,
              )
            }
          }
          if (selectedReminders.size > 8) {
            Box(
              modifier =
                Modifier.clip(RoundedCornerShape(10.dp))
                  .background(palette.primarySoft)
                  .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
              Text(
                text = "+${selectedReminders.size - 8}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.primaryAccent,
              )
            }
          }
        }

        WhenToRemindYouEditor(
          offsets = offsets,
          effectiveTime = IstTime(preferences.defaultHour, preferences.defaultMinute),
          defaultDate = IstDate.today(),
          defaultChannel = preferences.defaultDeliveryChannel,
          onOffsetsChanged = { offsets = it },
          testTagPrefix = "bulk_offset",
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GlassPillButton(
            text = strings.cancel,
            isPrimary = false,
            onClick = onDismiss,
            modifier = Modifier.weight(0.85f).testTag("bulk_offsets_cancel_button"),
          )
          GlassPillButton(
            text = strings.bulkAlertsApplyButton(selectedReminders.size),
            icon = Icons.Rounded.Check,
            isPrimary = true,
            onClick = { onApply(offsets) },
            modifier = Modifier.weight(1.35f).testTag("bulk_offsets_apply_button"),
          )
        }
      }
    }
  }
}

/**
 * Create / Edit Group dialog:
 * - Name + quick presets (Office, College, School, Family, Friends)
 * - Tag color dot picker
 * - Full "When to remind you" configuration applied to the group
 * - Multi-select checklist of existing reminders/contacts to include in the group
 */
@Composable
fun CreateEditGroupDialog(
  initialGroup: ReminderGroup?,
  allReminders: List<Reminder>,
  groups: List<ReminderGroup>,
  preferences: UserPreferences,
  preselectedMemberIds: Set<Long>? = null,
  onSave: (
    group: ReminderGroup,
    selectedMemberIds: Set<Long>,
    applyOffsetsToMembers: Boolean,
  ) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current

  var name by remember(initialGroup?.id) { mutableStateOf(initialGroup?.name.orEmpty()) }
  var colorKey by remember(initialGroup?.id) { mutableStateOf(initialGroup?.colorKey ?: "violet") }
  var offsets by remember(initialGroup?.id) {
    mutableStateOf(
      if (initialGroup != null && initialGroup.offsets.isNotEmpty()) {
        ensureStandardChecklistPresent(initialGroup.offsets, preferences.defaultDeliveryChannel)
      } else {
        buildChecklistFromPreferences(preferences, includeAtTime = true)
      }
    )
  }
  var applyOffsetsToMembers by remember { mutableStateOf(true) }
  var memberSearchQuery by remember { mutableStateOf("") }

  val initialMembers =
    remember(initialGroup?.id, preselectedMemberIds, allReminders) {
      when {
        preselectedMemberIds != null -> preselectedMemberIds
        initialGroup != null ->
          allReminders.filter { it.groupId == initialGroup.id }.map { it.id }.toSet()
        else -> emptySet()
      }
    }
  var selectedMemberIds by remember(initialGroup?.id) { mutableStateOf(initialMembers) }

  val groupNameById = remember(groups) { groups.associate { it.id to it.name } }
  val filteredContacts =
    remember(allReminders, memberSearchQuery) {
      val q = memberSearchQuery.trim()
      if (q.isEmpty()) allReminders
      else allReminders.filter { it.title.contains(q, ignoreCase = true) || it.note.contains(q, ignoreCase = true) }
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    GlassSurface(
      level = GlassLevel.DIALOG,
      shape = RoundedCornerShape(RemindlyTokens.Radius.lg),
      tintOverlay = GroupColorPreset.colorForKey(colorKey),
      accentBorder = GroupColorPreset.colorForKey(colorKey).copy(alpha = 0.38f),
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 20.dp)
          .widthIn(max = 580.dp)
          .testTag("create_edit_group_dialog"),
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = if (initialGroup == null) strings.newGroupLabel else strings.editGroupLabel,
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
          )
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = strings.cancel,
              tint = palette.textSecondary,
            )
          }
        }

        // Group name input
        GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(14.dp)) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = strings.groupNameLabel.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              color = palette.textSecondary,
            )
            Box(modifier = Modifier.fillMaxWidth()) {
              if (name.isEmpty()) {
                Text(
                  text = strings.groupNamePlaceholder,
                  style = MaterialTheme.typography.titleMedium,
                  color = palette.textSecondary.copy(alpha = 0.65f),
                )
              }
              BasicTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(color = palette.textPrimary),
                cursorBrush = SolidColor(palette.primaryAccent),
                modifier = Modifier.fillMaxWidth().testTag("group_name_input"),
              )
            }
          }
        }

        // Quick preset chips: Office, College, School, Family, Friends
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = strings.groupQuickPicksLabel.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            QUICK_GROUP_PRESETS.forEach { preset ->
              val isMatch = name.trim().equals(preset, ignoreCase = true)
              Box(
                modifier =
                  Modifier.clip(RoundedCornerShape(12.dp))
                    .background(
                      if (isMatch) palette.primaryAccent.copy(alpha = 0.18f)
                      else palette.cardSolidFallback
                    )
                    .border(
                      1.dp,
                      if (isMatch) palette.primaryAccent else palette.glassBorderBottom,
                      RoundedCornerShape(12.dp),
                    )
                    .clickable { name = preset }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("group_preset_${preset.lowercase()}"),
              ) {
                Text(
                  text = preset,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                  color = if (isMatch) palette.primaryAccent else palette.textPrimary,
                )
              }
            }
          }
        }

        // Color picker row
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = strings.groupColorLabel,
            style = MaterialTheme.typography.labelLarge,
            color = palette.textSecondary,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GroupColorPreset.entries.forEach { preset ->
              val selected = colorKey == preset.key
              Box(
                modifier =
                  Modifier.size(30.dp)
                    .clip(CircleShape)
                    .background(preset.color)
                    .border(
                      width = if (selected) 2.5.dp else 1.dp,
                      color = if (selected) palette.textPrimary else Color.Transparent,
                      shape = CircleShape,
                    )
                    .clickable { colorKey = preset.key }
                    .testTag("group_color_${preset.key}"),
                contentAlignment = Alignment.Center,
              ) {
                if (selected) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = preset.key,
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }

        // Group "When to remind you" configuration
        WhenToRemindYouEditor(
          offsets = offsets,
          effectiveTime = IstTime(preferences.defaultHour, preferences.defaultMinute),
          defaultDate = IstDate.today(),
          defaultChannel = preferences.defaultDeliveryChannel,
          onOffsetsChanged = { offsets = it },
          sectionTitle = strings.groupAlertsTitle.uppercase(),
          testTagPrefix = "group_offset",
        )

        // Toggle: Apply alerts to members
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .clickable { applyOffsetsToMembers = !applyOffsetsToMembers }
              .padding(horizontal = 4.dp, vertical = 4.dp)
              .testTag("group_apply_alerts_toggle"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          AnimatedCheckmark(checked = applyOffsetsToMembers, size = 20.dp)
          Text(
            text = strings.groupApplyAlertsToMembers,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
          )
        }

        // Multi-select existing reminders/contacts to add to this group
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = strings.groupMembersTitle(selectedMemberIds.size).uppercase(),
              style = MaterialTheme.typography.titleSmall,
              color = palette.textSecondary,
            )
            if (allReminders.isNotEmpty()) {
              val allSelected = allReminders.all { it.id in selectedMemberIds }
              TextButton(
                onClick = {
                  selectedMemberIds =
                    if (allSelected) emptySet() else allReminders.map { it.id }.toSet()
                },
                modifier = Modifier.minimumInteractiveComponentSize(),
              ) {
                Text(
                  text = if (allSelected) strings.clearFilters else strings.filterAll,
                  color = palette.primaryAccent,
                )
              }
            }
          }

          if (allReminders.isEmpty()) {
            Text(
              text = strings.groupNoContactsYet,
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
            )
          } else {
            GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(12.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Search,
                  contentDescription = null,
                  tint = palette.textSecondary,
                  modifier = Modifier.size(16.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                  if (memberSearchQuery.isEmpty()) {
                    Text(
                      text = strings.groupSearchContactsPlaceholder,
                      style = MaterialTheme.typography.bodySmall,
                      color = palette.textSecondary,
                    )
                  }
                  BasicTextField(
                    value = memberSearchQuery,
                    onValueChange = { memberSearchQuery = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = palette.textPrimary),
                    cursorBrush = SolidColor(palette.primaryAccent),
                    modifier = Modifier.fillMaxWidth().testTag("group_member_search"),
                  )
                }
              }
            }

            LazyColumn(
              modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(filteredContacts, key = { it.id }) { rem ->
                val isChecked = rem.id in selectedMemberIds
                val otherGroupName =
                  rem.groupId?.takeIf { it != initialGroup?.id }?.let { groupNameById[it] }
                val dateStr = IstDate(rem.anchorYear, rem.anchorMonth, rem.anchorDay).formatDayMonth()
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(12.dp))
                      .background(
                        if (isChecked) palette.primaryAccent.copy(alpha = 0.12f)
                        else palette.cardSolidFallback
                      )
                      .border(
                        1.dp,
                        if (isChecked) palette.primaryAccent.copy(alpha = 0.45f)
                        else palette.glassBorderBottom,
                        RoundedCornerShape(12.dp),
                      )
                      .clickable {
                        selectedMemberIds =
                          if (isChecked) selectedMemberIds - rem.id
                          else selectedMemberIds + rem.id
                      }
                      .minimumInteractiveComponentSize()
                      .padding(horizontal = 12.dp, vertical = 8.dp)
                      .testTag("group_member_row_${rem.id}"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  AnimatedCheckmark(checked = isChecked, size = 20.dp)
                  ReminderAvatar(
                    title = rem.title,
                    category = rem.category,
                    isWished = false,
                    size = 32.dp,
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = rem.title,
                      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                      color = palette.textPrimary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = if (otherGroupName != null) "$dateStr • $otherGroupName" else dateStr,
                      style = MaterialTheme.typography.labelSmall.tabular(),
                      color = palette.textSecondary,
                      maxLines = 1,
                    )
                  }
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          GlassPillButton(
            text = strings.cancel,
            isPrimary = false,
            onClick = onDismiss,
            modifier = Modifier.weight(0.85f),
          )
          GlassPillButton(
            text = strings.groupSaveButton,
            icon = Icons.Rounded.Check,
            isPrimary = true,
            enabled = name.trim().isNotEmpty(),
            onClick = {
              val targetGroup =
                (initialGroup ?: ReminderGroup(name = name.trim())).copy(
                  name = name.trim(),
                  colorKey = colorKey,
                  offsets = offsets,
                )
              onSave(targetGroup, selectedMemberIds, applyOffsetsToMembers)
            },
            modifier = Modifier.weight(1.25f).testTag("group_save_button"),
          )
        }
      }
    }
  }
}

/**
 * Dialog triggered from Home multi-select bar ("Group") to assign selected contacts/reminders
 * to an existing group (or create a new group right away), optionally applying that group's
 * "When to remind you" alerts.
 */
@Composable
fun AssignToGroupDialog(
  selectedReminders: List<Reminder>,
  groups: List<ReminderGroup>,
  memberCountByGroupId: Map<Long, Int>,
  onAssignToGroup: (group: ReminderGroup, applyGroupOffsets: Boolean) -> Unit,
  onRemoveFromGroup: () -> Unit,
  onCreateNewGroupForSelected: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  var applyGroupOffsets by remember { mutableStateOf(true) }
  val anyHasGroup = selectedReminders.any { it.groupId != null }

  Dialog(onDismissRequest = onDismiss) {
    GlassSurface(
      level = GlassLevel.DIALOG,
      shape = RoundedCornerShape(RemindlyTokens.Radius.lg),
      tintOverlay = palette.primaryAccent,
      accentBorder = palette.primaryAccent.copy(alpha = 0.25f),
      modifier = Modifier.fillMaxWidth().testTag("assign_to_group_dialog"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.addToGroupLabel,
              style = MaterialTheme.typography.titleLarge,
              color = palette.textPrimary,
            )
            Text(
              text = strings.selectedCountLabel(selectedReminders.size),
              style = MaterialTheme.typography.bodySmall,
              color = palette.primaryAccent,
            )
          }
          GlassPillButton(
            text = strings.newGroupLabel,
            icon = Icons.Rounded.Add,
            isPrimary = false,
            onClick = onCreateNewGroupForSelected,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.testTag("assign_dialog_new_group_button"),
          )
        }

        if (groups.isEmpty()) {
          Text(
            text = strings.groupNoGroupsYet,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
          )
        } else {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { applyGroupOffsets = !applyGroupOffsets }
                .padding(vertical = 4.dp)
                .testTag("assign_apply_group_offsets_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            AnimatedCheckmark(checked = applyGroupOffsets, size = 20.dp)
            Text(
              text = strings.groupApplyAlertsToMembers,
              style = MaterialTheme.typography.bodySmall,
              color = palette.textPrimary,
            )
          }

          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(groups, key = { it.id }) { group ->
              val groupColor = GroupColorPreset.colorForKey(group.colorKey)
              val memberCount = memberCountByGroupId[group.id] ?: 0
              GlassSurface(
                level = GlassLevel.CARD,
                shape = RoundedCornerShape(14.dp),
                accentBorder = groupColor.copy(alpha = 0.45f),
                onClick = { onAssignToGroup(group, applyGroupOffsets) },
                modifier = Modifier.fillMaxWidth().testTag("assign_group_option_${group.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(12.dp)
                        .clip(CircleShape)
                        .background(groupColor),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "${group.name} · $memberCount",
                      style = MaterialTheme.typography.titleMedium,
                      color = palette.textPrimary,
                    )
                    Text(
                      text = summarizeOffsets(group.offsets),
                      style = MaterialTheme.typography.bodySmall,
                      color = palette.textSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = group.name,
                    tint = palette.primaryAccent,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }

        if (anyHasGroup) {
          TextButton(
            onClick = onRemoveFromGroup,
            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize(),
          ) {
            Text(strings.groupRemoveFromGroup, color = palette.dangerColor)
          }
        }

        GlassPillButton(
          text = strings.cancel,
          isPrimary = false,
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}

/**
 * Dialog to browse, edit, create, or delete groups.
 */
@Composable
fun ManageGroupsDialog(
  groups: List<ReminderGroup>,
  memberCountByGroupId: Map<Long, Int>,
  onCreateGroup: () -> Unit,
  onEditGroup: (ReminderGroup) -> Unit,
  onDeleteGroup: (ReminderGroup) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  var deleteTarget by remember { mutableStateOf<ReminderGroup?>(null) }

  Dialog(onDismissRequest = onDismiss) {
    GlassSurface(
      level = GlassLevel.DIALOG,
      shape = RoundedCornerShape(RemindlyTokens.Radius.lg),
      modifier = Modifier.fillMaxWidth().testTag("manage_groups_dialog"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.FolderOpen,
              contentDescription = null,
              tint = palette.primaryAccent,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = strings.manageGroupsLabel,
              style = MaterialTheme.typography.titleLarge,
              color = palette.textPrimary,
            )
          }
          GlassPillButton(
            text = strings.newGroupLabel,
            icon = Icons.Rounded.Add,
            isPrimary = true,
            onClick = onCreateGroup,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            modifier = Modifier.testTag("manage_groups_new_button"),
          )
        }

        if (groups.isEmpty()) {
          Text(
            text = strings.groupNoGroupsYet,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
            modifier = Modifier.padding(vertical = 8.dp),
          )
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            items(groups, key = { it.id }) { group ->
              val color = GroupColorPreset.colorForKey(group.colorKey)
              val memberCount = memberCountByGroupId[group.id] ?: 0
              GlassSurface(
                level = GlassLevel.CARD,
                shape = RoundedCornerShape(14.dp),
                accentBorder = color.copy(alpha = 0.4f),
                onClick = { onEditGroup(group) },
                modifier = Modifier.fillMaxWidth().testTag("manage_group_row_${group.id}"),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier = Modifier.size(12.dp).clip(CircleShape).background(color),
                  )
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = "${group.name} · $memberCount",
                      style = MaterialTheme.typography.titleMedium,
                      color = palette.textPrimary,
                    )
                    Text(
                      text = summarizeOffsets(group.offsets),
                      style = MaterialTheme.typography.bodySmall,
                      color = palette.textSecondary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  IconButton(
                    onClick = { onEditGroup(group) },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.Edit,
                      contentDescription = strings.editGroupLabel,
                      tint = palette.textSecondary,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                  IconButton(
                    onClick = { deleteTarget = group },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                  ) {
                    Icon(
                      imageVector = Icons.Outlined.DeleteOutline,
                      contentDescription = strings.delete,
                      tint = palette.dangerColor,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }
        }

        GlassPillButton(
          text = strings.done,
          isPrimary = false,
          onClick = onDismiss,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }

  val pendingDelete = deleteTarget
  if (pendingDelete != null) {
    Dialog(onDismissRequest = { deleteTarget = null }) {
      GlassSurface(
        level = GlassLevel.DIALOG,
        shape = RoundedCornerShape(RemindlyTokens.Radius.sheetTop),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(22.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Text(
            text = strings.groupDeleteConfirmTitle,
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
          )
          Text(
            text = strings.groupDeleteConfirmBody(pendingDelete.name),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            GlassPillButton(
              text = strings.cancel,
              isPrimary = false,
              onClick = { deleteTarget = null },
              modifier = Modifier.weight(1f),
            )
            GlassPillButton(
              text = strings.delete,
              isPrimary = true,
              onClick = {
                deleteTarget = null
                onDeleteGroup(pendingDelete)
              },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}
