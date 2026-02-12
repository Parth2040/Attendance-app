package com.meet.attenadmin

import android.content.Context
import android.database.DatabaseUtils
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.meet.attenadmin.database.AppDB
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Backup = a copy of the local database file (all subjects and attendance).
 * The teacher picks where it goes (phone storage, Google Drive, ...) through the system file picker.
 */
object Backup {
    private const val DB_NAME = "admin.db"
    private const val DB_VERSION = 5

    class Summary(val subjects: Long, val sessions: Long)

    fun suggestedName(): String =
        "AttenAdmin-backup-" + SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date()) + ".db"

    /** Writes a full copy of the database to [uri]. */
    suspend fun export(context: Context, uri: Uri) = withContext(Dispatchers.IO) {
        // Move everything from the write-ahead log into the main file so one file holds all the data
        AppDB.getInstance(context).openHelper.writableDatabase
            .query("PRAGMA wal_checkpoint(FULL)").use { it.moveToFirst() }
        val dbFile = context.getDatabasePath(DB_NAME)
        val out = context.contentResolver.openOutputStream(uri, "w") ?: throw IOException("Could not open the file")
        out.use { o -> dbFile.inputStream().use { it.copyTo(o) } }
    }

    private fun staged(context: Context) = File(context.cacheDir, "restore.db")

    /**
     * Copies the picked file into the app and checks that it is an Atten Admin backup.
     * Returns what it contains, or throws IllegalArgumentException with a message for the teacher.
     */
    suspend fun check(context: Context, uri: Uri): Summary = withContext(Dispatchers.IO) {
        val tmp = staged(context)
        cleanup(tmp)
        val input = context.contentResolver.openInputStream(uri) ?: throw IllegalArgumentException("Could not open the file")
        input.use { i -> tmp.outputStream().use { i.copyTo(it) } }

        val header = ByteArray(15)
        val read = tmp.inputStream().use { it.read(header) }
        if (read < 15 || String(header, Charsets.US_ASCII) != "SQLite format 3") {
            cleanup(tmp)
            throw IllegalArgumentException("This is not an Atten Admin backup file.")
        }
        try {
            SQLiteDatabase.openDatabase(tmp.path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
                if (db.version < 1 || db.version > DB_VERSION) {
                    throw IllegalArgumentException("This backup was made by a different version of the app.")
                }
                for (table in listOf("subjectTb", "historyTb")) {
                    val found = DatabaseUtils.longForQuery(db,
                        "SELECT count(*) FROM sqlite_master WHERE type='table' AND name=?", arrayOf(table))
                    if (found == 0L) throw IllegalArgumentException("This is not an Atten Admin backup file.")
                }
                Summary(
                    DatabaseUtils.queryNumEntries(db, "subjectTb"),
                    DatabaseUtils.queryNumEntries(db, "historyTb")
                )
            }
        } catch (e: IllegalArgumentException) {
            cleanup(tmp); throw e
        } catch (e: Exception) {
            cleanup(tmp); throw IllegalArgumentException("This backup file is damaged or not supported.")
        }
    }

    /** Replaces the app's data with the file checked by [check]. Restart the app afterwards. */
    suspend fun replaceData(context: Context) = withContext(Dispatchers.IO) {
        val tmp = staged(context)
        if (!tmp.exists()) throw IOException("Backup file is missing")
        AppDB.getInstance(context).close()
        AppDB.destroyInstance()
        val dbFile = context.getDatabasePath(DB_NAME)
        File(dbFile.path + "-wal").delete()
        File(dbFile.path + "-shm").delete()
        tmp.copyTo(dbFile, overwrite = true)
        cleanup(tmp)
    }

    fun discardChecked(context: Context) = cleanup(staged(context))

    private fun cleanup(tmp: File) {
        tmp.delete()
        File(tmp.path + "-wal").delete()
        File(tmp.path + "-shm").delete()
        File(tmp.path + "-journal").delete()
    }
}
