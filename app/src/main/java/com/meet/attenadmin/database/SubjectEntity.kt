package com.meet.attenadmin.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "subjectTb"
)
class SubjectEntity (
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id:Long,
    val subName:String,
    val sem:String,
    val div:String,
    val bat1:ArrayList<String>,
    val bat2:ArrayList<String>?,
    val hasPractical:Boolean,
    val theoryPoints:Int = 1,
    val practicalPoints:Int? = null,
    val share:Boolean = true,
    // false when the subject only has practical sessions
    @ColumnInfo(defaultValue = "1")
    val hasTheory:Boolean = true
)