package com.meet.attenadmin.editGroup

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meet.attenadmin.RollOrder
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.database.SubjectEntity
import kotlinx.coroutines.launch

/** Holds the subject being added or edited. Everything is saved to the local Room database. */
class EditModel: ViewModel() {

    var id = 0L
    var subject = ""
    var sem = ""
    var div = ""
    var hasTheory = false
    var hasPractical = false
    var hasBatch2 = false
    var bat1 = ArrayList<String>()
    var bat2 = ArrayList<String>()
    var isEdit = false
    var lastAddedRoll:String? = null

    var isShare = true
    // "points" in the database = hours per session, used to weigh attendance
    var theoryPts = 1
    var pracPts = 1

    var editedEntity:SubjectEntity? = null

    lateinit var forNext:ClassEdit.ForNext

    val studentCount: Int get() = bat1.size + bat2.size

    fun save(applicationContext: Context) {
        bat1.sortWith(RollOrder)
        bat2.sortWith(RollOrder)
        val b2 = if(!hasBatch2 || bat2.size==0) null else bat2
        val e = SubjectEntity(id,subject,sem,div,bat1,b2,hasPractical,theoryPts,pracPts,isShare,hasTheory)
        viewModelScope.launch {
            if(isEdit) {
                AppDB.getInstance(applicationContext).subjectDAO().updateSubject(e)
            }
            else{
                AppDB.getInstance(applicationContext).subjectDAO().addSubject(e)
            }
        }
    }

    /**
     * Makes the class have [count] students.
     * New subject: roll numbers 1..count (split in half when batches are on).
     * Existing subject with fewer students: adds the next numbers.
     * Returns a message when students would have to be removed by hand.
     */
    fun applyStudentCount(count: Int): String? {
        val total = studentCount
        when {
            total == 0 -> {
                val rolls = (1..count).map { it.toString() }
                if (hasBatch2 && count > 1) {
                    val half = (count + 1) / 2
                    bat1.addAll(rolls.take(half))
                    bat2.addAll(rolls.drop(half))
                } else {
                    bat1.addAll(rolls)
                }
            }
            count > total -> {
                val all = HashSet(bat1 + bat2)
                var next = (bat1 + bat2).mapNotNull { it.toIntOrNull() }.maxOrNull() ?: total
                val target = if (hasBatch2 && bat2.isNotEmpty()) bat2 else bat1
                repeat(count - total) {
                    next++
                    while (all.contains(next.toString())) next++
                    all.add(next.toString())
                    target.add(next.toString())
                }
            }
            count < total -> return "This subject already has $total students. Swipe a roll number to the left on the next screen to remove it."
        }
        lastAddedRoll = (bat1 + bat2).sortedWith(RollOrder).lastOrNull()
        return null
    }

    /** Turning batches on splits the class in half; turning them off merges everyone into one list. */
    fun setBatches(on: Boolean) {
        hasBatch2 = on
        val all = ArrayList(bat1 + bat2)
        all.sortWith(RollOrder)
        bat1.clear()
        bat2.clear()
        if (on && all.size > 1) {
            val half = (all.size + 1) / 2
            bat1.addAll(all.take(half))
            bat2.addAll(all.drop(half))
        } else {
            bat1.addAll(all)
        }
    }

    suspend fun setEdit(id:Long, context: Context){
        isEdit = true
        this.id = id
        val myDb = AppDB.getInstance(context).subjectDAO()
        editedEntity = myDb.getSubject(id)
        subject = editedEntity!!.subName
        sem = editedEntity!!.sem
        div = editedEntity!!.div
        bat1 = ArrayList(editedEntity!!.bat1)
        bat2 = ArrayList(editedEntity!!.bat2 ?: ArrayList())
        hasBatch2 = editedEntity!!.bat2 != null
        hasPractical = editedEntity!!.hasPractical
        hasTheory = editedEntity!!.hasTheory
        theoryPts = editedEntity!!.theoryPoints
        pracPts = editedEntity!!.practicalPoints ?: 1
        isShare = editedEntity!!.share
    }
}
