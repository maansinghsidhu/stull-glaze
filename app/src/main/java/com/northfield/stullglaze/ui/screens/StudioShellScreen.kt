package com.northfield.stullglaze.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.northfield.stullglaze.R
import com.northfield.stullglaze.data.export.RecipeExchangeSerializer
import com.northfield.stullglaze.domain.chemistry.OrtonConeTable
import com.northfield.stullglaze.domain.chemistry.UmfCalculator
import com.northfield.stullglaze.domain.model.KilnSchedule
import com.northfield.stullglaze.domain.model.Oxide
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.domain.model.RecipeIngredient
import com.northfield.stullglaze.ui.components.ChemistryGlossaryDialog
import com.northfield.stullglaze.ui.components.FolioHeaderActions
import com.northfield.stullglaze.ui.components.FolioTimelineHeader
import com.northfield.stullglaze.ui.components.ImportRecipeSheet
import com.northfield.stullglaze.ui.components.KilnScheduleEditorSheet
import com.northfield.stullglaze.ui.components.MaterialOxideEditorSheet
import com.northfield.stullglaze.ui.components.MaterialPickerSheet
import com.northfield.stullglaze.ui.components.NewRecipeDialog
import com.northfield.stullglaze.ui.components.PaywallModal
import com.northfield.stullglaze.ui.components.SettingsAndSyncSheet
import com.northfield.stullglaze.ui.components.StullMapCanvas
import com.northfield.stullglaze.ui.components.atmosphereLabel
import com.northfield.stullglaze.ui.components.formatOxideSummary
import com.northfield.stullglaze.ui.viewmodel.StudioPane
import com.northfield.stullglaze.ui.viewmodel.StudioUiState
import java.io.File
import java.util.Locale

private class StudioModalState(
    initialShowNewRecipe: Boolean = false,
) {
    var showNewRecipeDialog by mutableStateOf(initialShowNewRecipe)
    var showGlossaryDialog by mutableStateOf(false)
    var showSettingsSheet by mutableStateOf(false)
    var showPaywallSheet by mutableStateOf(false)
    var showImportSheet by mutableStateOf(false)
    var showKilnEditor by mutableStateOf(false)
    var pickerReplaceId by mutableStateOf<String?>(null)
    var showMaterialPicker by mutableStateOf(false)
    var editingMaterialId by mutableStateOf<String?>(null)
    var showMaterialEditor by mutableStateOf(false)
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StudioShellScreen(
    state: StudioUiState,
    actions: StudioShellActions,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showNewRecipe by rememberSaveable { mutableStateOf(false) }
    var showGlossary by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showPaywall by rememberSaveable { mutableStateOf(false) }
    var showImport by rememberSaveable { mutableStateOf(false) }
    var showKiln by rememberSaveable { mutableStateOf(false) }
    var pickerReplaceId by rememberSaveable { mutableStateOf<String?>(null) }
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var editingMatId by rememberSaveable { mutableStateOf<String?>(null) }
    var showMatEditor by rememberSaveable { mutableStateOf(false) }

    val modals =
        remember {
            StudioModalState()
        }.apply {
            showNewRecipeDialog = showNewRecipe
            showGlossaryDialog = showGlossary
            showSettingsSheet = showSettings
            showPaywallSheet = showPaywall
            showImportSheet = showImport
            showKilnEditor = showKiln
            this.pickerReplaceId = pickerReplaceId
            showMaterialPicker = showPicker
            this.editingMaterialId = editingMatId
            showMaterialEditor = showMatEditor
        }

    val message = state.feedbackBanner ?: state.entitlement.statusMessage
    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            actions.onClearFeedback()
        }
    }

    val tilePhotoPicker =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia(),
        ) { uri ->
            if (uri != null) {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
                actions.onAddTestTile("${state.activeRecipe.name} Tile", "Stoneware", uri.toString())
            }
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .semantics { testTagsAsResourceId = true },
    ) {
        FolioTimelineHeader(
            recipes = state.recipes,
            activeRecipe = state.activeRecipe,
            umf = state.umf,
            isPro = state.entitlement.isPro,
            selectedPane = state.selectedPane,
            actions =
                FolioHeaderActions(
                    onSelectRecipe = actions.onSelectRecipe,
                    onNewRecipeClick = { showNewRecipe = true },
                    onPinWidgetClick = { actions.onPinWidget(state.activeRecipe.id) },
                    onSelectPane = actions.onSelectPane,
                    onOpenPaywall = { showPaywall = true },
                    onOpenGlossary = { showGlossary = true },
                    onOpenSettings = { showSettings = true },
                ),
        )

        SnackbarHost(hostState = snackbarHostState)

        StudioWorkbenchList(
            state = state,
            actions = actions,
            onOpenAddMaterial = { replaceId ->
                pickerReplaceId = replaceId
                showPicker = true
            },
            onOpenMaterialEditor = { matId ->
                editingMatId = matId
                showMatEditor = true
            },
            onOpenKilnEditor = { showKiln = true },
            onOpenImport = { showImport = true },
            onOpenPaywall = { showPaywall = true },
            onLaunchPhotoPicker = {
                tilePhotoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            modifier = Modifier.weight(1f),
        )
    }

    StudioModalsHost(
        state = state,
        actions = actions,
        modals = modals,
        onCloseNewRecipe = { showNewRecipe = false },
        onClosePicker = { showPicker = false },
        onCloseMatEditor = { showMatEditor = false },
        onCloseKiln = { showKiln = false },
        onCloseImport = { showImport = false },
        onClosePaywall = { showPaywall = false },
        onCloseSettings = { showSettings = false },
        onCloseGlossary = { showGlossary = false },
    )
}

@Composable
private fun StudioWorkbenchList(
    state: StudioUiState,
    actions: StudioShellActions,
    onOpenAddMaterial: (String?) -> Unit,
    onOpenMaterialEditor: (String?) -> Unit,
    onOpenKilnEditor: () -> Unit,
    onOpenImport: () -> Unit,
    onOpenPaywall: () -> Unit,
    onLaunchPhotoPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    LaunchedEffect(state.selectedPane) {
        listState.scrollToItem(0)
    }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth().navigationBarsPadding(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "stull_canvas_card") {
            StullMapCanvas(
                umf = state.umf,
                showVectors = state.showVectorsOnCanvas,
                showLineBlend = state.showLineBlendOnCanvas,
                lineBlendSteps = state.lineBlendSteps,
                onToggleVectors = actions.onToggleVectors,
            )
        }
        when (state.selectedPane) {
            StudioPane.FORMULA -> formulaPaneItems(state, actions, onOpenAddMaterial)
            StudioPane.MATERIALS -> materialsPaneItems(state, actions, onOpenMaterialEditor)
            StudioPane.KILN_TILES -> kilnPaneItems(state, actions, onOpenKilnEditor, onLaunchPhotoPicker, onOpenPaywall)
            StudioPane.BLEND_EXPORT -> blendExportPaneItems(context, state, actions, onOpenImport, onOpenPaywall)
        }
    }
}

private fun LazyListScope.formulaPaneItems(
    state: StudioUiState,
    actions: StudioShellActions,
    onOpenAddMaterial: (String?) -> Unit,
) {
    item(key = "umf_summary_metrics") { UmfMetricsPanel(state = state) }
    item(key = "batch_target_strip") {
        BatchBucketSelector(
            batchGrams = state.prefs.batchGrams,
            onSelectBatch = actions.onSetBatchGrams,
            onOpenAddMaterial = { onOpenAddMaterial(null) },
        )
    }
    val scaledMap = UmfCalculator.scaleBatchGrams(state.activeRecipe.ingredients, state.prefs.batchGrams)
    items(items = state.activeRecipe.ingredients, key = { it.materialId }) { ing ->
        IngredientRowCard(
            ingredient = ing,
            scaledGrams = scaledMap[ing.materialId] ?: 0.0,
            onDecrease = { actions.onUpdateIngredientPercent(ing.materialId, ing.percent - 1.0) },
            onIncrease = { actions.onUpdateIngredientPercent(ing.materialId, ing.percent + 1.0) },
            onSwap = { onOpenAddMaterial(ing.materialId) },
            onRemove = { actions.onRemoveIngredient(ing.materialId) },
        )
    }
}

private fun LazyListScope.materialsPaneItems(
    state: StudioUiState,
    actions: StudioShellActions,
    onOpenMaterialEditor: (String?) -> Unit,
) {
    item(key = "materials_header") {
        MaterialsDbHeader(onAddCustom = { onOpenMaterialEditor(null) })
    }
    items(items = state.materials, key = { it.id }) { mat ->
        MaterialDbRow(
            material = mat,
            onEdit = { onOpenMaterialEditor(mat.id) },
            onAddToRecipe = {
                actions.onAddOrSwapIngredient(null, mat, 5.0, false)
                actions.onSelectPane(StudioPane.FORMULA)
            },
        )
    }
}

private fun LazyListScope.kilnPaneItems(
    state: StudioUiState,
    actions: StudioShellActions,
    onOpenKilnEditor: () -> Unit,
    onLaunchPhotoPicker: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    item(key = "kiln_header") { KilnLogHeader(onOpenEditor = onOpenKilnEditor) }
    items(items = state.schedules, key = { it.id }) { sched ->
        KilnScheduleCard(schedule = sched, useFahrenheit = state.prefs.useFahrenheit)
    }
    item(key = "test_tile_strip") {
        TestTileStripSection(
            state = state,
            onPickPhoto = onLaunchPhotoPicker,
            onDeleteTile = actions.onDeleteTestTile,
            onRunAi = { note, uri ->
                if (!state.entitlement.isPro) onOpenPaywall() else actions.onRunAiDiagnosis(note, uri)
            },
        )
    }
}

private fun LazyListScope.blendExportPaneItems(
    context: android.content.Context,
    state: StudioUiState,
    actions: StudioShellActions,
    onOpenImport: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    item(key = "free_export_card") {
        FreeExportPanel(
            onShareText = {
                val text =
                    RecipeExchangeSerializer.exportPlainTextBatchSheet(
                        state.activeRecipe,
                        state.umf,
                        state.prefs.batchGrams,
                    )
                sharePlainText(context, state.activeRecipe.name, text)
            },
            onShareCsv = {
                val csv =
                    RecipeExchangeSerializer.exportCsv(
                        state.activeRecipe,
                        state.umf,
                        state.prefs.batchGrams,
                    )
                sharePlainText(context, "${state.activeRecipe.name}.csv", csv)
            },
            onShareJson = {
                sharePlainText(
                    context,
                    "${state.activeRecipe.name}.json",
                    RecipeExchangeSerializer.exportJson(state.activeRecipe),
                )
            },
            onOpenImport = onOpenImport,
        )
    }
    item(key = "line_blend_card") {
        LineBlendSection(
            state = state,
            onSelectPartner = actions.onSelectBlendPartner,
            onOpenPaywall = onOpenPaywall,
        )
    }
    item(key = "pdf_dossier_card") {
        PdfDossierPanel(
            state = state,
            onGeneratePdf = {
                if (!state.entitlement.isPro) onOpenPaywall() else actions.onExportPdf()
            },
            onSharePdf = { path -> sharePdfFile(context, File(path)) },
        )
    }
}

@Composable
private fun StudioModalsHost(
    state: StudioUiState,
    actions: StudioShellActions,
    modals: StudioModalState,
    onCloseNewRecipe: () -> Unit,
    onClosePicker: () -> Unit,
    onCloseMatEditor: () -> Unit,
    onCloseKiln: () -> Unit,
    onCloseImport: () -> Unit,
    onClosePaywall: () -> Unit,
    onCloseSettings: () -> Unit,
    onCloseGlossary: () -> Unit,
) {
    val context = LocalContext.current
    if (modals.showNewRecipeDialog) {
        NewRecipeDialog(
            onDismiss = onCloseNewRecipe,
            onCreate = { name, cone, atm ->
                onCloseNewRecipe()
                actions.onCreateRecipe(name, cone, atm)
            },
        )
    }
    if (modals.showMaterialPicker) {
        val replacingName =
            modals.pickerReplaceId?.let { id ->
                state.activeRecipe.ingredients.firstOrNull { it.materialId == id }?.materialName
            }
        MaterialPickerSheet(
            materials = state.materials,
            replacingMaterialName = replacingName,
            onDismiss = onClosePicker,
            onSelectMaterial = { mat, pct ->
                onClosePicker()
                actions.onAddOrSwapIngredient(modals.pickerReplaceId, mat, pct, false)
            },
        )
    }
    if (modals.showMaterialEditor) {
        val editingMat = modals.editingMaterialId?.let { id -> state.materials.firstOrNull { it.id == id } }
        MaterialOxideEditorSheet(
            initial = editingMat,
            onDismiss = onCloseMatEditor,
            onSave = { saved ->
                onCloseMatEditor()
                actions.onSaveMaterial(saved)
            },
        )
    }
    if (modals.showKilnEditor) {
        KilnScheduleEditorSheet(
            onDismiss = onCloseKiln,
            onSave = { name, cone, atm, segs, notes ->
                onCloseKiln()
                actions.onSaveKilnSchedule(name, cone, atm, segs, notes)
            },
        )
    }
    if (modals.showImportSheet) {
        ImportRecipeSheet(
            onDismiss = onCloseImport,
            onImport = { raw ->
                onCloseImport()
                actions.onImportRecipeText(raw)
                actions.onSelectPane(StudioPane.FORMULA)
            },
        )
    }
    if (modals.showPaywallSheet) {
        PaywallModal(
            entitlement = state.entitlement,
            onDismiss = onClosePaywall,
            onPurchaseProduct = actions.onPurchaseProduct,
            onRestorePurchases = actions.onRestorePurchases,
        )
    }
    if (modals.showSettingsSheet) {
        SettingsAndSyncSheet(
            useFahrenheit = state.prefs.useFahrenheit,
            dynamicColor = state.prefs.dynamicColorEnabled,
            debugProPreview = state.prefs.debugProPreview,
            cloudSync = state.cloudSync,
            onToggleFahrenheit = actions.onSetFahrenheit,
            onToggleDynamicColor = actions.onSetDynamicColor,
            onToggleDebugPro = actions.onSetDebugPro,
            onGoogleSignIn = { (context as? Activity)?.let(actions.onGoogleSignIn) },
            onGoogleSignOut = actions.onGoogleSignOut,
            onSyncNow = actions.onSyncNow,
            onDismiss = onCloseSettings,
        )
    }
    if (modals.showGlossaryDialog) {
        ChemistryGlossaryDialog(onDismiss = onCloseGlossary)
    }
}

@Composable
private fun KilnLogHeader(onOpenEditor: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.section_kiln_schedules),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Button(
            onClick = onOpenEditor,
            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_log_kiln"),
        ) {
            Text(stringResource(R.string.btn_log_kiln), maxLines = 1)
        }
    }
}

@Composable
private fun UmfMetricsPanel(state: StudioUiState) {
    val umf = state.umf
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.section_umf_breakdown),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(
                    label = stringResource(R.string.metric_sio2),
                    value = String.format(Locale.US, "%.2f", umf.siO2),
                    modifier = Modifier.weight(1f).testTag("metric_sio2"),
                )
                MetricTile(
                    label = stringResource(R.string.metric_al2o3),
                    value = String.format(Locale.US, "%.2f", umf.al2O3),
                    modifier = Modifier.weight(1f).testTag("metric_al2o3"),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricTile(
                    label = stringResource(R.string.metric_si_al),
                    value = String.format(Locale.US, "%.2f", umf.siAlRatio),
                    modifier = Modifier.weight(1f).testTag("metric_sial"),
                )
                MetricTile(
                    label = stringResource(R.string.metric_coe),
                    value = String.format(Locale.US, "%.2f", umf.coeLinear),
                    modifier = Modifier.weight(1f).testTag("metric_coe"),
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text =
                        "${stringResource(R.string.metric_knao_ro)} " +
                            String.format(Locale.US, "%.2f : %.2f", umf.r2oTotal, umf.roTotal),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text =
                        "${stringResource(R.string.metric_loi)} " +
                            String.format(Locale.US, "%.1f%%", umf.predictedLoiPercent) +
                            " · ${stringResource(R.string.metric_cost_kg)} " +
                            String.format(Locale.US, "$%.2f", umf.costPerKgUsd),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            val activeOxides = Oxide.entries.filter { (umf.oxideMoles[it] ?: 0.0) >= 0.01 }
            if (activeOxides.isNotEmpty()) {
                Text(
                    text =
                        activeOxides.joinToString("  ·  ") { ox ->
                            val moles = umf.oxideMoles[ox] ?: 0.0
                            "${ox.displayFormula} ${String.format(Locale.US, "%.2f", moles)}"
                        },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (umf.crazingRisk) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.warning_crazing),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BatchBucketSelector(
    batchGrams: Double,
    onSelectBatch: (Double) -> Unit,
    onOpenAddMaterial: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
        ) {
            listOf(
                100.0 to R.string.batch_100g,
                5000.0 to R.string.batch_5kg,
                10000.0 to R.string.batch_10kg,
            ).forEach { (grams, labelRes) ->
                FilterChip(
                    selected = kotlin.math.abs(batchGrams - grams) < 1.0,
                    onClick = { onSelectBatch(grams) },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("chip_batch_${grams.toInt()}"),
                    label = { Text(stringResource(labelRes), maxLines = 1) },
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Button(
            onClick = onOpenAddMaterial,
            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_add_ingredient"),
        ) {
            Text(stringResource(R.string.btn_add_ingredient), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun IngredientRowCard(
    ingredient: RecipeIngredient,
    scaledGrams: Double,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onSwap: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = ingredient.materialName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                Text(
                    text = String.format(Locale.US, "%.1f%% · %.1f g", ingredient.percent, scaledGrams),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (ingredient.isColorantAdditive) {
                    Text(
                        text = stringResource(R.string.label_additive),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrease, modifier = Modifier.testTag("btn_dec_${ingredient.materialId}")) {
                        Icon(Icons.Outlined.Remove, contentDescription = stringResource(R.string.btn_remove_material))
                    }
                    IconButton(onClick = onIncrease, modifier = Modifier.testTag("btn_inc_${ingredient.materialId}")) {
                        Icon(Icons.Outlined.Add, contentDescription = stringResource(R.string.btn_add_ingredient))
                    }
                    IconButton(onClick = onSwap, modifier = Modifier.testTag("btn_swap_${ingredient.materialId}")) {
                        Icon(Icons.Outlined.SwapHoriz, contentDescription = stringResource(R.string.btn_swap_material))
                    }
                    IconButton(onClick = onRemove, modifier = Modifier.testTag("btn_del_${ingredient.materialId}")) {
                        Icon(
                            Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.btn_remove_material),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MaterialsDbHeader(onAddCustom: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.section_materials_db),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
        )
        Button(
            onClick = onAddCustom,
            modifier = Modifier.heightIn(min = 48.dp).testTag("btn_new_custom_material"),
        ) {
            Text(stringResource(R.string.btn_new_custom_material), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun MaterialDbRow(
    material: RawMaterial,
    onEdit: () -> Unit,
    onAddToRecipe: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = material.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (material.isCustom) {
                    Text(
                        text = stringResource(R.string.label_custom_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
            Text(
                text = formatOxideSummary(material),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.label_material_meta, material.loiPercent, material.costPerKgUsd),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_edit_mat_${material.id}"),
                ) {
                    Text(stringResource(R.string.btn_edit_oxides), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onAddToRecipe,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_use_mat_${material.id}"),
                ) {
                    Text(stringResource(R.string.btn_use_in_glaze), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun KilnScheduleCard(
    schedule: KilnSchedule,
    useFahrenheit: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = schedule.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                val coneText = stringResource(R.string.label_cone_prefix, schedule.coneLabel)
                Text(
                    text = "$coneText · ${atmosphereLabel(schedule.atmosphere)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            schedule.segments.forEach { seg ->
                val rate = OrtonConeTable.formatRampRate(seg.rateCelsiusPerHour, useFahrenheit)
                val target = OrtonConeTable.formatTemperature(seg.targetCelsius, useFahrenheit)
                Text(
                    text = "${seg.stepNumber}. $rate -> $target (${seg.holdMinutes}m)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (schedule.notes.isNotBlank()) {
                Text(
                    text = schedule.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun TestTileStripSection(
    state: StudioUiState,
    onPickPhoto: () -> Unit,
    onDeleteTile: (String) -> Unit,
    onRunAi: (String, Uri?) -> Unit,
) {
    var selectedTileUriText by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedTileUri = selectedTileUriText?.let { Uri.parse(it) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.section_test_tiles),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = onPickPhoto,
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_pick_tile"),
            ) {
                Text(stringResource(R.string.btn_pick_tile_photo), maxLines = 1)
            }
        }

        if (state.testTiles.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.empty_test_tiles),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp),
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.testTiles.forEach { tile ->
                    Surface(
                        onClick = { selectedTileUriText = tile.imageUri },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.width(148.dp).testTag("card_tile_${tile.id}"),
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            AsyncImage(
                                model = tile.imageUri,
                                contentDescription = tile.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(84.dp).clip(RoundedCornerShape(8.dp)),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tile.title,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            TextButton(
                                onClick = { onDeleteTile(tile.id) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_del_tile_${tile.id}"),
                            ) {
                                Text(stringResource(R.string.btn_remove_material))
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider()
        AiDefectInspectorCard(
            state = state,
            onRunAi = { note -> onRunAi(note, selectedTileUri) },
        )
    }
}

@Composable
private fun AiDefectInspectorCard(
    state: StudioUiState,
    onRunAi: (String) -> Unit,
) {
    var observationNote by rememberSaveable { mutableStateOf("") }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_ai_inspector),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.label_pro_feature),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            OutlinedTextField(
                value = observationNote,
                onValueChange = { observationNote = it },
                placeholder = { Text(stringResource(R.string.hint_defect_note)) },
                modifier = Modifier.fillMaxWidth().testTag("input_defect_note"),
            )
            Button(
                onClick = { onRunAi(observationNote) },
                enabled = !state.isAiAnalyzing,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_analyze_tile"),
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text =
                        if (state.isAiAnalyzing) {
                            stringResource(R.string.btn_analyzing_tile)
                        } else {
                            stringResource(R.string.btn_analyze_tile)
                        },
                )
            }
            if (state.isAiAnalyzing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            state.lastDefectDiagnosis?.let { diag ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().testTag("card_defect_diagnosis"),
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${diag.defectType} (${diag.confidenceLabel})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(text = diag.plainEnglishCause, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = diag.recommendedAdjustment,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FreeExportPanel(
    onShareText: () -> Unit,
    onShareCsv: () -> Unit,
    onShareJson: () -> Unit,
    onOpenImport: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = stringResource(R.string.section_free_exports), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onShareText,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_share_text"),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_share_text), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onShareCsv,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_share_csv"),
                ) {
                    Text(stringResource(R.string.btn_share_csv), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onShareJson,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_share_json"),
                ) {
                    Text(stringResource(R.string.btn_share_json), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onOpenImport,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_import_recipe"),
                ) {
                    Text(stringResource(R.string.btn_import_recipe), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun LineBlendSection(
    state: StudioUiState,
    onSelectPartner: (String) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_line_blend),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.label_pro_feature),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            if (!state.entitlement.isPro) {
                Button(
                    onClick = onOpenPaywall,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_unlock_blend"),
                ) {
                    Text(stringResource(R.string.paywall_title))
                }
            } else {
                Text(text = stringResource(R.string.label_blend_partner), style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    state.recipes
                        .filter { it.id != state.activeRecipe.id }
                        .forEach { partner ->
                            FilterChip(
                                selected = partner.id == state.blendPartnerId,
                                onClick = { onSelectPartner(partner.id) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("chip_blend_${partner.id}"),
                                label = { Text(partner.name, maxLines = 1) },
                            )
                        }
                }
                state.lineBlendSteps.forEach { step ->
                    Text(
                        text =
                            String.format(
                                Locale.US,
                                "#%d (%d/%d) -> SiO₂ %.2f · Al₂O₃ %.2f · %s",
                                step.stepIndex,
                                step.ratioA,
                                step.ratioB,
                                step.umf.siO2,
                                step.umf.al2O3,
                                step.umf.zone.name,
                            ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PdfDossierPanel(
    state: StudioUiState,
    onGeneratePdf: () -> Unit,
    onSharePdf: (String) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.section_pdf_dossier),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.label_pro_feature),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Button(
                onClick = onGeneratePdf,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_export_pdf"),
            ) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_export_pdf))
            }
            state.lastExportedPdfPath?.let { path ->
                Text(
                    text = path,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("txt_exported_pdf_path"),
                )
                OutlinedButton(
                    onClick = { onSharePdf(path) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_share_pdf"),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_share_text))
                }
            }
        }
    }
}

private fun sharePlainText(
    context: android.content.Context,
    subject: String,
    body: String,
) {
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
    runCatching { context.startActivity(Intent.createChooser(intent, subject)) }
}

private fun sharePdfFile(
    context: android.content.Context,
    file: File,
) {
    val uri =
        runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }.getOrNull() ?: return
    val intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    runCatching { context.startActivity(Intent.createChooser(intent, file.name)) }
}
