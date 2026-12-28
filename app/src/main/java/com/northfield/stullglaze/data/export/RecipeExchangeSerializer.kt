package com.northfield.stullglaze.data.export

import com.northfield.stullglaze.domain.chemistry.UmfCalculator
import com.northfield.stullglaze.domain.model.Atmosphere
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.domain.model.RecipeIngredient
import com.northfield.stullglaze.domain.model.UmfResult
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale
import java.util.UUID

object RecipeExchangeSerializer {
    const val MAX_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_ROWS = 200

    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
        }

    fun exportPlainTextBatchSheet(
        recipe: GlazeRecipe,
        umf: UmfResult,
        batchGrams: Double,
    ): String {
        val scaled = UmfCalculator.scaleBatchGrams(recipe.ingredients, batchGrams)
        val sb = StringBuilder()
        sb.appendLine("${recipe.name} — Cone ${recipe.targetCone} (${recipe.atmosphere.name})")
        sb.appendLine("Batch Target: ${String.format(Locale.US, "%.0f", batchGrams)} g")
        sb.appendLine(
            "UMF SiO2: ${String.format(Locale.US, "%.2f", umf.siO2)} | " +
                "Al2O3: ${String.format(Locale.US, "%.2f", umf.al2O3)} | " +
                "Si:Al ${String.format(Locale.US, "%.2f", umf.siAlRatio)} | " +
                "COE ${String.format(Locale.US, "%.2f", umf.coeLinear)}",
        )
        sb.appendLine("Zone: ${umf.zone.name}")
        sb.appendLine("--- Ingredients ---")
        recipe.ingredients.forEach { ing ->
            val grams = scaled[ing.materialId] ?: 0.0
            val suffix = if (ing.isColorantAdditive) " (additive)" else ""
            sb.appendLine(
                "• ${ing.materialName}: ${String.format(Locale.US, "%.1f", ing.percent)}% -> " +
                    "${String.format(Locale.US, "%.1f", grams)} g$suffix",
            )
        }
        return sb.toString().trim()
    }

    fun exportCsv(
        recipe: GlazeRecipe,
        umf: UmfResult,
        batchGrams: Double,
    ): String {
        val scaled = UmfCalculator.scaleBatchGrams(recipe.ingredients, batchGrams)
        val lines = mutableListOf<String>()
        lines.add("Recipe,Cone,Atmosphere,MaterialId,MaterialName,Percent,Grams,Additive,SiO2,Al2O3,SiAlRatio,COE")
        recipe.ingredients.forEach { ing ->
            val grams = scaled[ing.materialId] ?: 0.0
            lines.add(
                listOf(
                    CsvSanitizer.escapeCell(recipe.name),
                    CsvSanitizer.escapeCell(recipe.targetCone),
                    CsvSanitizer.escapeCell(recipe.atmosphere.name),
                    CsvSanitizer.escapeCell(ing.materialId),
                    CsvSanitizer.escapeCell(ing.materialName),
                    String.format(Locale.US, "%.2f", ing.percent),
                    String.format(Locale.US, "%.2f", grams),
                    ing.isColorantAdditive.toString(),
                    String.format(Locale.US, "%.3f", umf.siO2),
                    String.format(Locale.US, "%.3f", umf.al2O3),
                    String.format(Locale.US, "%.2f", umf.siAlRatio),
                    String.format(Locale.US, "%.2f", umf.coeLinear),
                ).joinToString(","),
            )
        }
        return lines.joinToString("\n")
    }

    fun exportJson(recipe: GlazeRecipe): String = json.encodeToString(recipe)

    fun importFromText(
        rawText: String,
        materials: List<RawMaterial>,
    ): Result<GlazeRecipe> {
        val bytes = rawText.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Import exceeds 512 KB safety limit."))
        }
        val trimmed = rawText.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Shared glaze text is empty."))
        }
        if (trimmed.startsWith("{")) {
            return runCatching {
                val decoded = json.decodeFromString<GlazeRecipe>(trimmed)
                require(decoded.ingredients.isNotEmpty()) { "Recipe JSON contains no ingredients." }
                require(decoded.ingredients.size <= MAX_IMPORT_ROWS) { "Too many ingredients." }
                val cleanIngredients =
                    decoded.ingredients.mapNotNull { ing ->
                        val pct = ing.percent
                        if (!pct.isFinite() || pct <= 0.0) {
                            null
                        } else {
                            ing.copy(
                                materialName = ing.materialName.take(80).ifBlank { ing.materialId },
                                percent = pct.coerceIn(0.01, 200.0),
                            )
                        }
                    }
                require(cleanIngredients.isNotEmpty()) { "Recipe JSON has no valid ingredient weights." }
                decoded.copy(
                    id = UUID.randomUUID().toString(),
                    name = decoded.name.take(80).ifBlank { "Imported Glaze" },
                    targetCone = decoded.targetCone.take(8).ifBlank { "6" },
                    notes = decoded.notes.take(400),
                    ingredients = cleanIngredients,
                    updatedAtEpochMs = System.currentTimeMillis(),
                )
            }
        }
        return parseCsvRecipe(trimmed, materials)
    }

    private fun parseCsvRecipe(
        csvText: String,
        materials: List<RawMaterial>,
    ): Result<GlazeRecipe> {
        val lines = csvText.lines().filter { it.isNotBlank() }.take(MAX_IMPORT_ROWS)
        if (lines.size < 2) {
            return Result.failure(IllegalArgumentException("CSV must include a header and at least one material row."))
        }
        val dataLines =
            if (lines.first().contains("Material", ignoreCase = true)) {
                lines.drop(1)
            } else {
                lines
            }
        if (dataLines.isEmpty()) {
            return Result.failure(IllegalArgumentException("No glaze rows found in CSV."))
        }
        val matsById = materials.associateBy { it.id }
        val matsByName = materials.associateBy { it.name.lowercase(Locale.US) }

        var recipeName = "Imported Glaze"
        var cone = "6"
        var atmosphere = Atmosphere.OXIDATION
        val ingredients = mutableListOf<RecipeIngredient>()

        dataLines.forEachIndexed { idx, line ->
            val cols = CsvSanitizer.splitCsvLine(line)
            if (cols.size >= 6) {
                if (idx == 0) {
                    recipeName = cols[0].trimStart('\'').ifBlank { "Imported Glaze" }
                    cone = cols[1].trimStart('\'').ifBlank { "6" }
                    atmosphere =
                        runCatching { Atmosphere.valueOf(cols[2].trimStart('\'')) }
                            .getOrDefault(Atmosphere.OXIDATION)
                }
                val rawId = cols[3].trimStart('\'')
                val rawName = cols[4].trimStart('\'')
                val pct = cols[5].toDoubleOrNull()?.coerceIn(0.0, 200.0) ?: 0.0
                val additive = cols.getOrNull(7)?.toBooleanStrictOrNull() ?: false
                val matched = matsById[rawId] ?: matsByName[rawName.lowercase(Locale.US)]
                if (pct > 0.0) {
                    ingredients.add(
                        RecipeIngredient(
                            materialId = matched?.id ?: rawId.ifBlank { "silica_325" },
                            materialName = matched?.name ?: rawName.ifBlank { "Silica (325 Mesh Flint)" },
                            percent = pct,
                            isColorantAdditive = additive,
                        ),
                    )
                }
            } else if (cols.size >= 2) {
                val rawName = cols[0].trimStart('\'')
                val pct = cols[1].toDoubleOrNull()?.coerceIn(0.0, 200.0) ?: 0.0
                val matched = matsByName[rawName.lowercase(Locale.US)]
                if (pct > 0.0) {
                    ingredients.add(
                        RecipeIngredient(
                            materialId = matched?.id ?: "silica_325",
                            materialName = matched?.name ?: rawName,
                            percent = pct,
                        ),
                    )
                }
            }
        }

        if (ingredients.isEmpty()) {
            return Result.failure(IllegalArgumentException("Could not parse valid material percentages from CSV."))
        }
        return Result.success(
            GlazeRecipe(
                id = UUID.randomUUID().toString(),
                name = recipeName,
                targetCone = cone,
                atmosphere = atmosphere,
                ingredients = ingredients,
                notes = "Imported via Studio Share Target",
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }
}
