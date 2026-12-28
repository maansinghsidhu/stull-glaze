package com.northfield.stullglaze.domain.chemistry

import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.LineBlendStep
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.domain.model.RecipeIngredient

object LineBlendGenerator {
    fun generate(
        recipeA: GlazeRecipe,
        recipeB: GlazeRecipe,
        steps: Int = 5,
        materialsById: Map<String, RawMaterial>,
    ): List<LineBlendStep> {
        val count = steps.coerceIn(3, 11)
        val totalA = recipeA.ingredients.filter { !it.isColorantAdditive }.sumOf { it.percent }.coerceAtLeast(1.0)
        val totalB = recipeB.ingredients.filter { !it.isColorantAdditive }.sumOf { it.percent }.coerceAtLeast(1.0)

        val mapA = recipeA.ingredients.groupBy { it.materialId }.mapValues { (_, list) ->
            (list.sumOf { it.percent } / totalA) * 100.0
        }
        val mapB = recipeB.ingredients.groupBy { it.materialId }.mapValues { (_, list) ->
            (list.sumOf { it.percent } / totalB) * 100.0
        }
        val allIds = (mapA.keys + mapB.keys).distinct()

        return (0 until count).map { idx ->
            val pctB = ((idx.toDouble() / (count - 1)) * 100.0).toInt()
            val pctA = 100 - pctB
            val weightA = pctA / 100.0
            val weightB = pctB / 100.0

            val blendedIngredients =
                allIds.mapNotNull { matId ->
                    val amount = (mapA[matId] ?: 0.0) * weightA + (mapB[matId] ?: 0.0) * weightB
                    if (amount <= 0.05) {
                        null
                    } else {
                        val matName =
                            materialsById[matId]?.name
                                ?: recipeA.ingredients.firstOrNull { it.materialId == matId }?.materialName
                                ?: recipeB.ingredients.firstOrNull { it.materialId == matId }?.materialName
                                ?: matId
                        RecipeIngredient(
                            materialId = matId,
                            materialName = matName,
                            percent = amount,
                        )
                    }
                }

            val umf = UmfCalculator.calculateFromIngredients(blendedIngredients, materialsById, includeVectors = false)
            LineBlendStep(
                stepIndex = idx + 1,
                ratioA = pctA,
                ratioB = pctB,
                recipeName = "$pctA% ${recipeA.name.take(10)} / $pctB% ${recipeB.name.take(10)}",
                umf = umf,
            )
        }
    }
}
