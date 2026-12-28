package com.northfield.stullglaze.data.cloud

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.northfield.stullglaze.domain.model.DefectDiagnosis
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.StullZone
import com.northfield.stullglaze.domain.model.UmfResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.Locale

class TileDefectAiAdvisor(
    private val context: Context,
) {
    private val json = Json { ignoreUnknownKeys = true }

    @Serializable
    private data class GeminiDefectPayload(
        val defectType: String = "Surface Inspection",
        val confidenceLabel: String = "Medium",
        val plainEnglishCause: String = "",
        val targetSiO2Delta: Double = 0.0,
        val targetAl2O3Delta: Double = 0.0,
        val recommendedAdjustment: String = "",
    )

    suspend fun analyzeTile(
        recipe: GlazeRecipe,
        umf: UmfResult,
        observationNote: String,
        imageUri: Uri?,
    ): DefectDiagnosis =
        withContext(Dispatchers.IO) {
            val firebaseReady =
                runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
            if (firebaseReady) {
                val bitmap = imageUri?.let { decodeScaledBitmap(it) }
                val cloudResult =
                    runCatching {
                        callGeminiAdvisor(
                            recipe = recipe,
                            umf = umf,
                            observationNote = observationNote,
                            bitmap = bitmap,
                        )
                    }.getOrNull()
                if (cloudResult != null) {
                    return@withContext cloudResult
                }
            }
            offlineDeterministicDiagnosis(umf = umf, observationNote = observationNote)
        }

    private suspend fun callGeminiAdvisor(
        recipe: GlazeRecipe,
        umf: UmfResult,
        observationNote: String,
        bitmap: Bitmap?,
    ): DefectDiagnosis? {
        val model = Firebase.ai.generativeModel("gemini-2.5-flash")
        val prompt =
            buildString {
                appendLine("You are a master ceramic glaze chemist.")
                appendLine("Analyze this fired test tile observation and UMF chemistry:")
                appendLine("Recipe: ${recipe.name} | Cone ${recipe.targetCone} | ${recipe.atmosphere.name}")
                appendLine(
                    String.format(
                        Locale.US,
                        "UMF SiO2=%.2f, Al2O3=%.2f, Si:Al=%.2f, COE=%.2f, Zone=%s",
                        umf.siO2,
                        umf.al2O3,
                        umf.siAlRatio,
                        umf.coeLinear,
                        umf.zone.name,
                    ),
                )
                appendLine("Potter note: ${observationNote.take(500).ifBlank { "General surface check" }}")
                appendLine(
                    "Reply ONLY with compact JSON: " +
                        "{\"defectType\":\"...\",\"confidenceLabel\":\"High|Medium\"," +
                        "\"plainEnglishCause\":\"...\",\"targetSiO2Delta\":0.25," +
                        "\"targetAl2O3Delta\":0.03,\"recommendedAdjustment\":\"...\"}",
                )
            }

        val response =
            model.generateContent(
                content {
                    if (bitmap != null) {
                        image(bitmap)
                    }
                    text(prompt)
                },
            )
        val rawText = response.text?.trim().orEmpty()
        val jsonSlice = extractJsonObject(rawText) ?: return null
        val parsed = runCatching { json.decodeFromString<GeminiDefectPayload>(jsonSlice) }.getOrNull()
            ?: return null

        return DefectDiagnosis(
            defectType = parsed.defectType.take(80).ifBlank { "Surface Analysis" },
            confidenceLabel = parsed.confidenceLabel.take(40).ifBlank { "Gemini 2.5 Flash" },
            plainEnglishCause =
                parsed.plainEnglishCause.take(400).ifBlank {
                    "Evaluated against Stull UMF envelope."
                },
            targetSiO2Delta = parsed.targetSiO2Delta.coerceIn(-1.5, 1.5),
            targetAl2O3Delta = parsed.targetAl2O3Delta.coerceIn(-0.35, 0.35),
            recommendedAdjustment =
                parsed.recommendedAdjustment.take(400).ifBlank {
                    "Adjust Silica/Kaolin incrementally and fire a 100g test tile."
                },
            isFromCloudAi = true,
        )
    }

    private fun extractJsonObject(raw: String): String? {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        return raw.substring(start, end + 1)
    }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? {
        return runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            while (boundsOpts.outWidth / sampleSize > 1024 || boundsOpts.outHeight / sampleSize > 1024) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        }.getOrNull()
    }

    fun offlineDeterministicDiagnosis(
        umf: UmfResult,
        observationNote: String,
    ): DefectDiagnosis {
        val lower = observationNote.lowercase(Locale.US)
        return when {
            lower.contains("craz") || lower.contains("crack") || umf.crazingRisk -> {
                DefectDiagnosis(
                    defectType = "Crazing (Thermal Tension)",
                    confidenceLabel = "Offline Chemistry Match",
                    plainEnglishCause =
                        "Calculated COE (${String.format(Locale.US, "%.2f", umf.coeLinear)}) " +
                            "or high Na₂O/K₂O flux puts the glaze under tension as the clay cools.",
                    targetSiO2Delta = 0.45,
                    targetAl2O3Delta = 0.04,
                    recommendedAdjustment =
                        "Add +6–10% Silica (325 Mesh) or swap 5% Feldspar for Talc/Dolomite to lower COE.",
                    isFromCloudAi = false,
                )
            }
            lower.contains("pinhole") || lower.contains("blister") || lower.contains("bubble") -> {
                DefectDiagnosis(
                    defectType = "Pinholing / Outgassing",
                    confidenceLabel = "Offline Chemistry Match",
                    plainEnglishCause =
                        "High-LOI carbonates (Whiting/Dolomite) release gas late in firing, " +
                            "or the glaze melt is too stiff.",
                    targetSiO2Delta = -0.15,
                    targetAl2O3Delta = -0.02,
                    recommendedAdjustment =
                        "Swap Whiting for zero-LOI Wollastonite and add a 20-min drop-and-soak 55°C below peak.",
                    isFromCloudAi = false,
                )
            }
            lower.contains("crawl") || lower.contains("bare") || umf.al2O3 > 0.62 -> {
                DefectDiagnosis(
                    defectType = "Crawling / High Shrinkage",
                    confidenceLabel = "Offline Chemistry Match",
                    plainEnglishCause =
                        "Excess raw clay shrinkage or high Al₂O₃ viscosity " +
                            "(${String.format(Locale.US, "%.2f", umf.al2O3)}) pulls the glaze skin back.",
                    targetSiO2Delta = 0.0,
                    targetAl2O3Delta = -0.05,
                    recommendedAdjustment =
                        "Replace half of raw EPK Kaolin with Calcined Kaolin (Glomax LL) or apply thinner dip.",
                    isFromCloudAi = false,
                )
            }
            lower.contains("shiver") -> {
                DefectDiagnosis(
                    defectType = "Shivering (Compression)",
                    confidenceLabel = "Offline Chemistry Match",
                    plainEnglishCause =
                        "Glaze expansion is far lower than the clay body, flaking off sharp rims.",
                    targetSiO2Delta = -0.35,
                    targetAl2O3Delta = 0.0,
                    recommendedAdjustment =
                        "Reduce free Silica by 5–8% or raise high-expansion Na₂O/K₂O feldspar slightly.",
                    isFromCloudAi = false,
                )
            }
            umf.zone == StullZone.UNDERFIRED || umf.zone == StullZone.MATTE -> {
                DefectDiagnosis(
                    defectType = "Dry Matte / Under-Fluxed Surface",
                    confidenceLabel = "Offline Chemistry Match",
                    plainEnglishCause =
                        "SiO₂:Al₂O₃ (${String.format(Locale.US, "%.2f", umf.siAlRatio)}) sits in the matte/refractory " +
                            "region for a glossy liner glaze.",
                    targetSiO2Delta = 0.50,
                    targetAl2O3Delta = -0.03,
                    recommendedAdjustment =
                        "Increase Silica by +5% and add +3% Boron Frit or Whiting to enter the Satin/Gloss corridor.",
                    isFromCloudAi = false,
                )
            }
            else -> {
                val summary =
                    String.format(
                        Locale.US,
                        "Formula sits cleanly in %s (Si:Al %.2f, COE %.2f).",
                        umf.zone.name,
                        umf.siAlRatio,
                        umf.coeLinear,
                    )
                DefectDiagnosis(
                    defectType = "Balanced Stoneware Surface",
                    confidenceLabel = "Offline Chemistry Match",
                    plainEnglishCause = summary,
                    targetSiO2Delta = 0.15,
                    targetAl2O3Delta = 0.0,
                    recommendedAdjustment =
                        "No urgent defects detected. Run a 5-step Line Blend or test 100g bucket with +2% Silica.",
                    isFromCloudAi = false,
                )
            }
        }
    }
}
