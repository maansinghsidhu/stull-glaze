package com.northfield.stullglaze.domain.model

import kotlinx.serialization.Serializable

enum class StullZone {
    MATTE,
    SATIN,
    GLOSS,
    UNDERFIRED,
    CRAZE_RISK,
}

@Serializable
data class RecipeIngredient(
    val materialId: String,
    val materialName: String,
    val percent: Double,
    val isColorantAdditive: Boolean = false,
)

@Serializable
data class GlazeRecipe(
    val id: String,
    val name: String,
    val targetCone: String,
    val atmosphere: Atmosphere,
    val ingredients: List<RecipeIngredient>,
    val notes: String = "",
    val updatedAtEpochMs: Long = 0L,
    val isPinned: Boolean = false,
)

data class IngredientVector(
    val materialId: String,
    val label: String,
    val deltaAl2O3: Double,
    val deltaSiO2: Double,
    val targetAl2O3: Double,
    val targetSiO2: Double,
)

data class UmfResult(
    val oxideMoles: Map<Oxide, Double>,
    val siO2: Double,
    val al2O3: Double,
    val b2O3: Double,
    val siAlRatio: Double,
    val r2oTotal: Double,
    val roTotal: Double,
    val fluxTotalMoles: Double,
    val kNaORatio: Double,
    val coeLinear: Double,
    val predictedLoiPercent: Double,
    val costPerKgUsd: Double,
    val baseBatchTotalPercent: Double,
    val zone: StullZone,
    val crazingRisk: Boolean,
    val vectors: List<IngredientVector> = emptyList(),
)
