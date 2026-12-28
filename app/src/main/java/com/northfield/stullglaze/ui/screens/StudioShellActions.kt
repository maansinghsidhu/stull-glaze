package com.northfield.stullglaze.ui.screens

import android.app.Activity
import android.net.Uri
import com.northfield.stullglaze.domain.model.Atmosphere
import com.northfield.stullglaze.domain.model.KilnSegment
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.ui.viewmodel.StudioPane
import java.io.File

data class StudioShellActions(
    val onSelectPane: (StudioPane) -> Unit,
    val onSelectRecipe: (String) -> Unit,
    val onCreateRecipe: (String, String, Atmosphere) -> Unit,
    val onPinWidget: (String) -> Unit,
    val onToggleVectors: () -> Unit,
    val onSetBatchGrams: (Double) -> Unit,
    val onUpdateIngredientPercent: (String, Double) -> Unit,
    val onAddOrSwapIngredient: (String?, RawMaterial, Double, Boolean) -> Unit,
    val onRemoveIngredient: (String) -> Unit,
    val onSaveMaterial: (RawMaterial) -> Unit,
    val onSaveKilnSchedule: (String, String, Atmosphere, List<KilnSegment>, String) -> Unit,
    val onAddTestTile: (String, String, String) -> Unit,
    val onDeleteTestTile: (String) -> Unit,
    val onRunAiDiagnosis: (String, Uri?) -> Unit,
    val onSelectBlendPartner: (String) -> Unit,
    val onImportRecipeText: (String) -> Unit,
    val onExportPdf: () -> File?,
    val onSetFahrenheit: (Boolean) -> Unit,
    val onSetDynamicColor: (Boolean) -> Unit,
    val onSetDebugPro: (Boolean) -> Unit,
    val onPurchaseProduct: (String) -> Unit,
    val onRestorePurchases: () -> Unit,
    val onGoogleSignIn: (Activity) -> Unit,
    val onGoogleSignOut: () -> Unit,
    val onSyncNow: () -> Unit,
    val onClearFeedback: () -> Unit,
)
