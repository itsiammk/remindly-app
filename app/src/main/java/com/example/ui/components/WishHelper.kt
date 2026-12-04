package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Sms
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.model.Reminder
import com.example.domain.model.ReminderCategory
import com.example.domain.time.IstDate
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette

object WishHelper {

  fun buildDefaultWishMessage(reminder: Reminder): String {
    val cleanName = reminder.title.trim()
    val occYear = IstDate.fromEpochMillis(reminder.nextOccurrenceEpochMillis).year
    val years = if (reminder.yearKnown) occYear - reminder.anchorYear else 0
    return when (reminder.category) {
      ReminderCategory.BIRTHDAY ->
        if (years > 0) {
          "Happy ${ordinal(years)} Birthday $cleanName! Wishing you joy, good health, and a wonderful year ahead!"
        } else {
          "Happy Birthday $cleanName! Wishing you joy, good health, and a wonderful year ahead!"
        }
      ReminderCategory.ANNIVERSARY ->
        if (years > 0) {
          "Happy ${ordinal(years)} Anniversary $cleanName! Wishing you many more wonderful years together!"
        } else {
          "Happy Anniversary $cleanName! Wishing you many more wonderful years together!"
        }
      else -> "Wishing you the very best on $cleanName!"
    }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SendWishDialog(
  reminder: Reminder,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  var message by remember(reminder.id, reminder.title) {
    mutableStateOf(WishHelper.buildDefaultWishMessage(reminder))
  }

  Dialog(onDismissRequest = onDismiss) {
    GlassSurface(
      level = GlassLevel.DIALOG,
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier.testTag("send_wish_dialog"),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Text(
          text = strings.sendWishDialogTitle,
          style = MaterialTheme.typography.titleLarge,
          color = palette.textPrimary,
        )

        GlassSurface(level = GlassLevel.CARD, shape = RoundedCornerShape(8.dp)) {
          Box(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
          ) {
            BasicTextField(
              value = message,
              onValueChange = { message = it },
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
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GlassPillButton(
            text = strings.sendWishViaWhatsApp,
            icon = Icons.Outlined.ChatBubbleOutline,
            isPrimary = true,
            onClick = {
              WishHelper.launchWhatsAppWish(context, message.trim())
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
              WishHelper.launchSmsWish(context, message.trim())
              onDismiss()
            },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier.testTag("send_wish_sms"),
          )
          GlassPillButton(
            text = strings.sendWishOtherApps,
            icon = Icons.Outlined.Share,
            isPrimary = false,
            onClick = {
              WishHelper.launchShareWish(context, message.trim())
              onDismiss()
            },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier.testTag("send_wish_other"),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = onDismiss,
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Text(strings.cancel, color = palette.textSecondary)
          }
        }
      }
    }
  }
}
