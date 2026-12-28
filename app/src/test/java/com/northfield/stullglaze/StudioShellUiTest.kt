package com.northfield.stullglaze

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.northfield.stullglaze.domain.chemistry.DefaultCeramicLibrary
import com.northfield.stullglaze.domain.model.AppTier
import com.northfield.stullglaze.domain.model.EntitlementState
import com.northfield.stullglaze.ui.screens.StudioShellScreen
import com.northfield.stullglaze.ui.theme.StullGlazeTheme
import com.northfield.stullglaze.ui.viewmodel.StudioPane
import com.northfield.stullglaze.ui.viewmodel.StudioUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StudioShellUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `formula screen renders stull canvas, metrics, and switches panes`() {
        var selectedPane = StudioPane.FORMULA
        val state =
            StudioUiState(
                isLoading = false,
                selectedPane = StudioPane.FORMULA,
                recipes = DefaultCeramicLibrary.starterRecipes,
                materials = DefaultCeramicLibrary.materials,
                schedules = DefaultCeramicLibrary.starterKilnSchedules,
                entitlement = EntitlementState(tier = AppTier.FREE),
            )

        composeRule.setContent {
            StullGlazeTheme {
                StudioShellScreen(
                    state = state,
                    onSelectPane = { selectedPane = it },
                    onSelectRecipe = {},
                    onCreateRecipe = { _, _, _ -> },
                    onPinWidget = {},
                    onToggleVectors = {},
                    onSetBatchGrams = {},
                    onUpdateIngredientPercent = { _, _ -> },
                    onAddOrSwapIngredient = { _, _, _, _ -> },
                    onRemoveIngredient = {},
                    onSaveMaterial = {},
                    onSaveKilnSchedule = { _, _, _, _, _ -> },
                    onAddTestTile = { _, _, _ -> },
                    onDeleteTestTile = {},
                    onRunAiDiagnosis = { _, _ -> },
                    onSelectBlendPartner = {},
                    onImportRecipeText = {},
                    onExportPdf = { null },
                    onSetFahrenheit = {},
                    onSetDynamicColor = {},
                    onSetDebugPro = {},
                    onPurchaseProduct = {},
                    onRestorePurchases = {},
                    onGoogleSignIn = {},
                    onGoogleSignOut = {},
                    onSyncNow = {},
                    onClearFeedback = {},
                )
            }
        }

        composeRule.onNodeWithTag("stull_map_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("metric_sio2").assertIsDisplayed()
        composeRule.onNodeWithTag("metric_al2o3").assertIsDisplayed()
        composeRule.onNodeWithTag("pill_stull_zone").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_materials").performClick()
        assertEquals(StudioPane.MATERIALS, selectedPane)
    }
}
