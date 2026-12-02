package com.mahmoud.feelo.feature.onboarding.intro

/** The intro has four pages, one benefit each. */
const val INTRO_PAGE_COUNT = 4

/** What a tap or a back press on the intro leads to. */
sealed interface IntroAction {
    /** Scroll (animated) to [page], 0-based. */
    data class GoToPage(val page: Int) : IntroAction

    /** Leave the intro for the PIN step. */
    data object OpenPin : IntroAction
}

/**
 * The intro's rules, kept apart from Compose so they can be tested. Pages are 0-based.
 * The intro saves nothing; the current page lives in the pager.
 */
object IntroFlow {
    private const val LAST_PAGE = INTRO_PAGE_COUNT - 1

    /** The bottom button: next page on pages 1–3, the PIN step on page 4. */
    fun onPrimary(page: Int): IntroAction =
        if (page >= LAST_PAGE) IntroAction.OpenPin else IntroAction.GoToPage(page + 1)

    /** "تخطّي": straight to the PIN step. */
    fun onSkip(): IntroAction = IntroAction.OpenPin

    /** System back: the previous page on pages 2–4; null on page 1 (the default back). */
    fun onBack(page: Int): IntroAction? = if (page > 0) IntroAction.GoToPage(page - 1) else null

    /** "تخطّي" shows on pages 1–3 and hides on the last page. */
    fun showsSkip(page: Int): Boolean = page < LAST_PAGE

    /** Whether the intro handles system back itself on [page]. */
    fun handlesBack(page: Int): Boolean = page > 0
}
