package com.northfield.stullglaze.ui.viewmodel

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.stullglaze.BuildConfig
import com.northfield.stullglaze.data.billing.PlayBillingManager
import com.northfield.stullglaze.data.cloud.CloudSyncRepository
import com.northfield.stullglaze.data.cloud.CloudSyncState
import com.northfield.stullglaze.data.cloud.TileDefectAiAdvisor
import com.northfield.stullglaze.data.export.GlazeDossierPdfExporter
import com.northfield.stullglaze.data.export.RecipeExchangeSerializer
import com.northfield.stullglaze.data.local.StudioRepository
import com.northfield.stullglaze.data.local.StullDatabase
import com.northfield.stullglaze.data.prefs.StudioPrefState
import com.northfield.stullglaze.data.prefs.StudioPreferences
import com.northfield.stullglaze.domain.chemistry.DefaultCeramicLibrary
import com.northfield.stullglaze.domain.chemistry.LineBlendGenerator
import com.northfield.stullglaze.domain.chemistry.UmfCalculator
import com.northfield.stullglaze.domain.model.Atmosphere
import com.northfield.stullglaze.domain.model.DefectDiagnosis
import com.northfield.stullglaze.domain.model.EntitlementState
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.KilnSchedule
import com.northfield.stullglaze.domain.model.KilnSegment
import com.northfield.stullglaze.domain.model.LineBlendStep
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.domain.model.RecipeIngredient
import com.northfield.stullglaze.domain.model.TestTilePhoto
import com.northfield.stullglaze.domain.model.UmfResult
import com.northfield.stullglaze.widget.StullGlazeWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class StudioPane {
    FORMULA,
    MATERIALS,
    KILN_TILES,
    BLEND_EXPORT,
}

data class StudioUiState(
    val isLoading: Boolean = true,
    val selectedPane: StudioPane = StudioPane.FORMULA,
    val recipes: List<GlazeRecipe> = emptyList(),
    val activeRecipe: GlazeRecipe = DefaultCeramicLibrary.starterRecipes.first(),
    val materials: List<RawMaterial> = emptyList(),
    val schedules: List<KilnSchedule> = emptyList(),
    val testTiles: List<TestTilePhoto> = emptyList(),
    val umf: UmfResult =
        UmfCalculator.calculate(
            DefaultCeramicLibrary.starterRecipes.first(),
            DefaultCeramicLibrary.materials.associateBy { it.id },
        ),
    val prefs: StudioPrefState = StudioPrefState(),
    val entitlement: EntitlementState = EntitlementState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val blendPartnerId: String = "dolomite_satin_6",
    val lineBlendSteps: List<LineBlendStep> = emptyList(),
    val showVectorsOnCanvas: Boolean = true,
    val showLineBlendOnCanvas: Boolean = false,
    val isAiAnalyzing: Boolean = false,
    val lastDefectDiagnosis: DefectDiagnosis? = null,
    val feedbackBanner: String? = null,
    val lastExportedPdfPath: String? = null,
)

private data class EphemeralUiState(
    val isLoading: Boolean = true,
    val isAiAnalyzing: Boolean = false,
    val lastDefectDiagnosis: DefectDiagnosis? = null,
    val feedbackBanner: String? = null,
    val lastExportedPdfPath: String? = null,
)

class StudioViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : AndroidViewModel(application) {
    private val repository =
        StudioRepository(StullDatabase.getInstance(application).stullDao())
    private val preferences = StudioPreferences(application)
    val billingManager = PlayBillingManager(application)
    private val cloudSyncRepo = CloudSyncRepository(application)
    private val aiAdvisor = TileDefectAiAdvisor(application)
    private val _ephemeral = MutableStateFlow(EphemeralUiState())

    private val selectedPaneFlow =
        savedStateHandle.getStateFlow(KEY_SELECTED_PANE, StudioPane.FORMULA.name)
    private val blendPartnerFlow =
        savedStateHandle.getStateFlow(KEY_BLEND_PARTNER, "dolomite_satin_6")
    private val showVectorsFlow =
        savedStateHandle.getStateFlow(KEY_SHOW_VECTORS, true)

    val uiState: StateFlow<StudioUiState> =
        combine(
            repository.recipesFlow,
            repository.materialsFlow,
            repository.schedulesFlow,
            repository.testTilesFlow,
            preferences.prefsFlow,
            billingManager.state,
            cloudSyncRepo.state,
            selectedPaneFlow,
            blendPartnerFlow,
            showVectorsFlow,
            _ephemeral,
        ) { values -> assembleUiState(values) }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StudioUiState(),
        )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val snap = preferences.getSnapshot()
            if (BuildConfig.DEBUG) {
                billingManager.setDebugProPreview(snap.debugProPreview)
            }
            billingManager.connectAndRefresh()
            cloudSyncRepo.refreshAvailability()
            _ephemeral.update { it.copy(isLoading = false) }
        }
    }

    fun selectPane(pane: StudioPane) {
        savedStateHandle[KEY_SELECTED_PANE] = pane.name
    }

    fun selectRecipe(recipeId: String) {
        viewModelScope.launch { preferences.setActiveRecipeId(recipeId) }
    }

    fun pinRecipeToWidget(recipeId: String) {
        viewModelScope.launch {
            repository.pinRecipe(recipeId)
            preferences.setPinnedWidgetRecipeId(recipeId)
            runCatching { StullGlazeWidget().updateAll(getApplication()) }
            _ephemeral.update { it.copy(feedbackBanner = "Pinned glaze to Studio Home Widget.") }
        }
    }

    fun setBatchGrams(grams: Double) {
        viewModelScope.launch { preferences.setBatchGrams(grams) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferences.setDynamicColor(enabled) }
    }

    fun setUseFahrenheit(enabled: Boolean) {
        viewModelScope.launch { preferences.setUseFahrenheit(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        viewModelScope.launch {
            preferences.setDebugProPreview(enabled)
            billingManager.setDebugProPreview(enabled)
        }
    }

    fun toggleVectorsOnCanvas() {
        savedStateHandle[KEY_SHOW_VECTORS] = !showVectorsFlow.value
    }

    fun updateIngredientPercent(
        materialId: String,
        newPercent: Double,
    ) {
        val current = uiState.value.activeRecipe
        val updatedIngredients =
            current.ingredients.map { ing ->
                if (ing.materialId == materialId) {
                    ing.copy(percent = newPercent.coerceIn(0.0, 200.0))
                } else {
                    ing
                }
            }
        saveActiveRecipeUpdate(current.copy(ingredients = updatedIngredients))
    }

    fun addOrSwapIngredient(
        replaceMaterialId: String?,
        newMaterial: RawMaterial,
        percent: Double,
        isAdditive: Boolean,
    ) {
        val current = uiState.value.activeRecipe
        val mutable = current.ingredients.toMutableList()
        val replaceIdx = replaceMaterialId?.let { rid -> mutable.indexOfFirst { it.materialId == rid } } ?: -1
        if (replaceIdx >= 0) {
            mutable[replaceIdx] =
                RecipeIngredient(newMaterial.id, newMaterial.name, percent.coerceIn(0.1, 200.0), isAdditive)
        } else {
            val existingIdx = mutable.indexOfFirst { it.materialId == newMaterial.id }
            if (existingIdx >= 0) {
                val old = mutable[existingIdx]
                mutable[existingIdx] = old.copy(percent = (old.percent + percent).coerceIn(0.1, 200.0))
            } else {
                mutable.add(RecipeIngredient(newMaterial.id, newMaterial.name, percent.coerceIn(0.1, 200.0), isAdditive))
            }
        }
        saveActiveRecipeUpdate(current.copy(ingredients = mutable))
    }

    fun removeIngredient(materialId: String) {
        val current = uiState.value.activeRecipe
        if (current.ingredients.size <= 1) {
            _ephemeral.update { it.copy(feedbackBanner = "Keep at least one material in the glaze formula.") }
            return
        }
        saveActiveRecipeUpdate(current.copy(ingredients = current.ingredients.filterNot { it.materialId == materialId }))
    }

    fun createNewRecipe(
        name: String,
        targetCone: String,
        atmosphere: Atmosphere,
    ) {
        viewModelScope.launch {
            val id = "recipe_${UUID.randomUUID().toString().take(8)}"
            val newRecipe =
                GlazeRecipe(
                    id = id,
                    name = name.trim().ifBlank { "Studio Test Glaze" },
                    targetCone = targetCone.trim().ifBlank { "6" },
                    atmosphere = atmosphere,
                    ingredients =
                        listOf(
                            RecipeIngredient("custer_feldspar", "Custer Feldspar", 40.0),
                            RecipeIngredient("silica_325", "Silica (325 Mesh Flint)", 28.0),
                            RecipeIngredient("whiting", "Whiting (Calcium Carbonate)", 18.0),
                            RecipeIngredient("epk_kaolin", "EPK Kaolin", 14.0),
                        ),
                    notes = "Custom test formula created in studio.",
                    updatedAtEpochMs = System.currentTimeMillis(),
                )
            repository.saveRecipe(newRecipe)
            preferences.setActiveRecipeId(id)
            _ephemeral.update { it.copy(feedbackBanner = "Created ${newRecipe.name}.") }
        }
    }

    fun saveMaterial(material: RawMaterial) {
        viewModelScope.launch {
            repository.saveMaterial(material)
            val active = uiState.value.activeRecipe
            if (active.ingredients.any { it.materialId == material.id }) {
                val synced =
                    active.copy(
                        ingredients =
                            active.ingredients.map { ing ->
                                if (ing.materialId == material.id) ing.copy(materialName = material.name) else ing
                            },
                    )
                repository.saveRecipe(synced)
            }
            _ephemeral.update { it.copy(feedbackBanner = "Saved oxide profile for ${material.name}.") }
        }
    }

    fun saveKilnSchedule(
        name: String,
        coneLabel: String,
        atmosphere: Atmosphere,
        segments: List<KilnSegment>,
        notes: String,
    ) {
        viewModelScope.launch {
            val schedule =
                KilnSchedule(
                    id = "kiln_${UUID.randomUUID().toString().take(8)}",
                    name = name.trim().ifBlank { "Studio Firing Cone $coneLabel" },
                    coneLabel = coneLabel.trim().ifBlank { "6" },
                    atmosphere = atmosphere,
                    segments = segments,
                    notes = notes.trim(),
                    firedAtEpochMs = System.currentTimeMillis(),
                )
            repository.saveSchedule(schedule)
            _ephemeral.update { it.copy(feedbackBanner = "Logged ${schedule.name} (Cone ${schedule.coneLabel}).") }
        }
    }

    fun addTestTilePhoto(
        title: String,
        clayBody: String,
        imageUri: String,
    ) {
        val active = uiState.value.activeRecipe
        viewModelScope.launch {
            val tile =
                TestTilePhoto(
                    id = "tile_${UUID.randomUUID().toString().take(8)}",
                    recipeId = active.id,
                    title = title.trim().ifBlank { "${active.name} Tile" },
                    coneLabel = active.targetCone,
                    clayBody = clayBody.trim().ifBlank { "B-Mix / Stoneware" },
                    imageUri = imageUri,
                    defectSummary = uiState.value.umf.zone.name,
                    createdAtEpochMs = System.currentTimeMillis(),
                )
            repository.saveTestTile(tile)
            _ephemeral.update { it.copy(feedbackBanner = "Added test tile photo to strip.") }
        }
    }

    fun deleteTestTile(id: String) {
        viewModelScope.launch { repository.deleteTestTile(id) }
    }

    fun runDefectDiagnosis(
        observationNote: String,
        imageUri: Uri?,
    ) {
        val state = uiState.value
        if (!state.entitlement.isPro) {
            _ephemeral.update { it.copy(feedbackBanner = "Unlock Studio Pro to run Gemini 2.5 Flash defect inspection.") }
            return
        }
        viewModelScope.launch {
            _ephemeral.update { it.copy(isAiAnalyzing = true) }
            val result = aiAdvisor.analyzeTile(state.activeRecipe, state.umf, observationNote, imageUri)
            repository.logAiDiagnosis(state.activeRecipe.id, result)
            _ephemeral.update { it.copy(isAiAnalyzing = false, lastDefectDiagnosis = result) }
        }
    }

    fun selectBlendPartner(recipeId: String) {
        savedStateHandle[KEY_BLEND_PARTNER] = recipeId
    }

    fun importSharedRecipeText(rawText: String) {
        viewModelScope.launch {
            val result = RecipeExchangeSerializer.importFromText(rawText, uiState.value.materials)
            result.onSuccess { imported ->
                repository.saveRecipe(imported)
                preferences.setActiveRecipeId(imported.id)
                _ephemeral.update {
                    it.copy(feedbackBanner = "Imported ${imported.name} (${imported.ingredients.size} materials).")
                }
            }.onFailure { err ->
                _ephemeral.update { it.copy(feedbackBanner = err.message ?: "Could not parse shared glaze recipe.") }
            }
        }
    }

    fun exportStudioDossierPdf(): File? {
        val state = uiState.value
        if (!state.entitlement.isPro) {
            _ephemeral.update { it.copy(feedbackBanner = "PDF Dossier Binder is a Studio Pro feature.") }
            return null
        }
        val schedule =
            state.schedules.firstOrNull { it.coneLabel == state.activeRecipe.targetCone }
                ?: state.schedules.firstOrNull()
        val file =
            GlazeDossierPdfExporter.exportToCachePdf(
                context = getApplication(),
                recipe = state.activeRecipe,
                umf = state.umf,
                batchGrams = state.prefs.batchGrams,
                schedule = schedule,
                useFahrenheit = state.prefs.useFahrenheit,
            )
        _ephemeral.update {
            it.copy(lastExportedPdfPath = file.absolutePath, feedbackBanner = "Exported PDF dossier: ${file.name}")
        }
        return file
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch { cloudSyncRepo.signInWithGoogle(activity) }
    }

    fun signOutGoogle() {
        cloudSyncRepo.signOut()
    }

    fun syncCloudBinder() {
        val state = uiState.value
        if (!state.entitlement.isPro) {
            _ephemeral.update { it.copy(feedbackBanner = "Cloud Sync is included in Studio Pro.") }
            return
        }
        viewModelScope.launch {
            val snap = repository.getSnapshot()
            cloudSyncRepo.syncUpAndDown(snap.recipes, snap.materials)
                .onSuccess { (remoteRecipes, remoteMaterials) ->
                    repository.mergeRemoteRecipesAndMaterials(remoteRecipes, remoteMaterials)
                }
        }
    }

    fun clearFeedback() {
        _ephemeral.update { it.copy(feedbackBanner = null) }
        billingManager.clearStatusMessage()
    }

    private fun saveActiveRecipeUpdate(updated: GlazeRecipe) {
        viewModelScope.launch {
            repository.saveRecipe(updated)
            if (updated.isPinned) {
                runCatching { StullGlazeWidget().updateAll(getApplication()) }
            }
        }
    }

    companion object {
        private const val KEY_SELECTED_PANE = "selected_pane"
        private const val KEY_BLEND_PARTNER = "blend_partner_id"
        private const val KEY_SHOW_VECTORS = "show_vectors"
    }
}

private fun assembleUiState(values: Array<out Any?>): StudioUiState {
    @Suppress("UNCHECKED_CAST")
    val recipes = values[0] as List<GlazeRecipe>

    @Suppress("UNCHECKED_CAST")
    val materials = values[1] as List<RawMaterial>

    @Suppress("UNCHECKED_CAST")
    val schedules = values[2] as List<KilnSchedule>

    @Suppress("UNCHECKED_CAST")
    val tiles = values[3] as List<TestTilePhoto>
    val prefs = values[4] as StudioPrefState
    val entitlement = values[5] as EntitlementState
    val cloudSync = values[6] as CloudSyncState
    val paneName = values[7] as String
    val blendPartnerId = values[8] as String
    val showVectors = values[9] as Boolean
    val eph = values[10] as EphemeralUiState

    val effectiveMaterials = materials.ifEmpty { DefaultCeramicLibrary.materials }
    val matsMap = effectiveMaterials.associateBy { it.id }
    val effectiveRecipes = recipes.ifEmpty { DefaultCeramicLibrary.starterRecipes }
    val active =
        effectiveRecipes.firstOrNull { it.id == prefs.activeRecipeId }
            ?: effectiveRecipes.first()
    val umf = UmfCalculator.calculate(active, matsMap, includeVectors = true)
    val partner =
        effectiveRecipes.firstOrNull { it.id == blendPartnerId && it.id != active.id }
            ?: effectiveRecipes.firstOrNull { it.id != active.id }
            ?: active
    val blendSteps = LineBlendGenerator.generate(active, partner, steps = 5, materialsById = matsMap)
    val pane = runCatching { StudioPane.valueOf(paneName) }.getOrDefault(StudioPane.FORMULA)

    return StudioUiState(
        isLoading = eph.isLoading,
        selectedPane = pane,
        recipes = effectiveRecipes,
        activeRecipe = active,
        materials = effectiveMaterials,
        schedules = schedules.ifEmpty { DefaultCeramicLibrary.starterKilnSchedules },
        testTiles = tiles,
        umf = umf,
        prefs = prefs,
        entitlement = entitlement,
        cloudSync = cloudSync,
        blendPartnerId = partner.id,
        lineBlendSteps = blendSteps,
        showVectorsOnCanvas = showVectors,
        showLineBlendOnCanvas = pane == StudioPane.BLEND_EXPORT,
        isAiAnalyzing = eph.isAiAnalyzing,
        lastDefectDiagnosis = eph.lastDefectDiagnosis,
        feedbackBanner = eph.feedbackBanner,
        lastExportedPdfPath = eph.lastExportedPdfPath,
    )
}
