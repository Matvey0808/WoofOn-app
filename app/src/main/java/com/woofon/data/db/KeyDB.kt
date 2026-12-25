package com.woofon.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.woofon.data.db.dao.KeyDao
import com.woofon.data.models.KeyModel

@Database(
    version = 1,
    entities = [(KeyModel::class)]
)
abstract class KeyDatabase : RoomDatabase() {
    abstract fun getKeyDao(): KeyDao

    companion object {
        @Volatile
        private var INSTANCE: KeyDatabase? = null

        fun getInstance(context: Context): KeyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KeyDatabase::class.java,
                    "keys"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
