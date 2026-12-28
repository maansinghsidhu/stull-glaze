package com.northfield.stullglaze.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RawMaterialEntity::class,
        GlazeRecipeEntity::class,
        KilnScheduleEntity::class,
        TestTileEntity::class,
        AiDiagnosisEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class StullDatabase : RoomDatabase() {
    abstract fun stullDao(): StullDao

    companion object {
        @Volatile
        private var instance: StullDatabase? = null

        fun getInstance(context: Context): StullDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StullDatabase::class.java,
                    "stull_glaze.db",
                ).build().also { instance = it }
            }
    }
}
