package com.egyphs.littlepharaoh

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.ui.state.AppScreen
import com.egyphs.littlepharaoh.ui.state.PharaohViewModel
import org.junit.Assume
import org.junit.Rule
import org.junit.Test

/**
 * Per-gate board-alignment QA captures (P2 revision): opens the first level of
 * every gate via the public enterLevelIntro() entry point and captures the
 * Study screen once all circles have dropped, for visual socket-fit review.
 * Skipped unless instrumentation arg captureScreens=true (same gate as the
 * main capture spec). Host watcher: QA_CAPTURE=1 bash E2E_EVIDENCE/capture_screens.sh
 */
@OptIn(ExperimentalTestApi::class)
class LittlePharaohBoardQaCaptureTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private val syncDir: java.io.File by lazy {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
            .getExternalFilesDir(null) ?: error("getExternalFilesDir(null) returned null")
        java.io.File(base, "e2e_sync")
    }

    @Test
    fun captureAllGateStudyBoards() {
        Assume.assumeTrue(
            "Screenshot capture is disabled",
            InstrumentationRegistry.getArguments().getString("captureScreens") == "true"
        )

        val rule = composeTestRule
        check(syncDir.exists() || syncDir.mkdirs()) { "Could not create screenshot sync directory" }
        val viewModel = ViewModelProvider(rule.activity)[PharaohViewModel::class.java]

        (1..10).forEach { gateId ->
            val firstLevelId = ArabicContentPack.levelsForGate(gateId).first().id
            rule.activity.runOnUiThread { viewModel.enterLevelIntro(firstLevelId) }

            waitForScreen(rule, viewModel, AppScreen.LEVEL_INTRO)
            rule.onNodeWithTag("level_intro_start_button").performClick()

            waitForScreen(rule, viewModel, AppScreen.STUDY)
            rule.waitUntil(20_000) {
                val run = viewModel.uiState.value.levelRun
                run != null && run.studyVisibleCount >= run.circles.size
            }
            capture(rule, "QA_gate%02d_study".format(gateId))
        }
    }

    private fun capture(rule: ComposeTestRule, name: String) {
        val ready = java.io.File(syncDir, "$name.ready")
        val go = java.io.File(syncDir, "$name.go")
        go.delete()
        ready.delete()
        rule.waitForIdle()
        ready.writeText(name)

        val deadline = System.currentTimeMillis() + 30_000
        while (!go.exists() && System.currentTimeMillis() < deadline) {
            Thread.sleep(100)
        }
        check(go.exists()) { "Timed out waiting for host capture release: $name" }
        ready.delete()
        go.delete()
    }

    private fun waitForScreen(
        rule: ComposeTestRule,
        viewModel: PharaohViewModel,
        screen: AppScreen,
        timeoutMillis: Long = 15_000
    ) {
        rule.waitUntil(timeoutMillis) { viewModel.uiState.value.screen == screen }
    }
}
