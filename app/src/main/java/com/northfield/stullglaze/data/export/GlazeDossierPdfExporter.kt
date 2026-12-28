package com.northfield.stullglaze.data.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.stullglaze.domain.chemistry.OrtonConeTable
import com.northfield.stullglaze.domain.chemistry.UmfCalculator
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.KilnSchedule
import com.northfield.stullglaze.domain.model.Oxide
import com.northfield.stullglaze.domain.model.UmfResult
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object GlazeDossierPdfExporter {
    fun buildDossierLines(
        recipe: GlazeRecipe,
        umf: UmfResult,
        batchGrams: Double,
        schedule: KilnSchedule?,
        useFahrenheit: Boolean,
    ): List<String> {
        val lines = mutableListOf<String>()
        lines.add("Target Cone ${recipe.targetCone} · ${recipe.atmosphere.name} · Stull Zone: ${umf.zone.name}")
        lines.add(
            String.format(
                Locale.US,
                "SiO2: %.3f | Al2O3: %.3f | Si:Al: %.2f | B2O3: %.3f",
                umf.siO2,
                umf.al2O3,
                umf.siAlRatio,
                umf.b2O3,
            ),
        )
        lines.add(
            String.format(
                Locale.US,
                "Flux R2O: %.2f / RO: %.2f | COE: %.2f x10^-6/C | LOI: %.1f%%",
                umf.r2oTotal,
                umf.roTotal,
                umf.coeLinear,
                umf.predictedLoiPercent,
            ),
        )
        val scaled = UmfCalculator.scaleBatchGrams(recipe.ingredients, batchGrams)
        recipe.ingredients.take(14).forEach { ing ->
            val grams = scaled[ing.materialId] ?: 0.0
            val suffix = if (ing.isColorantAdditive) " [additive]" else ""
            lines.add(
                String.format(
                    Locale.US,
                    "%-34s %6.1f%%    %7.1f g%s",
                    ing.materialName.take(34),
                    ing.percent,
                    grams,
                    suffix,
                ),
            )
        }
        if (schedule != null) {
            lines.add("KILN: ${schedule.name} (Cone ${schedule.coneLabel})")
            schedule.segments.take(8).forEach { seg ->
                val rate = OrtonConeTable.formatRampRate(seg.rateCelsiusPerHour, useFahrenheit)
                val target = OrtonConeTable.formatTemperature(seg.targetCelsius, useFahrenheit)
                lines.add("Step ${seg.stepNumber}: Ramp $rate -> $target · Hold ${seg.holdMinutes} min")
            }
        }
        return lines
    }

    fun exportToCachePdf(
        context: Context,
        recipe: GlazeRecipe,
        umf: UmfResult,
        batchGrams: Double,
        schedule: KilnSchedule?,
        useFahrenheit: Boolean,
    ): File {
        val outDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = recipe.name.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "-").trim('-')
        val outFile = File(outDir, "stullglaze-${safeName.ifBlank { "dossier" }}.pdf")

        val doc = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = doc.startPage(pageInfo)
            drawDossierPage(
                canvas = page.canvas,
                recipe = recipe,
                umf = umf,
                batchGrams = batchGrams,
                schedule = schedule,
                useFahrenheit = useFahrenheit,
            )
            doc.finishPage(page)

            FileOutputStream(outFile).use { stream ->
                doc.writeTo(stream)
            }
        } finally {
            runCatching { doc.close() }
        }
        return outFile
    }

    private fun drawDossierPage(
        canvas: Canvas,
        recipe: GlazeRecipe,
        umf: UmfResult,
        batchGrams: Double,
        schedule: KilnSchedule?,
        useFahrenheit: Boolean,
    ) {
        val titlePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1C1917")
                textSize = 22f
                isFakeBoldText = true
            }
        val subtitlePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#3A6EA5")
                textSize = 12f
                isFakeBoldText = true
            }
        val bodyPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2E2925")
                textSize = 11f
            }
        val linePaint =
            Paint().apply {
                color = Color.parseColor("#D4CAC0")
                strokeWidth = 1f
            }

        var y = 52f
        canvas.drawText("STULLGLAZE STUDIO DOSSIER", 44f, y, subtitlePaint)
        y += 26f
        canvas.drawText(recipe.name, 44f, y, titlePaint)
        y += 18f
        canvas.drawText(
            "Target Cone ${recipe.targetCone} · ${recipe.atmosphere.name} · Stull Zone: ${umf.zone.name}",
            44f,
            y,
            bodyPaint,
        )
        y += 14f
        canvas.drawLine(44f, y, 551f, y, linePaint)
        y += 22f

        canvas.drawText(
            "UNITY MOLECULAR FORMULA (RO + R₂O = 1.00)",
            44f,
            y,
            subtitlePaint,
        )
        y += 18f
        canvas.drawText(
            String.format(
                Locale.US,
                "SiO2: %.3f   |   Al2O3: %.3f   |   Si:Al: %.2f   |   B2O3: %.3f",
                umf.siO2,
                umf.al2O3,
                umf.siAlRatio,
                umf.b2O3,
            ),
            44f,
            y,
            bodyPaint,
        )
        y += 16f
        canvas.drawText(
            String.format(
                Locale.US,
                "Flux Split R2O: %.2f / RO: %.2f   |   COE: %.2f x10^-6/C   |   LOI: %.1f%%",
                umf.r2oTotal,
                umf.roTotal,
                umf.coeLinear,
                umf.predictedLoiPercent,
            ),
            44f,
            y,
            bodyPaint,
        )
        y += 18f

        val activeOxides =
            Oxide.entries.filter { (umf.oxideMoles[it] ?: 0.0) >= 0.005 }
        val oxideLine =
            activeOxides.joinToString("  ·  ") { ox ->
                "${ox.asciiSymbol}: ${String.format(Locale.US, "%.3f", umf.oxideMoles[ox] ?: 0.0)}"
            }
        canvas.drawText(oxideLine.take(92), 44f, y, bodyPaint)
        y += 24f
        canvas.drawLine(44f, y, 551f, y, linePaint)
        y += 22f

        canvas.drawText(
            "BATCH RECIPE (${String.format(Locale.US, "%.0f", batchGrams)} g BASE)",
            44f,
            y,
            subtitlePaint,
        )
        y += 18f
        val scaled = UmfCalculator.scaleBatchGrams(recipe.ingredients, batchGrams)
        recipe.ingredients.take(14).forEach { ing ->
            val grams = scaled[ing.materialId] ?: 0.0
            val suffix = if (ing.isColorantAdditive) " [additive]" else ""
            canvas.drawText(
                String.format(
                    Locale.US,
                    "%-34s %6.1f%%    %7.1f g%s",
                    ing.materialName.take(34),
                    ing.percent,
                    grams,
                    suffix,
                ),
                44f,
                y,
                bodyPaint,
            )
            y += 16f
        }

        if (schedule != null) {
            y += 12f
            canvas.drawLine(44f, y, 551f, y, linePaint)
            y += 22f
            canvas.drawText(
                "KILN FIRING SCHEDULE: ${schedule.name} (Cone ${schedule.coneLabel})",
                44f,
                y,
                subtitlePaint,
            )
            y += 18f
            schedule.segments.take(8).forEach { seg ->
                val rate = OrtonConeTable.formatRampRate(seg.rateCelsiusPerHour, useFahrenheit)
                val target = OrtonConeTable.formatTemperature(seg.targetCelsius, useFahrenheit)
                canvas.drawText(
                    "Step ${seg.stepNumber}: Ramp $rate -> $target · Hold ${seg.holdMinutes} min",
                    44f,
                    y,
                    bodyPaint,
                )
                y += 16f
            }
        }

        if (recipe.notes.isNotBlank()) {
            y += 14f
            canvas.drawText("STUDIO NOTES", 44f, y, subtitlePaint)
            y += 16f
            canvas.drawText(recipe.notes.take(110), 44f, y, bodyPaint)
        }
    }
}
