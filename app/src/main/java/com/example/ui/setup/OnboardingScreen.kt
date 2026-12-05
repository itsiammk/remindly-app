package com.example.ui.setup

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.localization.LocalStrings
import com.example.ui.theme.AmbientOrbBackground
import com.example.ui.theme.GlassLevel
import com.example.ui.theme.GlassPillButton
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalRemindlyPalette
import com.example.ui.theme.RemindlyTokens
import kotlinx.coroutines.launch

private data class OnboardingPage(
  val icon: ImageVector,
  val title: String,
  val body: String,
  val badge: String,
)

private val ONBOARDING_PAGES =
  listOf(
    OnboardingPage(
      icon = Icons.Outlined.EventAvailable,
      title = "Never miss what matters",
      body =
        "Track birthdays, anniversaries, bills, and daily habits in seconds using your device's local clock.",
      badge = "Simple & Calm",
    ),
    OnboardingPage(
      icon = Icons.Outlined.Lock,
      title = "100% offline & reliable",
      body =
        "Everything stays on your phone — zero accounts, zero internet access. Set up alarm permissions for reliable alerts, or import birthdays from Contacts later.",
      badge = "Private Setup",
    ),
    OnboardingPage(
      icon = Icons.Outlined.Cake,
      title = "Start your birthday list",
      body =
        "Import birthdays already saved in your phone Contacts cleanly, or add your first birthday right now.",
      badge = "Ready to Begin",
    ),
  )

@Composable
fun OnboardingScreen(
  onFinishToPermissions: () -> Unit,
  onSkipToHome: () -> Unit,
  onAddFirstBirthday: () -> Unit = onSkipToHome,
  onImportContacts: () -> Unit = onSkipToHome,
) {
  val palette = LocalRemindlyPalette.current
  val strings = LocalStrings.current
  val pagerState = rememberPagerState(pageCount = { ONBOARDING_PAGES.size })
  val scope = rememberCoroutineScope()
  val isLastPage = pagerState.currentPage == ONBOARDING_PAGES.lastIndex

  AmbientOrbBackground {
    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        modifier =
          Modifier.fillMaxSize()
            .widthIn(max = 560.dp)
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        // Top Skip row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = onSkipToHome,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("onboarding_skip_button"),
          ) {
            Text(strings.onboardingSkip, color = palette.textSecondary)
          }
        }

        // 3-screen Pager
        HorizontalPager(
          state = pagerState,
          modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { pageIndex ->
          val page = ONBOARDING_PAGES[pageIndex]
          Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            GlassSurface(
              level = GlassLevel.CARD,
              shape = RoundedCornerShape(RemindlyTokens.Radius.md),
              tintOverlay = palette.primaryAccent,
              accentBorder = palette.primaryAccent.copy(alpha = 0.40f),
              modifier = Modifier.size(148.dp),
            ) {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                  val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
                  drawCircle(
                    color = palette.primaryAccent.copy(alpha = 0.22f),
                    radius = size.minDimension * 0.38f,
                    style = stroke,
                  )
                  drawCircle(
                    color = palette.primaryAccent.copy(alpha = 0.12f),
                    radius = size.minDimension * 0.26f,
                  )
                }
                Icon(
                  imageVector = page.icon,
                  contentDescription = null,
                  tint = palette.primaryAccent,
                  modifier = Modifier.size(48.dp),
                )
              }
            }

            Spacer(modifier = Modifier.height(26.dp))

            Text(
              text = page.badge.uppercase(),
              style = MaterialTheme.typography.titleSmall,
              color = palette.primaryAccent,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
              text = page.title,
              style = MaterialTheme.typography.headlineMedium,
              color = palette.textPrimary,
              textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text = page.body,
              style = MaterialTheme.typography.bodyLarge,
              color = palette.textSecondary.copy(alpha = 0.86f),
              textAlign = TextAlign.Center,
            )

            if (pageIndex == 1) {
              Spacer(modifier = Modifier.height(22.dp))
              GlassPillButton(
                text = "Set up alarm permissions",
                icon = Icons.Outlined.Shield,
                isPrimary = false,
                onClick = onFinishToPermissions,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                modifier = Modifier.testTag("onboarding_permissions_button"),
              )
            } else if (pageIndex == 2) {
              Spacer(modifier = Modifier.height(22.dp))
              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                GlassPillButton(
                  text = strings.importFromContacts,
                  icon = Icons.Outlined.Contacts,
                  isPrimary = true,
                  onClick = onImportContacts,
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(48.dp)
                      .testTag("onboarding_import_contacts_button"),
                )
                GlassPillButton(
                  text = strings.onboardingAddFirstBirthday,
                  icon = Icons.Outlined.Cake,
                  isPrimary = false,
                  onClick = onAddFirstBirthday,
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(48.dp)
                      .testTag("onboarding_add_first_button"),
                )
              }
            }
          }
        }

        // Dots + Bottom Primary Action Button
        Column(
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            repeat(ONBOARDING_PAGES.size) { idx ->
              val active = pagerState.currentPage == idx
              val indicatorWidth by
                animateDpAsState(
                  targetValue = if (active) 26.dp else 8.dp,
                  animationSpec = tween(180),
                  label = "onboarding_indicator_width",
                )
              Box(
                modifier =
                  Modifier.height(6.dp)
                    .width(indicatorWidth)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                      if (active) palette.primaryAccent
                      else palette.textSecondary.copy(alpha = 0.28f)
                    ),
              )
            }
          }

          GlassPillButton(
            text = if (isLastPage) strings.onboardingGetStarted else strings.onboardingNext,
            isPrimary = !isLastPage,
            onClick = {
              if (isLastPage) {
                onSkipToHome()
              } else {
                scope.launch {
                  pagerState.animateScrollToPage(pagerState.currentPage + 1)
                }
              }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("onboarding_next_button"),
          )
        }
      }
    }
  }
}
