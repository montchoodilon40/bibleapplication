package com.example.bibleapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [BookEntity::class, VerseEntity::class, VerseFts::class],
    version = 1,
    exportSchema = true
)
abstract class BibleDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao

    companion object {
        const val ASSET_NAME = "bible.db"

        fun create(context: Context, databaseName: String = ASSET_NAME): BibleDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                BibleDatabase::class.java,
                databaseName
            ).createFromAsset(ASSET_NAME).build()
    }
}
