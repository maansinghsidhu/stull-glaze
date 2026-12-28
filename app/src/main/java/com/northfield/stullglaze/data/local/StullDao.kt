package com.northfield.stullglaze.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StullDao {
    @Query("SELECT * FROM raw_materials ORDER BY isCustom DESC, name ASC")
    fun observeMaterials(): Flow<List<RawMaterialEntity>>

    @Query("SELECT * FROM raw_materials")
    suspend fun getAllMaterialsOnce(): List<RawMaterialEntity>

    @Query("SELECT COUNT(*) FROM raw_materials")
    suspend fun countMaterials(): Int

    @Upsert
    suspend fun upsertMaterials(items: List<RawMaterialEntity>)

    @Upsert
    suspend fun upsertMaterial(item: RawMaterialEntity)

    @Query("DELETE FROM raw_materials WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomMaterial(id: String)

    @Query("SELECT * FROM glaze_recipes ORDER BY isPinned DESC, updatedAtEpochMs DESC")
    fun observeRecipes(): Flow<List<GlazeRecipeEntity>>

    @Query("SELECT * FROM glaze_recipes")
    suspend fun getAllRecipesOnce(): List<GlazeRecipeEntity>

    @Query("SELECT COUNT(*) FROM glaze_recipes")
    suspend fun countRecipes(): Int

    @Upsert
    suspend fun upsertRecipes(items: List<GlazeRecipeEntity>)

    @Upsert
    suspend fun upsertRecipe(item: GlazeRecipeEntity)

    @Query("DELETE FROM glaze_recipes WHERE id = :id")
    suspend fun deleteRecipe(id: String)

    @Query("SELECT * FROM kiln_schedules ORDER BY firedAtEpochMs DESC")
    fun observeSchedules(): Flow<List<KilnScheduleEntity>>

    @Query("SELECT COUNT(*) FROM kiln_schedules")
    suspend fun countSchedules(): Int

    @Upsert
    suspend fun upsertSchedules(items: List<KilnScheduleEntity>)

    @Upsert
    suspend fun upsertSchedule(item: KilnScheduleEntity)

    @Query("DELETE FROM kiln_schedules WHERE id = :id")
    suspend fun deleteSchedule(id: String)

    @Query("SELECT * FROM test_tiles ORDER BY createdAtEpochMs DESC")
    fun observeTestTiles(): Flow<List<TestTileEntity>>

    @Upsert
    suspend fun upsertTestTile(item: TestTileEntity)

    @Query("DELETE FROM test_tiles WHERE id = :id")
    suspend fun deleteTestTile(id: String)

    @Query("SELECT * FROM ai_diagnoses ORDER BY createdAtEpochMs DESC LIMIT 20")
    fun observeAiDiagnoses(): Flow<List<AiDiagnosisEntity>>

    @Upsert
    suspend fun upsertAiDiagnosis(item: AiDiagnosisEntity)
}
