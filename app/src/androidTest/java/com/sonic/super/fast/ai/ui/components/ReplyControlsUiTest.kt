package com.sonic.`super`.fast.ai.ui.components

import com.sonic.`super`.fast.ai.data.audio.ReadAloudState
import com.sonic.`super`.fast.ai.data.audio.SpeechSegment
import com.sonic.`super`.fast.ai.domain.model.AgentKind
import com.sonic.`super`.fast.ai.domain.model.ApiCallUsage
import com.sonic.`super`.fast.ai.domain.model.TokenUsage
import com.sonic.`super`.fast.ai.i18n.L
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ReplyControlsUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun usageOpensAtTheFooterAndPreservesPayloadAndCallDetails() {
        var payloadOpens = 0
        val usage = TokenUsage(promptTokens = 512, outputTokens = 73, cachedTokens = 512,
            model = "example/model-id", costUsd = .010135, durationMs = 1400,
            apiCalls = listOf(ApiCallUsage(input = 400, output = 44), ApiCallUsage(input = 112, output = 29)))
        compose.setContent {
            MaterialTheme {
                ChatWindow(true, false, "reply", AgentKind.CODEX) {
                    CompositionLocalProvider(LocalChatLive provides false) {
                        TokenUsageTelemetryPill("id", usage, null, { payloadOpens++ }, compact = true)
                    }
                }
            }
        }
        compose.onNodeWithContentDescription(L.components.a11y.tokenUsage(512, 73), substring = true).performClick()
        compose.onNodeWithText(L.components.tokenUsageDetails.replyDetails).assertIsDisplayed()
        compose.onNodeWithText("model-id").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(formatCostFull(.010135)).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(L.components.tokenUsageDetails.eachApiCall(2)).performScrollTo().performClick()
        compose.onNodeWithText("#2", substring = true).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(L.components.tokenUsageDetails.viewRawPayload).performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, payloadOpens) }
    }

    @Test fun expandedReaderHasSentenceNavigationAndCanCollapseWhilePaused() {
        var collapses = 0
        val state = ReadAloudState(targetId = "sample", isPaused = true, segmentIndex = 1, segmentCount = 3,
            segments = listOf(SpeechSegment("First"), SpeechSegment("Second"), SpeechSegment("Third")))
        compose.setContent {
            MaterialTheme { ReadAloudReaderOverlay(state) { collapses++ } }
        }
        compose.onNodeWithText("Second").assertIsSelected()
        compose.onNodeWithContentDescription(L.components.readAloud.previousSentence).assertIsEnabled()
        compose.onNodeWithContentDescription(L.components.readAloud.nextSentence).assertIsEnabled()
        compose.onNodeWithContentDescription(L.components.readAloud.resume).assertIsDisplayed()
        compose.onNodeWithContentDescription(L.components.readAloud.collapseReader).performClick()
        compose.runOnIdle { assertEquals(1, collapses) }
    }
}
