package com.meet.attenadmin.database

import androidx.room.*

@Dao
interface SubjectDAO {
    @Insert
    suspend fun addSubject(subjectEntity: SubjectEntity)

    @Update
    suspend fun updateSubject(subjectEntity: SubjectEntity)

    @Delete
    suspend fun deleteSubject(subjectEntity: SubjectEntity)

//    @RawQuery
//    fun getSubject1(query: SupportSQLiteQuery):SubjectEntity

    @Ignore
    @Query("select bat1 as ArrayList from subjectTb where id = :subjectId")
    suspend fun getBatch1(subjectId: Long):String

    @Ignore
    @Query("select bat2 as ArrayList from subjectTb where id = :subjectId")
    suspend fun getBatch2(subjectId: Long):String?

    data class SubjectHome(
        val id:Long,   // class id
        val sem:String,
        val div:String,
        val subName:String,
        val hasPractical:Boolean,
        val bat2:ArrayList<String>?,
        val hasTheory:Boolean = true
        )
    @Query("Select subName,id,sem,div,hasPractical,bat2,hasTheory from subjectTb")
    suspend fun getAllSubjectNamesId(): List<SubjectHome>

    @Query("Select * from subjectTb")
    suspend fun getAllSubjects(): List<SubjectEntity>

    @Query("Select * from subjectTb where id = :id")
    suspend fun getSubject(id:Long):SubjectEntity

    @Query("Select theoryPoints from subjectTb where id = :id")
    suspend fun getTheoryPoints(id:Long):Int

    @Query("Select practicalPoints from subjectTb where id = :id")
    suspend fun getPracticalPoints(id:Long):Int

    @Query("DELETE FROM subjectTb")
    fun deleteAllUsers()

    @Query("Select subName from subjectTb where id = :id")
    fun getSubName(id:Long):String
}