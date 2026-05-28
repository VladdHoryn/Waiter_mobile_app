package com.example.lab_6

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import okhttp3.internal.wait

@RunWith(AndroidJUnit4::class)
class AddOrderFlowTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun testAddOrderFlow() {
        val onboardingNodes = composeTestRule.onAllNodesWithText("Ввести ім'я").fetchSemanticsNodes()
        if (onboardingNodes.isNotEmpty()) {
            composeTestRule.onNodeWithText("Ввести ім'я").performClick()
            composeTestRule.onNodeWithText("Ім'я").performTextInput("Тестувальник")
            composeTestRule.onNodeWithText("Зберегти").performClick()
        }

        composeTestRule.onNodeWithText("Список замовлень").assertIsDisplayed()

        composeTestRule.onNodeWithContentDescription("Add").performClick()

        composeTestRule.onNodeWithText("Основна інформація").assertIsDisplayed()

        composeTestRule.onNodeWithText("Номер столу (1-20)").performTextInput("18")
        composeTestRule.onNodeWithText("Страва").performTextInput("Pastaaaa Carbonara")
        composeTestRule.onNodeWithText("Код (ORDER-123)").performTextInput("ORDER-777")

        composeTestRule.onNodeWithText("Оберіть статус")
            .performScrollTo()
            .performClick()
        composeTestRule.onNodeWithText("Active").performClick()

        composeTestRule.onNode(isToggleable())
            .performScrollTo()
            .performClick()

        composeTestRule.onNodeWithText("Зберегти")
            .performScrollTo()
            .performClick()

        Thread.sleep(5000)

        composeTestRule.onNodeWithText("Список замовлень").assertIsDisplayed()

        Thread.sleep(5000)

        composeTestRule.onNode(hasScrollToIndexAction())
            .performTouchInput {
                swipeDown(startY = top, endY = bottom)
            }

        Thread.sleep(5000)

        composeTestRule.waitUntil(timeoutMillis = 10000) {
            composeTestRule.onAllNodesWithText("Стіл 18").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNode(hasScrollToIndexAction())
            .performScrollToNode(hasText("Стіл 18"))

        composeTestRule.onNodeWithText("Стіл 18").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pastaaaa Carbonara").assertIsDisplayed()
    }
}