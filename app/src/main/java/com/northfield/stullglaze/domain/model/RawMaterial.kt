package com.northfield.stullglaze.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class MaterialCategory {
    FELDSPAR,
    FRIT,
    SILICA_CLAY,
    ALKALINE_EARTH,
    COLORANT_OPACIFIER,
}

@Serializable
data class RawMaterial(
    val id: String,
    val name: String,
    val category: MaterialCategory,
    val oxidePercents: Map<Oxide, Double>,
    val loiPercent: Double,
    val costPerKgUsd: Double = 3.50,
    val isCustom: Boolean = false,
    val notes: String = "",
)
