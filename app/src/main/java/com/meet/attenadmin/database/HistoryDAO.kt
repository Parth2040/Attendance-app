package com.meet.attenadmin.database

import androidx.room.*
import androidx.sqlite.db.SimpleSQLiteQuery
import java.util.Calendar

@Dao
interface HistoryDAO {

    @Insert
    suspend fun addHistory(historyEntity: HistoryEntity)

    @Update
    suspend fun updateHistory(historyEntity: HistoryEntity)

    @Delete
    suspend fun deleteHistory(historyEntity: HistoryEntity)

//    @Query("Select * from historyTb order by id desc")
//    suspend fun getAllHistory(): List<HistoryEntity>

    data class HistoryHistory(
        val id:Long,
        val classId: Int,
        val isPractical:Boolean,
        val isBatch2:Boolean?,
        val dateNtime: Calendar,
        val subName:String,
        val sem:String?,
        val div:String?,
    )
    @Query("select historyTb.id,historyTb.classId,historyTb.isPractical,historyTb.isBatch2,historyTb.dateNtime,subjectTb.subName,subjectTb.sem,subjectTb.div from historyTb INNER JOIN subjectTb ON historyTb.classId=subjectTb.id order by historyTb.dateNtime desc LIMIT 10 OFFSET :offset")
    suspend fun getTransactions(offset:Int): List<HistoryHistory>

    @Query("select * from historyTb where id=:id")
    suspend fun getHistoryOf(id:Long):HistoryEntity

    @Query("Select id from historyTb order by id desc limit 1")
    suspend fun getLatestId():Long

//    @Query("Select * from historyTb where classId = :sub")
    @RawQuery
    suspend fun getHistorySave(simpleSQLiteQuery: SimpleSQLiteQuery):List<HistoryEntity>

    data class MyRollStatus(val theoryTotal: Int, val practicalTotal: Int, var theoryPresent: Int, var practicalPresent: Int)
    // Roll lists are stored as "1__,__2__,__10". Wrapping both sides in the separator makes the match exact,
    // so roll "1" no longer matches "10", "11", "21"...
    @Query("""
    SELECT
        COALESCE(SUM(CASE WHEN isPractical = 0 AND (instr('__,__' || COALESCE(remain, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0 OR instr('__,__' || COALESCE(done, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0 OR instr('__,__' || COALESCE(donef, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0) THEN points ELSE 0 END), 0) AS theoryTotal,
        COALESCE(SUM(CASE WHEN isPractical = 1 AND (instr('__,__' || COALESCE(remain, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0 OR instr('__,__' || COALESCE(done, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0 OR instr('__,__' || COALESCE(donef, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0) THEN points ELSE 0 END), 0) AS practicalTotal,
        COALESCE(SUM(CASE WHEN isPractical = 0 AND (instr('__,__' || COALESCE(done, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0 OR instr('__,__' || COALESCE(donef, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0) THEN points ELSE 0 END), 0) AS theoryPresent,
        COALESCE(SUM(CASE WHEN isPractical = 1 AND (instr('__,__' || COALESCE(done, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0 OR instr('__,__' || COALESCE(donef, '') || '__,__', '__,__' || :rollNumber || '__,__') > 0) THEN points ELSE 0 END), 0) AS practicalPresent
    FROM historyTb
    WHERE classId = :SubId
    """)
    suspend fun getPresentAbsentCnt(SubId:Long,rollNumber:String):MyRollStatus

    @Query("DELETE FROM historyTb")
    suspend fun deleteAllUsers()

    @Query("Select dateNtime from historyTb where classId=:cid order by dateNtime asc limit 1")
    suspend fun getOldestDate(cid: kotlin.Long): Calendar?
}