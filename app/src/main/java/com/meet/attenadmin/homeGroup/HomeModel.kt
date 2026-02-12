package com.meet.attenadmin.homeGroup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.meet.attenadmin.RollOrder
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.database.DBConverter
import com.meet.attenadmin.database.HistoryEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Calendar

/**
 * Holds one attendance session. Every roll number is in exactly one state:
 *  - present  -> historyEntity.done   (everyone starts here)
 *  - absent   -> historyEntity.remain
 *  - neutral  -> historyEntity.unmarked (only in older records; not counted in percentages)
 * Tapping a card toggles present <-> absent. Everything is stored locally in the Room database.
 */
class HomeModel : ViewModel(){
    var current = ArrayList<String>()
    var isLastSplitAbsent = false
    var historyEntity: HistoryEntity? = null
    var isEdit = false

    lateinit var db: AppDB

    private var newSave = true
    private var discarded = false

    // Database writes run one after another (insert -> updates -> delete) and are not cancelled
    // when the screen closes, so the last save always reaches the database.
    private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dbLock = Mutex()

    private val present: ArrayList<String> get() = historyEntity!!.done!!
    private val absent: ArrayList<String> get() = historyEntity!!.remain!!

    /** Writes the session to the database. A new session is inserted the first time, then updated. */
    fun saveToHistory(): Job? {
        if (discarded) return null
        val h = historyEntity ?: return null
        h.unmarked = ArrayList(current.filter { it !in present && it !in absent })
        val insert = newSave && !isEdit
        newSave = false
        val copy = snapshot(h)
        return dbScope.launch {
            dbLock.withLock {
                val dao = db.historyDAO()
                if (insert) {
                    dao.addHistory(copy)
                    h.id = dao.getLatestId()
                } else {
                    copy.id = h.id
                    dao.updateHistory(copy)
                }
            }
        }
    }

    /** Saves and waits until the write is finished. */
    suspend fun saveNow() {
        saveToHistory()?.join()
    }

    /** Removes this session from the database and stops any further saving. */
    fun deleteThisRecord(): Job {
        discarded = true
        return dbScope.launch {
            dbLock.withLock {
                val h = historyEntity ?: return@withLock
                if (h.id != 0L) db.historyDAO().deleteHistory(h)
            }
        }
    }

    // A copy, so the database thread never reads lists that are being changed by taps
    private fun snapshot(h: HistoryEntity) = HistoryEntity(
        h.id, h.classId,
        ArrayList(h.done ?: ArrayList()),
        ArrayList(h.donef ?: ArrayList()),
        ArrayList(h.remain ?: ArrayList()),
        h.isPractical, h.isBatch2,
        h.dateNtime.clone() as Calendar,
        h.points,
        h.uid?.let { ArrayList(it) },
        h.name?.let { ArrayList(it) },
        ArrayList(h.unmarked ?: ArrayList())
    )

    /** false = present, true = absent, null = not marked */
    fun stateOf(roll: String): Boolean? = when (roll) {
        in present -> false
        in absent -> true
        else -> null
    }

    /** Toggles a roll number: present -> absent -> present. Returns the new state. */
    fun cycle(roll: String): Boolean? {
        val next = when (stateOf(roll)) {
            false -> {
                present.remove(roll)
                absent.add(roll)
                true
            }
            else -> {
                absent.remove(roll)
                present.add(roll)
                false
            }
        }
        saveToHistory()
        if (::forCounting.isInitialized) forCounting.updateCNT()
        return next
    }

    fun hasAnyMarked(): Boolean = present.isNotEmpty() || absent.isNotEmpty()

    fun totalPresents(): Int = current.count { it in present }
    fun totalAbsents(): Int = current.count { it in absent }
    fun totalUnmarked(): Int = current.size - totalPresents() - totalAbsents()

//    Sharing Rolls
    fun strAbsents(): String = current.filter { it in absent }.joinToString("") { "$it, " }
    fun strPresents(): String = current.filter { it in present }.joinToString("") { "$it, " }
    fun strAll(): String = current.joinToString("") { "$it, " }

    suspend fun setEditing(transId: Long) {
        isEdit = true
        val h = db.historyDAO().getHistoryOf(transId)

        // Older records may hold Bluetooth-marked students in "donef"; treat them as present.
        val presentRolls = ArrayList<String>(h.done ?: ArrayList())
        h.donef?.forEach { if (it !in presentRolls) presentRolls.add(it) }
        h.done = presentRolls
        h.donef = ArrayList()
        h.uid = ArrayList()
        h.name = ArrayList()
        h.remain = h.remain ?: ArrayList()
        h.unmarked = h.unmarked ?: ArrayList()
        historyEntity = h

        current.clear()
        current.addAll(h.done!!)
        current.addAll(h.remain!!.filter { it !in current })
        current.addAll(h.unmarked!!.filter { it !in current })
        current.sortWith(RollOrder)
    }

    /** [defaultState]: false = everyone present, true = everyone absent, null = everyone unmarked */
    suspend fun setNew(historyEntity: HistoryEntity, defaultState: Boolean?) {
        historyEntity.done = historyEntity.done ?: ArrayList()
        historyEntity.donef = historyEntity.donef ?: ArrayList()
        historyEntity.remain = historyEntity.remain ?: ArrayList()
        historyEntity.unmarked = historyEntity.unmarked ?: ArrayList()
        this.historyEntity = historyEntity
        current =  if (historyEntity.isBatch2 == null) {
            val c = ArrayList<String>()
            val b1 = db.subjectDAO().getBatch1(historyEntity.classId)
            val b2 = db.subjectDAO().getBatch2(historyEntity.classId)
            val a1 = (DBConverter().convertStringToArray(b1))
            val a2 = (DBConverter().convertStringToArray(b2))
            c.addAll(a1!!)
            c.addAll(a2 ?: ArrayList())
            c.sortWith(RollOrder)
            c
        }  else if (historyEntity.isBatch2) {
            DBConverter().convertStringToArray(
                db.subjectDAO().getBatch2(historyEntity.classId)
            )!!
        } else {
            DBConverter().convertStringToArray(
                db.subjectDAO().getBatch1(historyEntity.classId)
            )!!
        }

        when (defaultState) {
            false -> present.addAll(current)
            true -> absent.addAll(current)
            null -> {}
        }

        saveToHistory()
    }

    // Interface to update the counts on screen
    interface ForCounting {
        fun updateCNT()
    }
    lateinit var forCounting: ForCounting
}
