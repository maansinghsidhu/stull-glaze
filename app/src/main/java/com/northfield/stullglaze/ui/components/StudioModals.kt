package com.northfield.stullglaze.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.stullglaze.BuildConfig
import com.northfield.stullglaze.R
import com.northfield.stullglaze.data.cloud.CloudSyncState
import com.northfield.stullglaze.domain.model.Atmosphere
import com.northfield.stullglaze.domain.model.EntitlementState
import com.northfield.stullglaze.domain.model.KilnSegment
import com.northfield.stullglaze.domain.model.MaterialCategory
import com.northfield.stullglaze.domain.model.Oxide
import com.northfield.stullglaze.domain.model.RawMaterial
import java.util.UUID

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun NewRecipeDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, cone: String, atmosphere: Atmosphere) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var cone by rememberSaveable { mutableStateOf("6") }
    var atmosphereName by rememberSaveable { mutableStateOf(Atmosphere.OXIDATION.name) }
    val atmosphere = runCatching { Atmosphere.valueOf(atmosphereName) }.getOrDefault(Atmosphere.OXIDATION)

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(text = stringResource(R.string.dialog_new_recipe_title)) },
        text = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.label_recipe_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_new_recipe_name"),
                )
                OutlinedTextField(
                    value = cone,
                    onValueChange = { cone = it },
                    label = { Text(stringResource(R.string.label_target_cone)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("input_new_recipe_cone"),
                )
                Text(
                    text = stringResource(R.string.label_atmosphere),
                    style = MaterialTheme.typography.labelLarge,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Atmosphere.entries.forEach { atm ->
                        FilterChip(
                            selected = atmosphere == atm,
                            onClick = { atmosphereName = atm.name },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("chip_new_atm_${atm.name}"),
                            label = {
                                Text(
                                    text = atmosphereLabel(atm),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, cone, atmosphere) },
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_confirm_new_recipe"),
            ) {
                Text(stringResource(R.string.btn_create))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_cancel_new_recipe"),
            ) {
                Text(stringResource(R.string.btn_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun MaterialPickerSheet(
    materials: List<RawMaterial>,
    replacingMaterialName: String?,
    onDismiss: () -> Unit,
    onSelectMaterial: (RawMaterial, Double) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var percentText by rememberSaveable { mutableStateOf("10.0") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filtered =
        if (query.isBlank()) {
            materials
        } else {
            materials.filter { it.name.contains(query.trim(), ignoreCase = true) }
        }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text =
                    replacingMaterialName?.let {
                        "${stringResource(R.string.btn_swap_material)}: $it"
                    } ?: stringResource(R.string.btn_add_ingredient),
                style = MaterialTheme.typography.headlineSmall,
            )
            OutlinedTextField(
                value = percentText,
                onValueChange = { percentText = it },
                label = { Text(stringResource(R.string.section_recipe_ingredients)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_picker_percent"),
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.hint_search_materials)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_picker_search"),
            )
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filtered.forEach { mat ->
                    val pct = percentText.toDoubleOrNull()?.coerceIn(0.1, 200.0) ?: 10.0
                    Surface(
                        onClick = { onSelectMaterial(mat, pct) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("pick_mat_${mat.id}"),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = mat.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = formatOxideSummary(mat),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun MaterialOxideEditorSheet(
    initial: RawMaterial?,
    onDismiss: () -> Unit,
    onSave: (RawMaterial) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val matKey = initial?.id ?: "new"
    var name by rememberSaveable(matKey) { mutableStateOf(initial?.name ?: "") }
    var siO2 by rememberSaveable(matKey) {
        mutableStateOf((initial?.oxidePercents?.get(Oxide.SIO2) ?: 50.0).toString())
    }
    var al2O3 by rememberSaveable(matKey) {
        mutableStateOf((initial?.oxidePercents?.get(Oxide.AL2O3) ?: 20.0).toString())
    }
    var caO by rememberSaveable(matKey) {
        mutableStateOf((initial?.oxidePercents?.get(Oxide.CAO) ?: 5.0).toString())
    }
    var k2O by rememberSaveable(matKey) {
        mutableStateOf((initial?.oxidePercents?.get(Oxide.K2O) ?: 4.0).toString())
    }
    var na2O by rememberSaveable(matKey) {
        mutableStateOf((initial?.oxidePercents?.get(Oxide.NA2O) ?: 4.0).toString())
    }
    var mgO by rememberSaveable(matKey) {
        mutableStateOf((initial?.oxidePercents?.get(Oxide.MGO) ?: 0.0).toString())
    }
    var b2O3 by rememberSaveable(matKey) {
        mutableStateOf((initial?.oxidePercents?.get(Oxide.B2O3) ?: 0.0).toString())
    }
    var loi by rememberSaveable(matKey) {
        mutableStateOf((initial?.loiPercent ?: 2.0).toString())
    }
    var cost by rememberSaveable(matKey) {
        mutableStateOf((initial?.costPerKgUsd ?: 4.0).toString())
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_edit_material_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.label_material_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_mat_name"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OxideNumberField("SiO₂ %", siO2, { siO2 = it }, Modifier.weight(1f).testTag("input_mat_sio2"))
                OxideNumberField("Al₂O₃ %", al2O3, { al2O3 = it }, Modifier.weight(1f).testTag("input_mat_al2o3"))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OxideNumberField("CaO %", caO, { caO = it }, Modifier.weight(1f).testTag("input_mat_cao"))
                OxideNumberField("MgO %", mgO, { mgO = it }, Modifier.weight(1f).testTag("input_mat_mgo"))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OxideNumberField("K₂O %", k2O, { k2O = it }, Modifier.weight(1f).testTag("input_mat_k2o"))
                OxideNumberField("Na₂O %", na2O, { na2O = it }, Modifier.weight(1f).testTag("input_mat_na2o"))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OxideNumberField("B₂O₃ %", b2O3, { b2O3 = it }, Modifier.weight(1f).testTag("input_mat_b2o3"))
                OxideNumberField(
                    stringResource(R.string.label_loi_percent),
                    loi,
                    { loi = it },
                    Modifier.weight(1f).testTag("input_mat_loi"),
                )
            }
            OxideNumberField(
                stringResource(R.string.label_cost_per_kg),
                cost,
                { cost = it },
                Modifier.fillMaxWidth().testTag("input_mat_cost"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_cancel_material"),
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
                Button(
                    onClick = {
                        val updatedMap = buildMap {
                            putPositive(Oxide.SIO2, siO2)
                            putPositive(Oxide.AL2O3, al2O3)
                            putPositive(Oxide.CAO, caO)
                            putPositive(Oxide.K2O, k2O)
                            putPositive(Oxide.NA2O, na2O)
                            putPositive(Oxide.MGO, mgO)
                            putPositive(Oxide.B2O3, b2O3)
                        }
                        val preserved = initial?.oxidePercents.orEmpty().toMutableMap()
                        listOf(Oxide.SIO2, Oxide.AL2O3, Oxide.CAO, Oxide.K2O, Oxide.NA2O, Oxide.MGO, Oxide.B2O3)
                            .forEach { ox ->
                                val v = updatedMap[ox]
                                if (v != null) preserved[ox] = v else preserved.remove(ox)
                            }
                        val saved =
                            RawMaterial(
                                id = initial?.id ?: "custom_${UUID.randomUUID().toString().take(8)}",
                                name = name.trim().ifBlank { "Local Studio Feldspar" },
                                category = initial?.category ?: MaterialCategory.FELDSPAR,
                                oxidePercents = preserved,
                                loiPercent = loi.toDoubleOrNull()?.coerceIn(0.0, 99.0) ?: 0.0,
                                costPerKgUsd = cost.toDoubleOrNull()?.coerceIn(0.1, 500.0) ?: 3.50,
                                isCustom = initial?.isCustom ?: true,
                                notes = initial?.notes ?: "Custom local supplier oxide analysis.",
                            )
                        onSave(saved)
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_save_material"),
                ) {
                    Text(stringResource(R.string.btn_save))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun KilnScheduleEditorSheet(
    onDismiss: () -> Unit,
    onSave: (name: String, cone: String, atmosphere: Atmosphere, segments: List<KilnSegment>, notes: String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable { mutableStateOf("") }
    var cone by rememberSaveable { mutableStateOf("6") }
    var atmosphereName by rememberSaveable { mutableStateOf(Atmosphere.OXIDATION.name) }
    val atmosphere = runCatching { Atmosphere.valueOf(atmosphereName) }.getOrDefault(Atmosphere.OXIDATION)
    var rampRate by rememberSaveable { mutableStateOf("60") }
    var peakTemp by rememberSaveable { mutableStateOf("1222") }
    var holdMin by rememberSaveable { mutableStateOf("15") }
    var notes by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_kiln_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.label_schedule_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_kiln_name"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cone,
                    onValueChange = { cone = it },
                    label = { Text(stringResource(R.string.label_target_cone)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("input_kiln_cone"),
                )
                OxideNumberField(
                    stringResource(R.string.label_peak_temp),
                    peakTemp,
                    { peakTemp = it },
                    Modifier.weight(1f).testTag("input_kiln_temp"),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OxideNumberField(
                    stringResource(R.string.label_ramp_rate),
                    rampRate,
                    { rampRate = it },
                    Modifier.weight(1f).testTag("input_kiln_rate"),
                )
                OxideNumberField(
                    stringResource(R.string.label_hold_minutes),
                    holdMin,
                    { holdMin = it },
                    Modifier.weight(1f).testTag("input_kiln_hold"),
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Atmosphere.entries.forEach { atm ->
                    FilterChip(
                        selected = atmosphere == atm,
                        onClick = { atmosphereName = atm.name },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("chip_kiln_atm_${atm.name}"),
                        label = { Text(atmosphereLabel(atm)) },
                    )
                }
            }
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(stringResource(R.string.label_kiln_notes)) },
                modifier = Modifier.fillMaxWidth().testTag("input_kiln_notes"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_cancel_kiln"),
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
                Button(
                    onClick = {
                        val peak = peakTemp.toIntOrNull()?.coerceIn(700, 1400) ?: 1222
                        val rate = rampRate.toIntOrNull()?.coerceIn(15, 300) ?: 60
                        val hold = holdMin.toIntOrNull()?.coerceIn(0, 180) ?: 15
                        val segments =
                            listOf(
                                KilnSegment(1, 110, 120, 10),
                                KilnSegment(2, 150, (peak - 120).coerceAtLeast(600), 0),
                                KilnSegment(3, rate, peak, hold),
                            )
                        onSave(name, cone, atmosphere, segments, notes)
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_save_kiln"),
                ) {
                    Text(stringResource(R.string.btn_save))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ImportRecipeSheet(
    onDismiss: () -> Unit,
    onImport: (String) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var rawText by rememberSaveable { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.sheet_import_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                placeholder = { Text(stringResource(R.string.hint_paste_recipe)) },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth().testTag("input_import_recipe"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_cancel_import"),
                ) {
                    Text(stringResource(R.string.btn_cancel))
                }
                Button(
                    onClick = { onImport(rawText) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_confirm_import"),
                ) {
                    Text(stringResource(R.string.btn_parse_import))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun PaywallModal(
    entitlement: EntitlementState,
    onDismiss: () -> Unit,
    onPurchaseProduct: (String) -> Unit,
    onRestorePurchases: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("• ${stringResource(R.string.paywall_feat_ai)}", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${stringResource(R.string.paywall_feat_sync)}", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${stringResource(R.string.paywall_feat_pdf)}", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${stringResource(R.string.paywall_feat_blend)}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            entitlement.products.forEach { product ->
                Surface(
                    onClick = { onPurchaseProduct(product.productId) },
                    shape = RoundedCornerShape(12.dp),
                    color =
                        if (product.isBestValue) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("btn_buy_${product.productId}"),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = product.fallbackTitle,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (product.isBestValue) {
                                Text(
                                    text = stringResource(R.string.label_best_value),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                        Text(
                            text = product.formattedPrice,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.btn_restore_purchases))
                }
                TextButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_paywall_privacy"),
                ) {
                    Text(stringResource(R.string.btn_privacy_policy))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SettingsAndSyncSheet(
    useFahrenheit: Boolean,
    dynamicColor: Boolean,
    debugProPreview: Boolean,
    cloudSync: CloudSyncState,
    onToggleFahrenheit: (Boolean) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onGoogleSignIn: () -> Unit,
    onGoogleSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { testTagsAsResourceId = true },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
            )

            SettingSwitchRow(
                label = stringResource(R.string.setting_temp_unit),
                checked = useFahrenheit,
                onCheckedChange = onToggleFahrenheit,
                tag = "switch_fahrenheit",
            )
            SettingSwitchRow(
                label = stringResource(R.string.setting_dynamic_color),
                checked = dynamicColor,
                onCheckedChange = onToggleDynamicColor,
                tag = "switch_dynamic_color",
            )
            if (BuildConfig.DEBUG) {
                SettingSwitchRow(
                    label = stringResource(R.string.setting_debug_pro),
                    checked = debugProPreview,
                    onCheckedChange = onToggleDebugPro,
                    tag = "switch_debug_pro",
                )
            }

            HorizontalDivider()
            Text(
                text = stringResource(R.string.section_cloud_sync),
                style = MaterialTheme.typography.titleMedium,
            )
            if (cloudSync.signedInUid != null) {
                Text(
                    text = cloudSync.userEmail ?: cloudSync.signedInUid,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSyncNow,
                        enabled = !cloudSync.isSyncing,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_sync_now"),
                    ) {
                        Text(stringResource(R.string.btn_sync_now))
                    }
                    OutlinedButton(
                        onClick = onGoogleSignOut,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("btn_google_signout"),
                    ) {
                        Text(stringResource(R.string.btn_google_signout))
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onGoogleSignIn,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_google_signin"),
                ) {
                    Text(stringResource(R.string.btn_google_signin))
                }
            }
            cloudSync.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                        runCatching { context.startActivity(intent) }
                    },
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_settings_privacy"),
                ) {
                    Text(stringResource(R.string.btn_privacy_policy))
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_close_settings"),
                ) {
                    Text(stringResource(R.string.btn_close))
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ChemistryGlossaryDialog(
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.semantics { testTagsAsResourceId = true },
        title = { Text(stringResource(R.string.glossary_title)) },
        text = {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .semantics { testTagsAsResourceId = true },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(R.string.glossary_umf), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.glossary_sial), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.glossary_coe), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.glossary_cone), style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .semantics { testTagsAsResourceId = true }
                        .testTag("btn_close_glossary"),
            ) {
                Text(stringResource(R.string.btn_close))
            }
        },
    )
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}

@Composable
private fun OxideNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier,
    )
}

@Composable
fun atmosphereLabel(atmosphere: Atmosphere): String =
    when (atmosphere) {
        Atmosphere.OXIDATION -> stringResource(R.string.atmosphere_oxidation)
        Atmosphere.REDUCTION -> stringResource(R.string.atmosphere_reduction)
        Atmosphere.NEUTRAL -> stringResource(R.string.atmosphere_neutral)
    }

fun formatOxideSummary(mat: RawMaterial): String =
    mat.oxidePercents.entries
        .sortedByDescending { it.value }
        .take(4)
        .joinToString(" · ") { (ox, pct) -> "${ox.displayFormula} ${pct.toInt()}%" }

private fun MutableMap<Oxide, Double>.putPositive(
    oxide: Oxide,
    raw: String,
) {
    val parsed = raw.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
    if (parsed > 0.0) {
        put(oxide, parsed)
    }
}
