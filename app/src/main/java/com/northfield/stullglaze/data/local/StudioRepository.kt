package com.northfield.stullglaze.data.local

import com.northfield.stullglaze.domain.chemistry.DefaultCeramicLibrary
import com.northfield.stullglaze.domain.model.DefectDiagnosis
import com.northfield.stullglaze.domain.model.GlazeRecipe
import com.northfield.stullglaze.domain.model.KilnSchedule
import com.northfield.stullglaze.domain.model.RawMaterial
import com.northfield.stullglaze.domain.model.TestTilePhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

class StudioRepository(
    private val dao: StullDao,
) {
    val materialsFlow: Flow<List<RawMaterial>> =
        dao.observeMaterials().map { list -> list.map { it.toDomain() } }

    val recipesFlow: Flow<List<GlazeRecipe>> =
        dao.observeRecipes().map { list -> list.map { it.toDomain() } }

    val schedulesFlow: Flow<List<KilnSchedule>> =
        dao.observeSchedules().map { list -> list.map { it.toDomain() } }

    val testTilesFlow: Flow<List<TestTilePhoto>> =
        dao.observeTestTiles().map { list -> list.map { it.toDomain() } }

    val aiDiagnosesFlow: Flow<List<AiDiagnosisEntity>> = dao.observeAiDiagnoses()

    suspend fun ensureSeeded() =
        withContext(Dispatchers.IO) {
            if (dao.countMaterials() == 0) {
                dao.upsertMaterials(
                    DefaultCeramicLibrary.materials.map { RawMaterialEntity.fromDomain(it) },
                )
            }
            if (dao.countRecipes() == 0) {
                dao.upsertRecipes(
                    DefaultCeramicLibrary.starterRecipes.map { GlazeRecipeEntity.fromDomain(it) },
                )
            }
            if (dao.countSchedules() == 0) {
                dao.upsertSchedules(
                    DefaultCeramicLibrary.starterKilnSchedules.map {
                        KilnScheduleEntity.fromDomain(it)
                    },
                )
            }
        }

    suspend fun saveMaterial(material: RawMaterial) =
        withContext(Dispatchers.IO) {
            dao.upsertMaterial(RawMaterialEntity.fromDomain(material))
        }

    suspend fun deleteCustomMaterial(id: String) =
        withContext(Dispatchers.IO) {
            dao.deleteCustomMaterial(id)
        }

    suspend fun saveRecipe(recipe: GlazeRecipe) =
        withContext(Dispatchers.IO) {
            dao.upsertRecipe(
                GlazeRecipeEntity.fromDomain(
                    recipe.copy(updatedAtEpochMs = System.currentTimeMillis()),
                ),
            )
        }

    suspend fun pinRecipe(recipeId: String) =
        withContext(Dispatchers.IO) {
            val all = dao.getAllRecipesOnce()
            val updated =
                all.map { entity ->
                    entity.copy(isPinned = entity.id == recipeId)
                }
            dao.upsertRecipes(updated)
        }

    suspend fun deleteRecipe(id: String) =
        withContext(Dispatchers.IO) {
            dao.deleteRecipe(id)
        }

    suspend fun saveSchedule(schedule: KilnSchedule) =
        withContext(Dispatchers.IO) {
            dao.upsertSchedule(
                KilnScheduleEntity.fromDomain(
                    schedule.copy(firedAtEpochMs = System.currentTimeMillis()),
                ),
            )
        }

    suspend fun deleteSchedule(id: String) =
        withContext(Dispatchers.IO) {
            dao.deleteSchedule(id)
        }

    suspend fun saveTestTile(tile: TestTilePhoto) =
        withContext(Dispatchers.IO) {
            dao.upsertTestTile(TestTileEntity.fromDomain(tile))
        }

    suspend fun deleteTestTile(id: String) =
        withContext(Dispatchers.IO) {
            dao.deleteTestTile(id)
        }

    suspend fun logAiDiagnosis(
        recipeId: String,
        diagnosis: DefectDiagnosis,
    ) = withContext(Dispatchers.IO) {
        dao.upsertAiDiagnosis(
            AiDiagnosisEntity(
                id = UUID.randomUUID().toString(),
                recipeId = recipeId,
                defectType = diagnosis.defectType,
                recommendation = diagnosis.recommendedAdjustment,
                siO2Delta = diagnosis.targetSiO2Delta,
                al2O3Delta = diagnosis.targetAl2O3Delta,
                isCloudAi = diagnosis.isFromCloudAi,
                createdAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun getSnapshot(): StudioSnapshot =
        withContext(Dispatchers.IO) {
            StudioSnapshot(
                materials = dao.getAllMaterialsOnce().map { it.toDomain() },
                recipes = dao.getAllRecipesOnce().map { it.toDomain() },
            )
        }

    suspend fun mergeRemoteRecipesAndMaterials(
        recipes: List<GlazeRecipe>,
        materials: List<RawMaterial>,
    ) = withContext(Dispatchers.IO) {
        if (materials.isNotEmpty()) {
            dao.upsertMaterials(materials.map { RawMaterialEntity.fromDomain(it) })
        }
        if (recipes.isNotEmpty()) {
            val localById = dao.getAllRecipesOnce().associateBy { it.id }
            val newerOrMissing =
                recipes.filter { remote ->
                    val local = localById[remote.id]
                    local == null || remote.updatedAtEpochMs >= local.updatedAtEpochMs
                }
            if (newerOrMissing.isNotEmpty()) {
                dao.upsertRecipes(newerOrMissing.map { GlazeRecipeEntity.fromDomain(it) })
            }
        }
    }
}

data class StudioSnapshot(
    val materials: List<RawMaterial>,
    val recipes: List<GlazeRecipe>,
)
