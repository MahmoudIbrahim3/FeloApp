package com.mahmoud.feelo.feature.onboarding.intro

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.mahmoud.feelo.core.designsystem.component.PagerDots
import com.mahmoud.feelo.core.designsystem.component.PrimaryButton
import com.mahmoud.feelo.core.designsystem.component.Text
import com.mahmoud.feelo.core.designsystem.preview.FeeloPreview
import com.mahmoud.feelo.core.designsystem.theme.FeeloTheme
import com.mahmoud.feelo.feature.onboarding.OnboardingEvent
import com.mahmoud.feelo.feature.onboarding.SetupMaxWidth
import com.mahmoud.feelo.feature.onboarding.resources.Res
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_1_body
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_1_button
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_1_title
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_2_body
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_2_title
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_3_body
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_3_title
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_4_body
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_4_free
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_4_title
import com.mahmoud.feelo.feature.onboarding.resources.onb_intro_skip
import com.mahmoud.feelo.feature.onboarding.resources.onb_next
import com.mahmoud.feelo.feature.onboarding.resources.onb_start
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** Test tags of the intro (used by the UI tests). */
object IntroTestTags {
    const val PAGER = "intro_pager"
    const val SKIP = "intro_skip"
    const val PRIMARY = "intro_primary"
    fun page(index: Int) = "intro_page_$index"
}

/** Horizontal padding of the intro's content. */
private val ContentPadding = 28.dp

/** The skip button's own inner padding; the top row is narrower by this much so the text lines up. */
private val SkipInnerPadding = 12.dp

private class IntroPageCopy(val title: StringResource, val body: StringResource, val button: StringResource)

private val Pages = listOf(
    IntroPageCopy(Res.string.onb_intro_1_title, Res.string.onb_intro_1_body, Res.string.onb_intro_1_button),
    IntroPageCopy(Res.string.onb_intro_2_title, Res.string.onb_intro_2_body, Res.string.onb_next),
    IntroPageCopy(Res.string.onb_intro_3_title, Res.string.onb_intro_3_body, Res.string.onb_next),
    IntroPageCopy(Res.string.onb_intro_4_title, Res.string.onb_intro_4_body, Res.string.onb_start),
)

/**
 * The intro before the PIN step: four swipeable pages, one benefit each (illustration, title,
 * one line, one button). "تخطّي" and the last page's button open the PIN step through
 * [OnboardingEvent.StartClicked]. System back walks back through the pages; on page 1 it does
 * the default. Saves nothing.
 */
@Composable
fun IntroScreen(onEvent: (OnboardingEvent) -> Unit, modifier: Modifier = Modifier) {
    val colors = FeeloTheme.colors
    val pagerState = rememberPagerState(pageCount = { INTRO_PAGE_COUNT })
    val scope = rememberCoroutineScope()
    val page = pagerState.currentPage

    fun perform(action: IntroAction?) {
        when (action) {
            is IntroAction.GoToPage -> scope.launch { pagerState.animateScrollToPage(action.page) }
            IntroAction.OpenPin -> onEvent(OnboardingEvent.StartClicked)
            null -> Unit
        }
    }

    NavigationBackHandler(
        state = rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = IntroFlow.handlesBack(page),
        onBackCompleted = { perform(IntroFlow.onBack(pagerState.currentPage)) },
    )

    Box(
        modifier.fillMaxSize().background(colors.childBackground),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .widthIn(max = SetupMaxWidth)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 20.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Always 48dp tall, so the content doesn't jump when "تخطّي" hides on the last page.
            Row(
                Modifier.fillMaxWidth().height(48.dp).padding(horizontal = ContentPadding - SkipInnerPadding),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (IntroFlow.showsSkip(page)) {
                    SkipButton(onClick = { perform(IntroFlow.onSkip()) })
                }
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth().testTag(IntroTestTags.PAGER),
            ) { index ->
                IntroPage(
                    page = index,
                    modifier = Modifier.fillMaxSize().padding(horizontal = ContentPadding).testTag(IntroTestTags.page(index)),
                )
            }
            Spacer(Modifier.height(36.dp))
            PagerDots(pageCount = INTRO_PAGE_COUNT, currentPage = page)
            Spacer(Modifier.height(28.dp))
            PrimaryButton(
                text = stringResource(Pages[page].button),
                onClick = { perform(IntroFlow.onPrimary(pagerState.currentPage)) },
                modifier = Modifier.padding(horizontal = ContentPadding).fillMaxWidth().testTag(IntroTestTags.PRIMARY),
                shape = FeeloTheme.shapes.pill,
            )
        }
    }
}

@Composable
private fun IntroPage(page: Int, modifier: Modifier = Modifier) {
    val colors = FeeloTheme.colors
    val typography = FeeloTheme.typography
    val copy = Pages[page]
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        // Takes what the text leaves and scales down to fit; the text is never cut.
        IntroIllustration(page, Modifier.weight(1f).fillMaxWidth())
        Spacer(Modifier.height(FeeloTheme.spacing.md))
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(copy.title),
                modifier = Modifier.semantics { heading() },
                style = if (page == 0) typography.heroTitle.copy(fontSize = 32.sp, lineHeight = 42.sp) else typography.heroTitle,
                color = colors.ink,
                textAlign = TextAlign.Center,
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(copy.body), style = typography.bodyRelaxed, color = colors.muted, textAlign = TextAlign.Center)
                if (page == INTRO_PAGE_COUNT - 1) {
                    Text(
                        text = stringResource(Res.string.onb_intro_4_free),
                        style = typography.labelMedium,
                        color = colors.highlightPurple,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun SkipButton(onClick: () -> Unit) {
    Box(
        Modifier
            .defaultMinSize(minWidth = FeeloTheme.sizes.minTouchTarget, minHeight = FeeloTheme.sizes.minTouchTarget)
            .clip(FeeloTheme.shapes.pill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = SkipInnerPadding)
            .testTag(IntroTestTags.SKIP),
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(Res.string.onb_intro_skip), style = FeeloTheme.typography.bodyMedium, color = FeeloTheme.colors.muted)
    }
}

@Preview
@Composable
private fun IntroPreview() = FeeloPreview { IntroScreen(onEvent = {}) }
