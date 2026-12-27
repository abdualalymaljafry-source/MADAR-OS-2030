package com.madar.os

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.madar.core.Domain
import org.junit.Rule
import org.junit.Test

/** Runs on a fresh Arabic CI device; does not create, edit or delete user records. */
class NahdaVisualDeviceTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun everySectionStillOpensFromNewHome() {
        rule.onNodeWithTag("nahda-nav-home").performClick()
        for (section in Domain.Section.values()) {
            val tag = "nahda-section-" + section.name
            rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(tag))
            rule.onNodeWithTag(tag).assertHasClickAction().performClick()
            // The original section page has no home tiles.
            rule.onNodeWithTag(tag).assertDoesNotExist()
            rule.onNodeWithTag("nahda-nav-home").performClick()
        }
    }

    @Test fun reduceMotionIsAnActualPreference() {
        rule.onNodeWithTag("nahda-nav-settings").performClick()
        val tag = "nahda-reduce-motion"
        val old = rule.activity.getSharedPreferences("madar-ui", 0).getBoolean("reduce-motion", false)
        try {
            rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(tag))
            rule.onNodeWithTag(tag).performClick()
            if (old) rule.onNodeWithTag(tag).assertIsOff() else rule.onNodeWithTag(tag).assertIsOn()
            rule.activityRule.scenario.recreate()
            rule.onNodeWithTag("nahda-nav-settings").performClick()
            rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(tag))
            if (old) rule.onNodeWithTag(tag).assertIsOff() else rule.onNodeWithTag(tag).assertIsOn()
        } finally {
            rule.onNodeWithTag("nahda-nav-settings").performClick()
            rule.onNode(hasScrollAction()).performScrollToNode(hasTestTag(tag))
            if (rule.activity.getSharedPreferences("madar-ui", 0).getBoolean("reduce-motion", false) != old)
                rule.onNodeWithTag(tag).performClick()
        }
    }
}
