package com.example.thenewsapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ArticleEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ArticleDatabase : RoomDatabase() {
    abstract fun getArticleDao(): ArticleDao

    companion object {
        @Volatile
        private var instance: ArticleDatabase? = null
        private val LOCK = Any()
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS articles_new (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        author TEXT,
                        content TEXT,
                        description TEXT,
                        publishedAt TEXT,
                        source TEXT,
                        title TEXT,
                        url TEXT,
                        urlToImage TEXT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO articles_new (
                        id,
                        author,
                        content,
                        description,
                        publishedAt,
                        source,
                        title,
                        url,
                        urlToImage
                    )
                    SELECT
                        id,
                        author,
                        content,
                        description,
                        publishedAt,
                        source,
                        title,
                        url,
                        urlToImage
                    FROM articles
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE articles")
                db.execSQL("ALTER TABLE articles_new RENAME TO articles")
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
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
