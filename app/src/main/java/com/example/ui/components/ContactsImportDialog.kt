package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.contacts.ContactBirthdayCandidate
import com.example.domain.contacts.ContactsImportLoadResult
import com.example.domain.model.ReminderCategory
import com.example.domain.usecase.ImportContactsBirthdaysUseCase
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.AnimatedCheckmark
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.RemindlyTokens
import kotlinx.coroutines.launch

private enum class ContactsImportStep {
  EXPLAIN,
  LOADING,
  EMPTY,
  CHECKLIST,
}

@Composable
fun ContactsBirthdayImportFlow(
  importUseCase: ImportContactsBirthdaysUseCase,
  onDismiss: () -> Unit,
  onImported: (Int) -> Unit,
  onMessage: (String) -> Unit,
) {
  val strings = LocalStrings.current
  val palette = LocalRemindlyPalette.current
  val scope = rememberCoroutineScope()

  var step by remember { mutableStateOf(ContactsImportStep.EXPLAIN) }
  var candidates by remember { mutableStateOf<List<ContactBirthdayCandidate>>(emptyList()) }
  var checkedKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
  var isSaving by remember { mutableStateOf(false) }

  val permissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
      if (granted) {
        step = ContactsImportStep.LOADING
      } else {
        onMessage(strings.contactsPermissionDenied)
        onDismiss()
      }
    }

  LaunchedEffect(step) {
    if (step == ContactsImportStep.LOADING) {
      when (val result = importUseCase.loadCandidates()) {
        is ContactsImportLoadResult.PermissionMissing -> {
          step = ContactsImportStep.EXPLAIN
        }
        is ContactsImportLoadResult.Loaded -> {
          candidates = result.candidates
          checkedKeys =
            result.candidates
              .filter { !it.isAlreadySaved }
              .mapTo(mutableSetOf()) { it.contactKey }
          step =
            if (result.candidates.isEmpty()) ContactsImportStep.EMPTY
            else ContactsImportStep.CHECKLIST
        }
      }
    }
  }

  Dialog(
    onDismissRequest = { if (!isSaving) onDismiss() },
  ) {
    GlassSurface(
      level = GlassLevel.DIALOG,
      shape = RoundedCornerShape(RemindlyTokens.Radius.lg),
      tintOverlay = palette.primaryAccent,
      accentBorder = palette.primaryAccent.copy(alpha = 0.25f),
      modifier = Modifier.fillMaxWidth(),
    ) {
      when (step) {
        ContactsImportStep.EXPLAIN -> {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .padding(20.dp)
                .testTag("contacts_explain_dialog"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Box(
                modifier =
                  Modifier.size(44.dp)
                    .clip(RoundedCornerShape(RemindlyTokens.Radius.sm))
                    .background(palette.primaryAccent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Outlined.Contacts,
                  contentDescription = null,
                  tint = palette.primaryAccent,
                  modifier = Modifier.size(22.dp),
                )
              }
              Text(
                text = strings.contactsExplainTitle,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f),
              )
            }

            Text(
              text = strings.contactsExplainBody,
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textSecondary,
            )

            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(RemindlyTokens.Radius.sm))
                  .background(palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.12f else 0.50f))
                  .border(1.dp, palette.glassBorderBottom, RoundedCornerShape(RemindlyTokens.Radius.sm))
                  .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = palette.primaryAccent,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = strings.offlineBadgeText,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              GlassPillButton(
                text = strings.cancel,
                isPrimary = false,
                onClick = onDismiss,
                modifier = Modifier.weight(1f).testTag("contacts_explain_cancel"),
              )
              GlassPillButton(
                text = strings.contactsExplainAllow,
                isPrimary = true,
                onClick = {
                  if (importUseCase.hasPermission()) {
                    step = ContactsImportStep.LOADING
                  } else {
                    permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                  }
                },
                modifier = Modifier.weight(1f).testTag("contacts_explain_continue"),
              )
            }
          }
        }

        ContactsImportStep.LOADING -> {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .padding(28.dp)
                .testTag("contacts_loading_dialog"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            CircularProgressIndicator(color = palette.primaryAccent)
            Text(
              text = strings.contactsChecklistLoading,
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textSecondary,
            )
          }
        }

        ContactsImportStep.EMPTY -> {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .padding(20.dp)
                .testTag("contacts_empty_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = strings.contactsChecklistEmptyTitle,
              style = MaterialTheme.typography.titleLarge,
              color = palette.textPrimary,
            )
            Text(
              text = strings.contactsChecklistEmptyBody,
              style = MaterialTheme.typography.bodyMedium,
              color = palette.textSecondary,
            )
            GlassPillButton(
              text = strings.done,
              isPrimary = true,
              onClick = onDismiss,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        }

        ContactsImportStep.CHECKLIST -> {
          val selectedCount = checkedKeys.size
          val nonDuplicates = candidates.filter { !it.isAlreadySaved }
          val allNonDupsChecked =
            nonDuplicates.isNotEmpty() && nonDuplicates.all { it.contactKey in checkedKeys }

          Column(
            modifier =
              Modifier.fillMaxWidth()
                .padding(20.dp)
                .testTag("contacts_checklist_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = strings.contactsChecklistTitle,
                  style = MaterialTheme.typography.titleLarge,
                  color = palette.textPrimary,
                )
                Text(
                  text = strings.contactsChecklistSubtitle(selectedCount),
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.primaryAccent,
                )
              }

              if (candidates.isNotEmpty()) {
                TextButton(
                  onClick = {
                    checkedKeys =
                      if (allNonDupsChecked) emptySet()
                      else nonDuplicates.mapTo(mutableSetOf()) { it.contactKey }
                  },
                  modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                  Text(
                    text = if (allNonDupsChecked) strings.skippedLabel else strings.filterAll,
                    color = palette.primaryAccent,
                  )
                }
              }
            }

            LazyColumn(
              modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(candidates, key = { it.contactKey }) { candidate ->
                val isChecked = candidate.contactKey in checkedKeys
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .clip(RoundedCornerShape(RemindlyTokens.Radius.sm))
                      .background(
                        if (isChecked) {
                          palette.primaryAccent.copy(alpha = 0.08f)
                        } else {
                          palette.cardGlassBase.copy(alpha = if (palette.isDark) 0.10f else 0.45f)
                        }
                      )
                      .border(
                        1.dp,
                        if (isChecked) palette.primaryAccent.copy(alpha = 0.35f)
                        else palette.glassBorderBottom,
                        RoundedCornerShape(RemindlyTokens.Radius.sm),
                      )
                      .clickable {
                        checkedKeys =
                          if (isChecked) checkedKeys - candidate.contactKey
                          else checkedKeys + candidate.contactKey
                      }
                      .minimumInteractiveComponentSize()
                      .padding(horizontal = 12.dp, vertical = 10.dp)
                      .testTag("contact_candidate_${candidate.contactKey}"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  AnimatedCheckmark(checked = isChecked, size = 20.dp)

                  ReminderAvatar(
                    title = candidate.name,
                    category = ReminderCategory.BIRTHDAY,
                    isWished = false,
                    size = 34.dp,
                  )

                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = candidate.name,
                      style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                      color = palette.textPrimary,
                      maxLines = 2,
                    )
                    Text(
                      text = candidate.formattedDate(),
                      style = MaterialTheme.typography.bodySmall,
                      color = palette.textSecondary,
                    )
                  }

                  if (candidate.isAlreadySaved) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                      modifier =
                        Modifier.clip(RoundedCornerShape(6.dp))
                          .background(palette.textSecondary.copy(alpha = 0.14f))
                          .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                      Text(
                        text = strings.alreadyExists,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                      )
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
                enabled = !isSaving,
                onClick = onDismiss,
                modifier = Modifier.weight(0.9f),
              )
              GlassPillButton(
                text = strings.contactsImportButton(selectedCount),
                isPrimary = true,
                enabled = selectedCount > 0 && !isSaving,
                onClick = {
                  val selectedList = candidates.filter { it.contactKey in checkedKeys }
                  if (selectedList.isNotEmpty()) {
                    isSaving = true
                    scope.launch {
                      val savedCount = importUseCase.importSelected(selectedList)
                      isSaving = false
                      onImported(savedCount)
                      onDismiss()
                    }
                  }
                },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                modifier = Modifier.weight(1.3f).testTag("contacts_confirm_import_button"),
              )
            }
          }
        }
      }
    }
  }
}
