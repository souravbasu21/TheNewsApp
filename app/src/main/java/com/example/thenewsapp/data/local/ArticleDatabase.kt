package com.example.thenewsapp.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ArticleEntity::class],
    version = 5,
    exportSchema = false
)
abstract class ArticleDatabase : RoomDatabase() {
    abstract fun getArticleDao(): ArticleDao

    companion object {
        @Volatile
        private var instance: ArticleDatabase? = null
        private val LOCK = Any()

        private fun createLeanArticlesTable(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS articles_new (
                    url TEXT NOT NULL PRIMARY KEY,
                    description TEXT,
                    publishedAt TEXT,
                    sourceName TEXT,
                    title TEXT,
                    urlToImage TEXT,
                    savedAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
        }

        private fun copyLegacyArticles(db: SupportSQLiteDatabase) {
            db.query(
                "SELECT description, publishedAt, source, title, url, urlToImage FROM articles"
            ).use { cursor ->
                val descriptionIndex = cursor.getColumnIndex("description")
                val publishedAtIndex = cursor.getColumnIndex("publishedAt")
                val sourceIndex = cursor.getColumnIndex("source")
                val titleIndex = cursor.getColumnIndex("title")
                val urlIndex = cursor.getColumnIndex("url")
                val urlToImageIndex = cursor.getColumnIndex("urlToImage")

                while (cursor.moveToNext()) {
                    val url = cursor.getNullableString(urlIndex)
                    if (url.isNullOrBlank()) continue

                    val values = ContentValues().apply {
                        put("url", url)
                        put("description", cursor.getNullableString(descriptionIndex))
                        put("publishedAt", cursor.getNullableString(publishedAtIndex))
                        put("sourceName", cursor.getNullableString(sourceIndex).toSourceName())
                        put("title", cursor.getNullableString(titleIndex))
                        put("urlToImage", cursor.getNullableString(urlToImageIndex))
                        put("savedAt", System.currentTimeMillis())
                    }
                    db.insert("articles_new", SQLiteDatabase.CONFLICT_REPLACE, values)
                }
            }
        }

        private fun android.database.Cursor.getNullableString(index: Int): String? {
            return if (index >= 0 && !isNull(index)) getString(index) else null
        }

        private fun String?.toSourceName(): String? {
            if (isNullOrBlank()) return null
            val nameMarker = "\"name\":\""
            val nameStart = indexOf(nameMarker)
            if (nameStart == -1) return this

            val valueStart = nameStart + nameMarker.length
            val valueEnd = indexOf('"', startIndex = valueStart)
            return if (valueEnd > valueStart) substring(valueStart, valueEnd) else this
        }

        private fun replaceArticlesTable(db: SupportSQLiteDatabase) {
            db.execSQL("DROP TABLE articles")
            db.execSQL("ALTER TABLE articles_new RENAME TO articles")
        }

        private val MIGRATION_1_5 = object : Migration(1, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createLeanArticlesTable(db)
                copyLegacyArticles(db)
                replaceArticlesTable(db)
            }
        }

        private val MIGRATION_2_5 = object : Migration(2, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createLeanArticlesTable(db)
                copyLegacyArticles(db)
                replaceArticlesTable(db)
            }
        }

        private val MIGRATION_3_5 = object : Migration(3, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                createLeanArticlesTable(db)
                copyLegacyArticles(db)
                replaceArticlesTable(db)
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE articles ADD COLUMN savedAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE articles SET savedAt = ${System.currentTimeMillis()} WHERE savedAt = 0")
            }
        }

        operator fun invoke(context: Context) = instance ?: synchronized(LOCK) {
            instance ?: createDatabase(context).also {
                instance = it
            }
        }

        private fun createDatabase(context: Context) =
            Room.databaseBuilder(
                context.applicationContext,
                ArticleDatabase::class.java,
                "article_db.db"
            )
                .addMigrations(MIGRATION_1_5, MIGRATION_2_5, MIGRATION_3_5, MIGRATION_4_5)
                .build()
    }
}
