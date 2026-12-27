package com.madar.os

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

/** On a fresh CI emulator, verify the actual first-run UI and arithmetic workflow. */
class RecoveryUiDeviceTest {
    @get:Rule val rule=createAndroidComposeRule<MainActivity>()
    @Test fun firstLaunchAndMathDrill(){
        rule.waitUntil(15_000) {
            rule.onAllNodesWithText("نهضة المسلم",substring=false).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("مدرسة"))
        rule.onNodeWithText("مدرسة",substring=false).performClick()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("تدريب الحساب التفاعلي"))
        rule.onNodeWithText("تدريب الحساب التفاعلي").assertExists()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("الإجابة"))
        rule.onNode(hasText("الإجابة") and hasSetTextAction()).performTextInput("8")
        rule.onNodeWithText("تحقق",substring=false).performClick()
        rule.onNodeWithText("إجابة صحيحة",substring=false).assertExists()
    }
}
