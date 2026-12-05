package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.RemindlyApplication
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderCategory
import com.example.domain.time.IstDate
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.GlassChip
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.RemindlyTokens
import kotlinx.coroutines.launch

data class WishTemplatePreset(
  val id: String,
  val labelEn: String,
  val labelHi: String,
  val birthdayTemplate: String,
  val anniversaryTemplate: String,
  val genericTemplate: String,
)

object WishHelper {

  val presets: List<WishTemplatePreset> =
    listOf(
      WishTemplatePreset(
        id = "warm",
        labelEn = "Warm",
        labelHi = "दिल से",
        birthdayTemplate = "Happy {agePrefix}Birthday {name}! Wishing you joy, good health, and a wonderful year ahead!",
        anniversaryTemplate = "Happy {agePrefix}Anniversary {name}! Wishing you many more wonderful years together!",
        genericTemplate = "Wishing you the very best on {name}!",
      ),
      WishTemplatePreset(
        id = "short",
        labelEn = "Short & sweet",
        labelHi = "संक्षिप्त",
        birthdayTemplate = "Happy {agePrefix}Birthday, {name}! Hope today brings lots of smiles.",
        anniversaryTemplate = "Happy {agePrefix}Anniversary, {name}! Cheers to you both.",
        genericTemplate = "Warm wishes on {name}!",
      ),
      WishTemplatePreset(
        id = "celebration",
        labelEn = "Celebration",
        labelHi = "जश्न",
        birthdayTemplate = "Many happy returns of the day, {name}! Have an amazing {agePrefix}birthday celebration!",
        anniversaryTemplate = "Happy {agePrefix}Anniversary, {name}! Wishing you endless happiness.",
        genericTemplate = "Celebrating {name} today — wishing you happiness!",
      ),
      WishTemplatePreset(
        id = "hindi",
        labelEn = "Hindi wish",
        labelHi = "हिन्दी बधाई",
        birthdayTemplate = "{name} को जन्मदिन की हार्दिक शुभकामनाएं! आपका आने वाला साल खुशियों और सेहत से भरा हो।",
        anniversaryTemplate = "{name} को सालगिरह की ढेर सारी शुभकामनाएं!",
        genericTemplate = "{name} की हार्दिक शुभकामनाएं!",
      ),
    )

  fun applyTemplate(
    reminder: Reminder,
    templateId: String,
    customTemplate: String? = null,
  ): String {
    val cleanName = reminder.title.trim().ifBlank { "Friend" }
    val occYear = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis).year
    val years = if (reminder.yearKnown) occYear - reminder.anchorYear else 0
    val agePrefix = if (years > 0) "${ordinal(years)} " else ""

    if (templateId == "custom" && !customTemplate.isNullOrBlank()) {
      return customTemplate
        .replace("{name}", cleanName)
        .replace("{agePrefix}", agePrefix)
        .replace("  ", " ")
        .trim()
    }

    val preset = presets.firstOrNull { it.id == templateId } ?: presets.first()
    val raw =
      when (reminder.category) {
        ReminderCategory.BIRTHDAY -> preset.birthdayTemplate
        ReminderCategory.ANNIVERSARY -> preset.anniversaryTemplate
        else -> preset.genericTemplate
      }
    return raw
      .replace("{name}", cleanName)
      .replace("{agePrefix}", agePrefix)
      .replace("  ", " ")
      .trim()
  }

  fun buildDefaultWishMessage(reminder: Reminder): String =
    applyTemplate(reminder = reminder, templateId = presets.first().id)

  fun copyWishToClipboard(context: Context, message: String, confirmationText: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("Remindly Wish", message))
    Toast.makeText(context, confirmationText, Toast.LENGTH_SHORT).show()
  }

  fun launchWhatsAppWish(context: Context, message: String) {
    val packages = listOf("com.whatsapp", "com.whatsapp.w4b")
    for (pkg in packages) {
      val intent =
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_TEXT, message)
          setPackage(pkg)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      try {
        context.startActivity(intent)
        return
      } catch (_: ActivityNotFoundException) {
        // Try next WhatsApp package or fallback chooser
      }
    }
    launchShareWish(context, message)
  }

  fun launchSmsWish(context: Context, message: String) {
    val smsIntent =
      Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).apply {
        putExtra("sms_body", message)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    try {
      context.startActivity(smsIntent)
    } catch (_: ActivityNotFoundException) {
      launchShareWish(context, message)
    }
  }

  fun launchShareWish(context: Context, message: String) {
    val shareIntent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
      }
    val chooser =
      Intent.createChooser(shareIntent, "Send wish").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching { context.startActivity(chooser) }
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

@Composable
fun SendWishDialog(
  reminder: Reminder,
  onDismiss: () -> Unit,
  onWishedConfirmed: ((Reminder) -> Unit)? = null,
) {
  SendWishBottomSheet(
    reminder = reminder,
    onDismiss = onDismiss,
    onWishedConfirmed = onWishedConfirmed,
  )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SendWishBottomSheet(
  reminder: Reminder,
  onDismiss: () -> Unit,
  onWishedConfirmed: ((Reminder) -> Unit)? = null,
) {
  val context = LocalContext.current
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val scope = rememberCoroutineScope()
  val app = remember(context) { context.applicationContext as? RemindlyApplication }
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var selectedTemplateId by remember(reminder.id) { mutableStateOf("warm") }
  var message by remember(reminder.id, reminder.title) {
    mutableStateOf(WishHelper.buildDefaultWishMessage(reminder))
  }
  var initializedFromPrefs by remember(reminder.id) { mutableStateOf(false) }

  LaunchedEffect(reminder.id) {
    val prefs = app?.container?.preferencesRepository?.currentPreferences()
    if (prefs != null && !initializedFromPrefs) {
      selectedTemplateId = prefs.wishTemplateId
      val resolved =
        if (prefs.wishTemplateId == "custom" && !prefs.customWishMessage.isNullOrBlank()) {
          WishHelper.applyTemplate(reminder, "custom", prefs.customWishMessage)
        } else {
          WishHelper.applyTemplate(reminder, prefs.wishTemplateId)
        }
      message = resolved
      initializedFromPrefs = true
    }
  }

  fun persistSelection(templateId: String, currentText: String) {
    val name = reminder.title.trim()
    val tokenized =
      if (name.isNotBlank()) currentText.replace(name, "{name}") else currentText
    scope.launch {
      app?.container?.preferencesRepository?.setWishSelection(
        templateId = templateId,
        customMessage = if (templateId == "custom") tokenized else "",
      )
    }
  }

  val chipRowState = rememberLazyListState()
  val isHindi = strings.wishTemplateLabel == "संदेश शैली"
  LaunchedEffect(selectedTemplateId) {
    val idx = WishHelper.presets.indexOfFirst { it.id == selectedTemplateId }
    if (idx >= 0) {
      chipRowState.animateScrollToItem(idx)
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    shape = RoundedCornerShape(
      topStart = RemindlyTokens.Radius.sheetTop,
      topEnd = RemindlyTokens.Radius.sheetTop,
    ),
    containerColor = palette.sheetFill,
    contentColor = palette.textPrimary,
    modifier = Modifier.testTag("send_wish_dialog"),
  ) {
    Column(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(horizontal = RemindlyTokens.Spacing.xl)
          .padding(bottom = RemindlyTokens.Spacing.xxl),
      verticalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.md),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${strings.sendWishDialogTitle} • ${reminder.title}",
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
          modifier = Modifier.weight(1f),
        )
        TextButton(
          onClick = onDismiss,
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Text(strings.cancel, color = palette.textSecondary)
        }
      }

      LazyRow(
        state = chipRowState,
        horizontalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
        contentPadding = PaddingValues(end = RemindlyTokens.Spacing.xl),
      ) {
        itemsIndexed(WishHelper.presets, key = { _, item -> item.id }) { _, preset ->
          GlassChip(
            selected = selectedTemplateId == preset.id,
            onClick = {
              selectedTemplateId = preset.id
              val updated = WishHelper.applyTemplate(reminder, preset.id)
              message = updated
              persistSelection(preset.id, updated)
            },
            modifier = Modifier.testTag("wish_template_${preset.id}"),
          ) {
            Text(
              text = if (isHindi) preset.labelHi else preset.labelEn,
              style = MaterialTheme.typography.labelLarge,
              color = palette.textPrimary,
              maxLines = 1,
            )
          }
        }
      }

      GlassSurface(
        level = GlassLevel.CARD,
        shape = RoundedCornerShape(RemindlyTokens.Radius.card),
      ) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(RemindlyTokens.Spacing.lg),
        ) {
          BasicTextField(
            value = message,
            onValueChange = {
              message = it
              selectedTemplateId = "custom"
              persistSelection("custom", it)
            },
            minLines = 3,
            maxLines = 6,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.textPrimary),
            cursorBrush = SolidColor(palette.primaryAccent),
            modifier = Modifier.fillMaxWidth().testTag("send_wish_message_input"),
          )
        }
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
        verticalArrangement = Arrangement.spacedBy(RemindlyTokens.Spacing.sm),
      ) {
        GlassPillButton(
          text = strings.sendWishViaWhatsApp,
          icon = Icons.Outlined.ChatBubbleOutline,
          isPrimary = true,
          onClick = {
            val trimmed = message.trim()
            persistSelection(selectedTemplateId, trimmed)
            WishHelper.launchWhatsAppWish(context, trimmed)
            onWishedConfirmed?.invoke(reminder)
            onDismiss()
          },
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          modifier = Modifier.testTag("send_wish_whatsapp"),
        )
        GlassPillButton(
          text = strings.sendWishViaSms,
          icon = Icons.Outlined.Sms,
          isPrimary = false,
          onClick = {
            val trimmed = message.trim()
            persistSelection(selectedTemplateId, trimmed)
            WishHelper.launchSmsWish(context, trimmed)
            onWishedConfirmed?.invoke(reminder)
            onDismiss()
          },
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          modifier = Modifier.testTag("send_wish_sms"),
        )
        GlassPillButton(
          text = strings.copyMessage,
          icon = Icons.Outlined.ContentCopy,
          isPrimary = false,
          onClick = {
            val trimmed = message.trim()
            persistSelection(selectedTemplateId, trimmed)
            WishHelper.copyWishToClipboard(context, trimmed, strings.copiedToClipboard)
          },
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          modifier = Modifier.testTag("send_wish_copy"),
        )
        GlassPillButton(
          text = strings.sendWishOtherApps,
          icon = Icons.Outlined.Share,
          isPrimary = false,
          onClick = {
            val trimmed = message.trim()
            persistSelection(selectedTemplateId, trimmed)
            WishHelper.launchShareWish(context, trimmed)
            onWishedConfirmed?.invoke(reminder)
            onDismiss()
          },
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          modifier = Modifier.testTag("send_wish_other"),
        )
      }
    }
  }
}
