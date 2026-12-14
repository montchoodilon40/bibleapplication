package com.example.bibleapplication.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [BookEntity::class, VerseEntity::class, VerseFts::class],
    version = 2,
    exportSchema = true
)
abstract class BibleDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao

    companion object {
        const val ASSET_NAME = "bible.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TRIGGER IF EXISTS room_fts_content_sync_verse_fts_BEFORE_UPDATE")
                db.execSQL("DROP TRIGGER IF EXISTS room_fts_content_sync_verse_fts_BEFORE_DELETE")
                db.execSQL("DROP TRIGGER IF EXISTS room_fts_content_sync_verse_fts_AFTER_UPDATE")
                db.execSQL("DROP TRIGGER IF EXISTS room_fts_content_sync_verse_fts_AFTER_INSERT")
                db.execSQL("DROP TABLE IF EXISTS verse_fts")
                db.execSQL(
                    "CREATE VIRTUAL TABLE verse_fts USING FTS4(" +
                        "text TEXT NOT NULL, content=verses, " +
                        "tokenize=unicode61 \"remove_diacritics=1\")"
                )
                db.execSQL(
                    "CREATE TRIGGER room_fts_content_sync_verse_fts_BEFORE_UPDATE " +
                        "BEFORE UPDATE ON verses BEGIN " +
                        "DELETE FROM verse_fts WHERE docid=OLD.rowid; END"
                )
                db.execSQL(
                    "CREATE TRIGGER room_fts_content_sync_verse_fts_BEFORE_DELETE " +
                        "BEFORE DELETE ON verses BEGIN " +
                        "DELETE FROM verse_fts WHERE docid=OLD.rowid; END"
                )
                db.execSQL(
                    "CREATE TRIGGER room_fts_content_sync_verse_fts_AFTER_UPDATE " +
                        "AFTER UPDATE ON verses BEGIN " +
                        "INSERT INTO verse_fts(docid, text) VALUES (NEW.rowid, NEW.text); END"
                )
                db.execSQL(
                    "CREATE TRIGGER room_fts_content_sync_verse_fts_AFTER_INSERT " +
                        "AFTER INSERT ON verses BEGIN " +
                        "INSERT INTO verse_fts(docid, text) VALUES (NEW.rowid, NEW.text); END"
                )
                db.execSQL("INSERT INTO verse_fts(verse_fts) VALUES ('rebuild')")
            }
        }

        fun create(context: Context, databaseName: String = ASSET_NAME): BibleDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                BibleDatabase::class.java,
                databaseName
            )
                .createFromAsset(ASSET_NAME)
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
