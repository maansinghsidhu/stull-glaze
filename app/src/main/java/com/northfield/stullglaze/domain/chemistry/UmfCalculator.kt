package com.northfield.stullglaze.domain.chemistry

import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.IngredientVector
import com.northfield.stullglaze.domain.model.Oxide
import com.northfield.stullglaze.domain.model.OxideGroup
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.domain.model.RecipeIngredient
import com.northfield.stullglaze.domain.model.StullZone
import com.northfield.stullglaze.domain.model.UmfResult

object UmfCalculator {
    private val vectorMaterialDefs =
        listOf(
            "silica_325" to "+5% Silica",
            "epk_kaolin" to "+5% EPK",
            "custer_feldspar" to "+5% Feldspar",
            "whiting" to "+5% Whiting",
        )

    fun calculate(
        recipe: GlazeRecipe,
        materialsById: Map<String, RawMaterial>,
        includeVectors: Boolean = true,
    ): UmfResult = calculateFromIngredients(recipe.ingredients, materialsById, includeVectors)

    fun calculateFromIngredients(
        ingredients: List<RecipeIngredient>,
        materialsById: Map<String, RawMaterial>,
        includeVectors: Boolean = true,
    ): UmfResult {
        if (ingredients.isEmpty()) {
            return emptyUmf()
        }

        val oxideGrams = EnumMapCompat.createOxideMap()
        var totalBatchWeight = 0.0
        var baseBatchWeight = 0.0
        var weightedLoi = 0.0
        var totalCost = 0.0

        for (ingredient in ingredients) {
            val weight = ingredient.percent.coerceAtLeast(0.0)
            if (weight <= 0.0) continue
            val material = materialsById[ingredient.materialId] ?: continue
            totalBatchWeight += weight
            if (!ingredient.isColorantAdditive) {
                baseBatchWeight += weight
            }
            weightedLoi += weight * (material.loiPercent / 100.0)
            totalCost += (weight / 1000.0) * material.costPerKgUsd

            for ((oxide, pct) in material.oxidePercents) {
                if (pct > 0.0) {
                    oxideGrams[oxide] = (oxideGrams[oxide] ?: 0.0) + weight * (pct / 100.0)
                }
            }
        }

        if (totalBatchWeight <= 0.0) {
            return emptyUmf()
        }

        val rawMoles = EnumMapCompat.createOxideMap()
        var totalMoles = 0.0
        var fluxMoles = 0.0

        for (oxide in Oxide.entries) {
            val grams = oxideGrams[oxide] ?: 0.0
            if (grams > 0.0) {
                val moles = grams / oxide.molecularWeight
                rawMoles[oxide] = moles
                totalMoles += moles
                if (oxide.group == OxideGroup.FLUX_R2O || oxide.group == OxideGroup.FLUX_RO) {
                    fluxMoles += moles
                }
            }
        }

        val normFactor = if (fluxMoles > 1e-9) 1.0 / fluxMoles else 1.0
        val umfMoles = mutableMapOf<Oxide, Double>()
        for ((oxide, moles) in rawMoles) {
            umfMoles[oxide] = moles * normFactor
        }

        val siO2 = umfMoles[Oxide.SIO2] ?: 0.0
        val al2O3 = umfMoles[Oxide.AL2O3] ?: 0.0
        val b2O3 = umfMoles[Oxide.B2O3] ?: 0.0
        val siAlRatio = if (al2O3 > 1e-6) siO2 / al2O3 else 0.0

        val r2oTotal =
            Oxide.entries
                .filter { it.group == OxideGroup.FLUX_R2O }
                .sumOf { umfMoles[it] ?: 0.0 }
        val roTotal =
            Oxide.entries
                .filter { it.group == OxideGroup.FLUX_RO }
                .sumOf { umfMoles[it] ?: 0.0 }
        val kNaO = (umfMoles[Oxide.K2O] ?: 0.0) + (umfMoles[Oxide.NA2O] ?: 0.0)
        val kNaORatio = if (fluxMoles > 1e-9) kNaO else 0.0

        val coeX10e7 =
            if (totalMoles > 1e-9) {
                rawMoles.entries.sumOf { (oxide, moles) ->
                    (moles / totalMoles) * oxide.appenCoeFactor
                }
            } else {
                0.0
            }
        val coeLinear = (coeX10e7 / 10.0).coerceIn(2.0, 14.0)

        val crazingRisk = coeLinear > 7.2 || (siAlRatio > 10.8 && kNaORatio > 0.35)
        val zone = classifyStullZone(siO2 = siO2, al2O3 = al2O3, crazingRisk = crazingRisk)

        val predictedLoiPercent = (weightedLoi / totalBatchWeight) * 100.0
        val costPerKgUsd = (totalCost / totalBatchWeight) * 1000.0

        val vectors =
            if (includeVectors) {
                computeIngredientVectors(
                    baseIngredients = ingredients,
                    baseSiO2 = siO2,
                    baseAl2O3 = al2O3,
                    materialsById = materialsById,
                )
            } else {
                emptyList()
            }

        return UmfResult(
            oxideMoles = umfMoles,
            siO2 = siO2,
            al2O3 = al2O3,
            b2O3 = b2O3,
            siAlRatio = siAlRatio,
            r2oTotal = r2oTotal,
            roTotal = roTotal,
            fluxTotalMoles = fluxMoles,
            kNaORatio = kNaORatio,
            coeLinear = coeLinear,
            predictedLoiPercent = predictedLoiPercent,
            costPerKgUsd = costPerKgUsd,
            baseBatchTotalPercent = baseBatchWeight,
            zone = zone,
            crazingRisk = crazingRisk,
            vectors = vectors,
        )
    }

    fun classifyStullZone(
        siO2: Double,
        al2O3: Double,
        crazingRisk: Boolean,
    ): StullZone {
        if (siO2 <= 0.0 || al2O3 <= 0.0) return StullZone.UNDERFIRED
        if (siO2 < 1.35 || al2O3 > 0.88 || (al2O3 > 0.72 && siO2 < 2.8)) {
            return StullZone.UNDERFIRED
        }
        val ratio = siO2 / al2O3
        return when {
            crazingRisk && ratio >= 7.0 -> StullZone.CRAZE_RISK
            ratio < 5.2 -> StullZone.MATTE
            ratio < 7.4 -> StullZone.SATIN
            else -> StullZone.GLOSS
        }
    }

    fun scaleBatchGrams(
        ingredients: List<RecipeIngredient>,
        targetBaseGrams: Double,
    ): Map<String, Double> {
        val baseTotal =
            ingredients
                .filter { !it.isColorantAdditive }
                .sumOf { it.percent.coerceAtLeast(0.0) }
        val divisor = if (baseTotal > 1e-6) baseTotal else 100.0
        return ingredients.associate { ing ->
            ing.materialId to ((ing.percent.coerceAtLeast(0.0) / divisor) * targetBaseGrams)
        }
    }

    private fun computeIngredientVectors(
        baseIngredients: List<RecipeIngredient>,
        baseSiO2: Double,
        baseAl2O3: Double,
        materialsById: Map<String, RawMaterial>,
    ): List<IngredientVector> {
        return vectorMaterialDefs.mapNotNull { (matId, label) ->
            val mat = materialsById[matId] ?: return@mapNotNull null
            val nudged = baseIngredients.toMutableList()
            val idx = nudged.indexOfFirst { it.materialId == matId }
            if (idx >= 0) {
                val existing = nudged[idx]
                nudged[idx] = existing.copy(percent = existing.percent + 5.0)
            } else {
                nudged.add(
                    RecipeIngredient(
                        materialId = mat.id,
                        materialName = mat.name,
                        percent = 5.0,
                    ),
                )
            }
            val shifted = calculateFromIngredients(nudged, materialsById, includeVectors = false)
            IngredientVector(
                materialId = matId,
                label = label,
                deltaAl2O3 = shifted.al2O3 - baseAl2O3,
                deltaSiO2 = shifted.siO2 - baseSiO2,
                targetAl2O3 = shifted.al2O3,
                targetSiO2 = shifted.siO2,
            )
        }
    }

    private fun emptyUmf(): UmfResult =
        UmfResult(
            oxideMoles = emptyMap(),
            siO2 = 0.0,
            al2O3 = 0.0,
            b2O3 = 0.0,
            siAlRatio = 0.0,
            r2oTotal = 0.0,
            roTotal = 0.0,
            fluxTotalMoles = 0.0,
            kNaORatio = 0.0,
            coeLinear = 0.0,
            predictedLoiPercent = 0.0,
            costPerKgUsd = 0.0,
            baseBatchTotalPercent = 0.0,
            zone = StullZone.UNDERFIRED,
            crazingRisk = false,
        )
}

private object EnumMapCompat {
    fun createOxideMap(): MutableMap<Oxide, Double> = mutableMapOf()
}
