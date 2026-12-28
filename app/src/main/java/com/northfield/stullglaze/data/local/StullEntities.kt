package com.northfield.stullglaze.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.stullglaze.domain.model.Atmosphere
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.KilnSchedule
import com.northfield.stullglaze.domain.model.KilnSegment
import com.northfield.stullglaze.domain.model.MaterialCategory
import com.northfield.stullglaze.domain.model.Oxide
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.domain.model.RecipeIngredient
import com.northfield.stullglaze.domain.model.TestTilePhoto
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val dbJson = Json { ignoreUnknownKeys = true }

@Entity(tableName = "raw_materials")
data class RawMaterialEntity(
    @PrimaryKey val id: String,
    val name: String,
    val categoryName: String,
    val oxidePercentsJson: String,
    val loiPercent: Double,
    val costPerKgUsd: Double,
    val isCustom: Boolean,
    val notes: String,
) {
    fun toDomain(): RawMaterial =
        RawMaterial(
            id = id,
            name = name,
            category =
                runCatching { MaterialCategory.valueOf(categoryName) }
                    .getOrDefault(MaterialCategory.FELDSPAR),
            oxidePercents =
                runCatching { dbJson.decodeFromString<Map<Oxide, Double>>(oxidePercentsJson) }
                    .getOrDefault(emptyMap()),
            loiPercent = loiPercent,
            costPerKgUsd = costPerKgUsd,
            isCustom = isCustom,
            notes = notes,
        )

    companion object {
        fun fromDomain(material: RawMaterial): RawMaterialEntity =
            RawMaterialEntity(
                id = material.id,
                name = material.name,
                categoryName = material.category.name,
                oxidePercentsJson = dbJson.encodeToString(material.oxidePercents),
                loiPercent = material.loiPercent,
                costPerKgUsd = material.costPerKgUsd,
                isCustom = material.isCustom,
                notes = material.notes,
            )
    }
}

@Entity(tableName = "glaze_recipes")
data class GlazeRecipeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val targetCone: String,
    val atmosphereName: String,
    val ingredientsJson: String,
    val notes: String,
    val updatedAtEpochMs: Long,
    val isPinned: Boolean,
) {
    fun toDomain(): GlazeRecipe =
        GlazeRecipe(
            id = id,
            name = name,
            targetCone = targetCone,
            atmosphere =
                runCatching { Atmosphere.valueOf(atmosphereName) }
                    .getOrDefault(Atmosphere.OXIDATION),
            ingredients =
                runCatching { dbJson.decodeFromString<List<RecipeIngredient>>(ingredientsJson) }
                    .getOrDefault(emptyList()),
            notes = notes,
            updatedAtEpochMs = updatedAtEpochMs,
            isPinned = isPinned,
        )

    companion object {
        fun fromDomain(recipe: GlazeRecipe): GlazeRecipeEntity =
            GlazeRecipeEntity(
                id = recipe.id,
                name = recipe.name,
                targetCone = recipe.targetCone,
                atmosphereName = recipe.atmosphere.name,
                ingredientsJson = dbJson.encodeToString(recipe.ingredients),
                notes = recipe.notes,
                updatedAtEpochMs = recipe.updatedAtEpochMs,
                isPinned = recipe.isPinned,
            )
    }
}

@Entity(tableName = "kiln_schedules")
data class KilnScheduleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val coneLabel: String,
    val atmosphereName: String,
    val segmentsJson: String,
    val notes: String,
    val firedAtEpochMs: Long,
) {
    fun toDomain(): KilnSchedule =
        KilnSchedule(
            id = id,
            name = name,
            coneLabel = coneLabel,
            atmosphere =
                runCatching { Atmosphere.valueOf(atmosphereName) }
                    .getOrDefault(Atmosphere.OXIDATION),
            segments =
                runCatching { dbJson.decodeFromString<List<KilnSegment>>(segmentsJson) }
                    .getOrDefault(emptyList()),
            notes = notes,
            firedAtEpochMs = firedAtEpochMs,
        )

    companion object {
        fun fromDomain(schedule: KilnSchedule): KilnScheduleEntity =
            KilnScheduleEntity(
                id = schedule.id,
                name = schedule.name,
                coneLabel = schedule.coneLabel,
                atmosphereName = schedule.atmosphere.name,
                segmentsJson = dbJson.encodeToString(schedule.segments),
                notes = schedule.notes,
                firedAtEpochMs = schedule.firedAtEpochMs,
            )
    }
}

@Entity(tableName = "test_tiles")
data class TestTileEntity(
    @PrimaryKey val id: String,
    val recipeId: String,
    val title: String,
    val coneLabel: String,
    val clayBody: String,
    val imageUri: String,
    val defectSummary: String,
    val createdAtEpochMs: Long,
) {
    fun toDomain(): TestTilePhoto =
        TestTilePhoto(
            id = id,
            recipeId = recipeId,
            title = title,
            coneLabel = coneLabel,
            clayBody = clayBody,
            imageUri = imageUri,
            defectSummary = defectSummary,
            createdAtEpochMs = createdAtEpochMs,
        )

    companion object {
        fun fromDomain(tile: TestTilePhoto): TestTileEntity =
            TestTileEntity(
                id = tile.id,
                recipeId = tile.recipeId,
                title = tile.title,
                coneLabel = tile.coneLabel,
                clayBody = tile.clayBody,
                imageUri = tile.imageUri,
                defectSummary = tile.defectSummary,
                createdAtEpochMs = tile.createdAtEpochMs,
            )
    }
}

@Entity(tableName = "ai_diagnoses")
data class AiDiagnosisEntity(
    @PrimaryKey val id: String,
    val recipeId: String,
    val defectType: String,
    val recommendation: String,
    val siO2Delta: Double,
    val al2O3Delta: Double,
    val isCloudAi: Boolean,
    val createdAtEpochMs: Long,
)
