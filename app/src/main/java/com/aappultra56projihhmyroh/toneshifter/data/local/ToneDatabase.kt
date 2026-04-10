package com.aappultra56projihhmyroh.toneshifter.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ToneShiftEntity::class], version = 1, exportSchema = false)
abstract class ToneDatabase : RoomDatabase() {
    abstract fun toneShiftDao(): ToneShiftDao

    companion object {
        @Volatile
        private var INSTANCE: ToneDatabase? = null

        fun getDatabase(context: Context): ToneDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ToneDatabase::class.java,
                    "tone_shifter_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}