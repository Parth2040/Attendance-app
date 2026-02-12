package com.meet.attenadmin.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.PrimaryKey
import java.util.Calendar


@Entity(
    tableName = "historyTb",
    foreignKeys = [ForeignKey(entity = SubjectEntity::class, parentColumns = ["id"], childColumns = ["classId"], onDelete = CASCADE)]
)
class HistoryEntity (
    @PrimaryKey(autoGenerate = true)
    var id:Long,
    @ColumnInfo(name = "classId", index = true)
    var classId: Long,
    var done:ArrayList<String>?,
    var donef:ArrayList<String>?,
    var remain:ArrayList<String>?,
    var isPractical:Boolean,
    val isBatch2:Boolean?,
    @ColumnInfo(name = "dateNtime")
    var dateNtime: Calendar,
    var points:Int = 1,
    var uid:ArrayList<String>?,
    var name:ArrayList<String>?,
    // Roll numbers the teacher has not marked yet (neutral). done = present, remain = absent.
    var unmarked:ArrayList<String>? = ArrayList()
)

