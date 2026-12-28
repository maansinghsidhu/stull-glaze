package com.northfield.stullglaze.domain.chemistry

import kotlin.math.roundToInt

data class OrtonConeSpec(
    val coneLabel: String,
    val slow60CphCelsius: Int,
    val medium150CphCelsius: Int,
    val category: String,
)

object OrtonConeTable {
    val cones: List<OrtonConeSpec> =
        listOf(
            OrtonConeSpec("08", 945, 955, "Low-Fire Bisque"),
            OrtonConeSpec("06", 999, 1013, "Standard Bisque"),
            OrtonConeSpec("04", 1060, 1077, "Earthenware"),
            OrtonConeSpec("02", 1101, 1120, "Low Mid-Fire"),
            OrtonConeSpec("4", 1162, 1186, "Mid-Fire Early"),
            OrtonConeSpec("5", 1186, 1207, "Mid-Fire Soft"),
            OrtonConeSpec("6", 1201, 1222, "Mid-Fire Stoneware"),
            OrtonConeSpec("8", 1249, 1263, "High Mid-Fire"),
            OrtonConeSpec("9", 1260, 1280, "Stoneware"),
            OrtonConeSpec("10", 1285, 1305, "High-Fire Porcelain"),
        )

    fun findByLabel(label: String): OrtonConeSpec =
        cones.firstOrNull { it.coneLabel.equals(label.trim(), ignoreCase = true) } ?: cones[6]

    fun celsiusToFahrenheit(celsius: Int): Int = ((celsius * 9.0 / 5.0) + 32.0).roundToInt()

    fun formatTemperature(
        celsius: Int,
        useFahrenheit: Boolean,
    ): String =
        if (useFahrenheit) {
            "${celsiusToFahrenheit(celsius)}°F"
        } else {
            "${celsius}°C"
        }

    fun formatRampRate(
        celsiusPerHour: Int,
        useFahrenheit: Boolean,
    ): String =
        if (useFahrenheit) {
            "${(celsiusPerHour * 9.0 / 5.0).roundToInt()}°F/hr"
        } else {
            "${celsiusPerHour}°C/hr"
        }
}
