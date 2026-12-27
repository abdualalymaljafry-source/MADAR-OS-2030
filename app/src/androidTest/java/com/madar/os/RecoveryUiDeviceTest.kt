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
        fun reveal(tag:String):SemanticsNodeInteraction {
            rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(tag))
            return rule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
        }
        reveal("math-question").assertTextEquals("4 + 4")
        reveal("math-answer").performTextInput("8")
        rule.onNodeWithTag("math-answer").assertTextContains("8")
        reveal("math-check").assertIsEnabled().performClick()
        reveal("math-feedback").assertTextEquals("إجابة صحيحة")
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("المستوى 1 • الإجابات الصحيحة 1"))
        rule.onNodeWithText("المستوى 1 • الإجابات الصحيحة 1").assertIsDisplayed()
        reveal("math-next").performClick()
        reveal("math-question").assertTextEquals("8 − 4")
        reveal("math-answer").performTextInput("0")
        reveal("math-check").assertIsEnabled().performClick()
        reveal("math-feedback").assertTextEquals("الإجابة الصحيحة: 4")
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("المستوى 1 • الإجابات الصحيحة 1"))
        rule.onNodeWithText("المستوى 1 • الإجابات الصحيحة 1").assertIsDisplayed()
    }
}
