package com.meet.attenadmin.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [HistoryEntity::class, SubjectEntity::class], version = 5  , exportSchema = false)
@TypeConverters(DBConverter::class)
abstract class AppDB : RoomDatabase(){

    abstract fun historyDAO() : HistoryDAO
    abstract fun subjectDAO() : SubjectDAO

    companion object{
        @Volatile
        private var INSTANCE: AppDB? = null

        private val migration1to2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE subjectTb ADD COLUMN theoryPoints INTEGER NOT NULL DEFAULT 1")
                database.execSQL("ALTER TABLE subjectTb ADD COLUMN practicalPoints INTEGER DEFAULT NULL")
                database.execSQL("ALTER TABLE subjectTb ADD COLUMN share INTEGER NOT NULL DEFAULT 1")
                database.execSQL("CREATE INDEX index_historyTb_classId ON historyTb (classId)")
                database.execSQL("ALTER TABLE historyTb ADD COLUMN points INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val migration2to3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("CREATE TABLE IF NOT EXISTS `subjectTb` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)")
                database.execSQL("CREATE TABLE IF NOT EXISTS `historyTb` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `classId` INTEGER NOT NULL, `done` TEXT, `donef` TEXT, `remain` TEXT, `isPractical` INTEGER NOT NULL, `isBatch2` INTEGER, `dateNtime` INTEGER NOT NULL, `points` INTEGER NOT NULL, FOREIGN KEY(`classId`) REFERENCES `subjectTb`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
                database.execSQL("CREATE INDEX IF NOT EXISTS `index_historyTb_classId` ON `historyTb` (`classId` ASC)")
                // Update the table schema by removing the unique constraint on dateNtime and making it non-null
                database.execSQL("CREATE TABLE IF NOT EXISTS `historyTb_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `classId` INTEGER NOT NULL, `done` TEXT, `donef` TEXT, `remain` TEXT, `isPractical` INTEGER NOT NULL, `isBatch2` INTEGER, `dateNtime` INTEGER NOT NULL, `points` INTEGER NOT NULL, FOREIGN KEY(`classId`) REFERENCES `subjectTb`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
                database.execSQL("INSERT INTO `historyTb_new` (`id`, `classId`, `done`, `donef`, `remain`, `isPractical`, `isBatch2`, `dateNtime`, `points`) SELECT `id`, `classId`, `done`, `donef`, `remain`, `isPractical`, `isBatch2`, `dateNtime`, `points` FROM `historyTb`")
                database.execSQL("DROP INDEX IF EXISTS `index_historyTb_classId`")
                database.execSQL("DROP TABLE IF EXISTS `historyTb`")
                database.execSQL("ALTER TABLE `historyTb_new` RENAME TO `historyTb`")
                database.execSQL("CREATE INDEX IF NOT EXISTS `index_historyTb_classId` ON `historyTb` (`classId` ASC)")
                database.execSQL("ALTER TABLE historyTb ADD COLUMN uid TEXT")
                database.execSQL("ALTER TABLE historyTb ADD COLUMN name TEXT")
            }
        }



        private val migration3to4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE historyTb ADD COLUMN unmarked TEXT")
            }
        }

        private val migration4to5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE subjectTb ADD COLUMN hasTheory INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun getInstance(context: Context): AppDB {
            if (INSTANCE == null) {
                synchronized(AppDB::class) {
                    INSTANCE = Room
                        .databaseBuilder(context.applicationContext, AppDB::class.java, "admin.db")
                        .allowMainThreadQueries()
                        .addMigrations(migration1to2)
                        .addMigrations(migration2to3)
                        .addMigrations(migration3to4)
                        .addMigrations(migration4to5)
                        .build()
                }
            }
            return INSTANCE!!
        }

        fun destroyInstance() {
            INSTANCE = null
        }

    }
}