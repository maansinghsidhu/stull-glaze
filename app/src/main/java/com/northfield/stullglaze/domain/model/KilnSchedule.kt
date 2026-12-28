package com.northfield.stullglaze.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Atmosphere {
    OXIDATION,
    REDUCTION,
    NEUTRAL,
}

@Serializable
data class KilnSegment(
    val stepNumber: Int,
    val rateCelsiusPerHour: Int,
    val targetCelsius: Int,
    val holdMinutes: Int,
)

@Serializable
data class KilnSchedule(
    val id: String,
    val name: String,
    val coneLabel: String,
    val atmosphere: Atmosphere,
    val segments: List<KilnSegment>,
    val notes: String = "",
    val firedAtEpochMs: Long = 0L,
)

@Serializable
data class TestTilePhoto(
    val id: String,
    val recipeId: String,
    val title: String,
    val coneLabel: String,
    val clayBody: String,
    val imageUri: String,
    val defectSummary: String = "",
    val createdAtEpochMs: Long = 0L,
)

data class DefectDiagnosis(
    val defectType: String,
    val confidenceLabel: String,
    val plainEnglishCause: String,
    val targetSiO2Delta: Double,
    val targetAl2O3Delta: Double,
    val recommendedAdjustment: String,
    val isFromCloudAi: Boolean,
)
