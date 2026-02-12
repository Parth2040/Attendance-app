package com.meet.attenadmin.homeGroup

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.getkeepsafe.taptargetview.TapTarget
import com.getkeepsafe.taptargetview.TapTargetSequence
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.meet.attenadmin.*
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.database.HistoryEntity
import com.meet.attenadmin.databinding.ActivityHomeBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*


class Home : AppCompatActivity() {

    private val viewModel: HomeModel by viewModels()

    private var lastChipId:Int = 0
    private lateinit var binding:ActivityHomeBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        DynamicColors.applyToActivityIfAvailable(this)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        viewModel.db = AppDB.getInstance(applicationContext)

        //INTENTS
        if(viewModel.historyEntity == null){
            if(intent.extras?.getBoolean("edit")!!){
                viewModel.viewModelScope.launch {
                    viewModel.setEditing(intent.getLongExtra("transactionId", -1))
                    binding.editLay.visibility = View.VISIBLE
                    val subject = viewModel.db.subjectDAO().getSubject(viewModel.historyEntity!!.classId)
                    binding.typeRow.visibility = if (subject.hasTheory && subject.hasPractical) View.VISIBLE else View.GONE
                    val hm = viewModel.historyEntity?.dateNtime!!
                    val timeFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                    binding.date.text = dateFormat.format(hm.time)
                    binding.time.text = timeFormat.format(hm.time)
                    binding.pointsScore.text = viewModel.historyEntity?.points.toString()
                    binding.toggleButton2.check(if (viewModel.historyEntity?.isPractical!!) binding.prac.id else binding.theory.id)
                    binding.batchChip.text = if (viewModel.historyEntity?.isBatch2 == null) "Everyone" else if (viewModel.historyEntity?.isBatch2!!) "Batch 2" else "Batch 1"

                    binding.batchChip.setOnClickListener {
                        Toast.makeText(
                            this@Home,
                            "Batch can't change",
                            Toast.LENGTH_SHORT
                        ).show() }
                    binding.theory.setOnClickListener {
                        viewModel.historyEntity?.isPractical = binding.toggleButton2.checkedButtonId == binding.prac.id
                    }
                    binding.prac.setOnClickListener {
                        viewModel.historyEntity?.isPractical = binding.toggleButton2.checkedButtonId == binding.prac.id
                    }
                    binding.subTheory.setOnClickListener {
                        if(binding.pointsScore.text == "1"){
                            Toast.makeText(this@Home, "Minimum is 1", Toast.LENGTH_SHORT).show()
                            return@setOnClickListener
                        }
                        viewModel.historyEntity?.points = binding.pointsScore.text.toString().toInt() - 1
                        binding.pointsScore.text = viewModel.historyEntity?.points.toString()
                    }
                    binding.addTheory.setOnClickListener {
                        if(binding.pointsScore.text == "9"){
                            Toast.makeText(this@Home, "Maximum is 9", Toast.LENGTH_SHORT).show()
                            return@setOnClickListener
                        }
                        viewModel.historyEntity?.points = binding.pointsScore.text.toString().toInt() + 1
                        binding.pointsScore.text = viewModel.historyEntity?.points.toString()
                    }
                    binding.time.setOnClickListener {
                        val timePicker = MaterialTimePicker.Builder()
                            .setTimeFormat(TimeFormat.CLOCK_12H)
                            .setHour((hm.get(Calendar.HOUR_OF_DAY)))
                            .setMinute((hm.get(Calendar.MINUTE)))
                            .build()
                        timePicker.addOnPositiveButtonClickListener {
                            val selectedHour = timePicker.hour
                            val selectedMinute = timePicker.minute
                            hm.set(Calendar.HOUR_OF_DAY, selectedHour)
                            hm.set(Calendar.MINUTE, selectedMinute)
                            viewModel.historyEntity?.dateNtime = hm
                            binding.time.text = timeFormat.format(hm.time)
                        }
                        timePicker.show(supportFragmentManager, "tag")
                    }
                    binding.date.setOnClickListener {
                        val builder = MaterialDatePicker.Builder.datePicker()
                        builder.setSelection(hm.time.time)
                        val datePicker = builder.build()

                        datePicker.addOnPositiveButtonClickListener { selection ->
                            val cal = Calendar.getInstance()
                            cal.time = Date(selection)
                            hm.set(Calendar.DATE, cal.get(Calendar.DATE))
                            hm.set(Calendar.MONTH, cal.get(Calendar.MONTH))
                            hm.set(Calendar.YEAR, cal.get(Calendar.YEAR))
//                            println(hm.get(Calendar.MINUTE))
//                            println(hm.get(Calendar.HOUR_OF_DAY))
//                            println(hm.get(Calendar.SECOND))

                            binding.date.text = dateFormat.format(hm.time)
                        }

                        datePicker.show(supportFragmentManager, "tag")
                    }

                    binding.editLay.visibility = View.VISIBLE


                    applyChip(lastChipId)
                    updateCount()
                }
            }
            else{
                val id = intent.extras?.getLong("classId")!!
                val isPractical = intent.extras?.getBoolean("isPractical",false)!!
                val isBatch2 = intent.extras?.getBoolean("isBatch2",false)!!
                val isEveryone = intent.extras?.getBoolean("isEveryone",false)!!

                viewModel.viewModelScope.launch(Dispatchers.Default) {
                    viewModel.setNew(
                        HistoryEntity(0L,
                            id,
                            ArrayList(),
                            ArrayList(),ArrayList(),
                            isPractical,
                            if (isEveryone) null else isBatch2,
                            Calendar.getInstance(),
                            if(isPractical) viewModel.db.subjectDAO().getPracticalPoints(id) else viewModel.db.subjectDAO().getTheoryPoints(id),
                            ArrayList(),
                            ArrayList()
                        ),
                        false // everyone starts present
                    )
                    applyChip(lastChipId)
                    updateCount()
                }
            }

        }

//      MAKING THE UI

        lastChipId = binding.chipAll.id
//        applyChip(lastChipId)

        binding.chipGrp.setOnCheckedStateChangeListener { _, checkedIds ->
            lastChipId = checkedIds[0]
            applyChip(lastChipId)
        }
        binding.topAppBar.setNavigationOnClickListener { askToFinish() }
        binding.topAppBar.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.setting -> {
                    startActivity(Intent(this, Setting::class.java))
                    true
                }
                else -> false
            }
        }
        binding.floatingActionButton.setOnClickListener {

            val dialog = Dialog(this)
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            dialog.setContentView(R.layout.share_attendance)
            dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            dialog.setCancelable(false)

            val allRolls = dialog.findViewById<TextView>(R.id.allRolls)
            val absentRolls = dialog.findViewById<TextView>(R.id.absentRolls)
            val presentRolls = dialog.findViewById<TextView>(R.id.presentRolls)

            val allLay = dialog.findViewById<LinearLayout>(R.id.all)
            val presentLay = dialog.findViewById<LinearLayout>(R.id.present)
            val absentLay = dialog.findViewById<LinearLayout>(R.id.absent)

            allRolls.text = viewModel.strAll()
            absentRolls.text = viewModel.strAbsents()
            presentRolls.text = viewModel.strPresents()

            allLay.setOnClickListener {
                if (allRolls.text == "") {
                    Toast.makeText(this@Home, "This list is empty", Toast.LENGTH_SHORT).show()
                }
                else {
                    val calendar = Calendar.getInstance()
                    var text = allRolls.text.toString().replace(", ", "\n")
                    text += "\n*${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${
                        calendar.get(
                            Calendar.YEAR
                        )
                    }*\n"
                    text += "\uD83D\uDC46 Total Roll numbers"

                    val intent = Intent(Intent.ACTION_SEND)
                    intent.type = "text/plain"
                    intent.putExtra(Intent.EXTRA_TEXT, text)
                    startActivity(Intent.createChooser(intent, "Share roll numbers via"))
                }
            }
            presentLay.setOnClickListener {
                if (presentRolls.text == "") {
                    Toast.makeText(this@Home, "This list is empty", Toast.LENGTH_SHORT).show()
                }
                else {
                    val calendar = Calendar.getInstance()
                    var text = presentRolls.text.toString().replace(", ", "\n")
                    text += "\n*${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${
                        calendar.get(
                            Calendar.YEAR
                        )
                    }*\n"

                    text += "\uD83D\uDC46 Present Roll numbers in "

                    val intent = Intent(Intent.ACTION_SEND)
                    intent.type = "text/plain"
                    intent.putExtra(Intent.EXTRA_TEXT, text)
                    startActivity(Intent.createChooser(intent, "Share roll numbers via"))
                }
            }
            absentLay.setOnClickListener {
                if (absentRolls.text == "") {
                    Toast.makeText(this@Home, "This list is empty", Toast.LENGTH_SHORT).show()
                }
                else {
                    val calendar = Calendar.getInstance()
                    var text = absentRolls.text.toString().replace(", ", "\n")
                    text += "\n*${calendar.get(Calendar.DAY_OF_MONTH)}/${calendar.get(Calendar.MONTH) + 1}/${
                        calendar.get(
                            Calendar.YEAR
                        )
                    }*\n"
                    text += "\uD83D\uDC46 Absent Roll numbers in "

                    val intent = Intent(Intent.ACTION_SEND)
                    intent.type = "text/plain"
                    intent.putExtra(Intent.EXTRA_TEXT, text)
                    startActivity(Intent.createChooser(intent, "Share roll numbers via"))
                }
            }

            dialog.findViewById<TextView>(R.id.close).setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }

        viewModel.forCounting = object: HomeModel.ForCounting{
            override fun updateCNT() {
                updateCount()
            }
        }

        // Back and the Done button both show the summary before leaving
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { askToFinish() }
        } else {
            onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() { askToFinish() }
            })
        }
        binding.done.setOnClickListener { askToFinish() }

//        STARTING METHODS
        if(viewModel.isEdit){
            binding.floatDelete.setOnClickListener {
                MaterialAlertDialogBuilder(this@Home)
                    .setTitle("Delete ?")
                    .setIcon(R.drawable.warning)
                    .setCancelable(true)
                    .setMessage("Are you sure you want to delete.\nThis change is permanent.")
                    .setNeutralButton("Cancel") { _, _ ->}
                    .setNegativeButton("No") { _, _ -> }
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.viewModelScope.launch {
                            viewModel.deleteThisRecord()
                            finish()
                        }
                    }
                    .show()
            }
            binding.floatDelete.visibility = View.VISIBLE
        }
        updateCount()
            }
    /** Shows the session summary and lets the teacher save it, keep marking, or discard it. */
    private fun askToFinish() {
        if (viewModel.historyEntity == null) {
            finish()
            return
        }
        val present = viewModel.totalPresents()
        val absent = viewModel.totalAbsents()
        val unmarked = viewModel.totalUnmarked()
        val msg = StringBuilder("$present Present  ·  $absent Absent")
        if (unmarked > 0) msg.append("  ·  $unmarked not marked")
        msg.append("\n\n")
        msg.append(if (absent == 0) "Everyone is present." else "Absent: " + viewModel.strAbsents().trimEnd(',', ' '))

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(if (viewModel.isEdit) "Save changes?" else "Save attendance?")
            .setIcon(R.drawable.round_check_24)
            .setMessage(msg)
            .setCancelable(true)
            .setNegativeButton("Keep marking") { _, _ -> }
            .setPositiveButton("Save") { _, _ -> saveAndClose() }
        if (!viewModel.isEdit) dialog.setNeutralButton("Discard") { _, _ -> confirmDiscard() }
        dialog.show()
    }

    private fun saveAndClose() {
        lifecycleScope.launch {
            viewModel.saveNow()
            Toast.makeText(this@Home, if (viewModel.isEdit) "Changes saved" else "Attendance saved", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun confirmDiscard() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Discard this session?")
            .setIcon(R.drawable.warning)
            .setMessage("This attendance will not be saved.")
            .setNegativeButton("Cancel") { _, _ -> }
            .setPositiveButton("Discard") { _, _ ->
                viewModel.deleteThisRecord()
                Toast.makeText(this@Home, "Attendance discarded", Toast.LENGTH_SHORT).show()
                finish()
            }
            .show()
    }

    private fun applyChip(chipID : Int){
        when(chipID){
            binding.chipAll.id->{
                applyFragment(Solo())
            }
            binding.chipAbsent.id->{
                viewModel.isLastSplitAbsent = true
                applyFragment( Split())
            }
            binding.chipPresent.id->{
                viewModel.isLastSplitAbsent = false
                applyFragment( Split())
            }
        }
    }
    private fun applyFragment(fragment: Fragment){
        val ft = supportFragmentManager
            .beginTransaction()
            .replace(binding.main.id, fragment)
        ft.commit()
    }

    @SuppressLint("SetTextI18n")
    private fun updateCount(){
        runOnUiThread {
            if (viewModel.historyEntity == null) return@runOnUiThread
            val unmarked = viewModel.totalUnmarked()
            binding.chipAll.text = if (unmarked > 0) "${viewModel.current.size} Total · $unmarked not marked" else "${viewModel.current.size} Total"
            binding.chipAbsent.text = "${viewModel.totalAbsents()} Absent"
            binding.chipPresent.text = "${viewModel.totalPresents()} Present"
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.saveToHistory()
    }

    private fun intro(){
        val shared = getSharedPreferences("admin", Context.MODE_PRIVATE)
        if(shared.getBoolean("introHome",false)){
            return
        }

        TapTargetSequence(this)
            .targets(
                TapTarget.forView(binding.chipAbsent, "Separate Roll numbers", "Click to segregate all absent and present roll numbers separately")
                    .targetRadius(60)
                    .tintTarget(false)
                    .cancelable(false),
                TapTarget.forView(binding.floatingActionButton, "Share", "Easily share attendance record.")
                    .targetRadius(50)
                    .tintTarget(false)
                    .cancelable(false)

            )
            .listener(object : TapTargetSequence.Listener {
                // This listener will tell us when interesting(tm) events happen in regards
                // to the sequence
                override fun onSequenceFinish() {
                    shared.edit().putBoolean("introHome",true).apply()
                }

                override fun onSequenceStep(lastTarget: TapTarget, targetClicked: Boolean) {
                    // Perform action for the current target
                }

                override fun onSequenceCanceled(lastTarget: TapTarget) {
                    // Boo
                }
            }).start()
    }

}