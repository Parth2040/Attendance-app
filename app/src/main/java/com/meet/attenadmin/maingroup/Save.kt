package com.meet.attenadmin.maingroup

import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.sqlite.db.SimpleSQLiteQuery
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.database.HistoryEntity
import com.meet.attenadmin.database.SubjectEntity
import com.meet.attenadmin.databinding.FragmentSaveBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.*
import java.text.SimpleDateFormat
import java.util.*


class Save : Fragment() {
    private lateinit var binding:FragmentSaveBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSaveBinding.inflate(layoutInflater)
        return binding.root
    }
    private var selectedPos = -1

    private var firstDate:Calendar? = Calendar.getInstance()
    private var lastDate:Calendar? = Calendar.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //CODE LOGIC
        var sub: List<SubjectEntity>? = null
        lifecycleScope.launch {
            sub = AppDB.getInstance(requireActivity().applicationContext).subjectDAO()
                .getAllSubjects()
            if (sub?.isEmpty()!!) {
                binding.other.visibility = View.VISIBLE
            }
            else{
                binding.main.visibility = View.VISIBLE
            }
            val al = ArrayList<String>()
            for (i in sub!!) {
                al.add("${i.subName} ${i.sem} ${i.div}")
            }
            (binding.textField.editText as? MaterialAutoCompleteTextView)?.setSimpleItems(al.toTypedArray())
        }

        var constraints:CalendarConstraints = CalendarConstraints.Builder().build()

        binding.auto.setOnItemClickListener { _, _, i, _ ->
            selectedPos = i
            binding.filters.visibility = View.VISIBLE
            binding.button.visibility = View.VISIBLE
            binding.practical.visibility = if(sub?.get(selectedPos)?.hasPractical!! && sub?.get(selectedPos)?.hasTheory!!) View.VISIBLE else View.GONE
            binding.batch.visibility = if(sub?.get(selectedPos)?.bat2 != null) View.VISIBLE else View.GONE

            lifecycleScope.launch {
                val startDate = AppDB.getInstance(requireActivity()).historyDAO()
                    .getOldestDate(sub?.get(selectedPos)?.id!!)
//                println(startDate?.timeInMillis)

                if (startDate == null) {
                    binding.datetxt.visibility = View.GONE
                    binding.dateLay.visibility = View.GONE
                    firstDate = null
                    lastDate = null
                    return@launch
                }
                else{
                    binding.datetxt.visibility = View.VISIBLE
                    binding.dateLay.visibility = View.VISIBLE
                    firstDate = Calendar.getInstance()
                    lastDate = Calendar.getInstance()
                }

                firstDate?.timeInMillis = startDate.timeInMillis
                lastDate?.timeInMillis = Calendar.getInstance().timeInMillis

                val dateFormatter = SimpleDateFormat("dd MMM", Locale.getDefault())

                binding.from.text = dateFormatter.format(firstDate?.time!!)
                binding.to.text = dateFormatter.format(lastDate?.time!!)
//
                constraints = CalendarConstraints.Builder()
                    .setStart(firstDate?.timeInMillis!!) // subject first transaction date
                    .setEnd(lastDate?.timeInMillis!!) // today
                    .build()
            }
        }
        binding.button.setOnClickListener {
            if(selectedPos==-1){
                Toast.makeText(requireActivity(), "Select a subject", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val subj = sub!![selectedPos]
            var query = "Select * from historyTb where classId = ${subj.id} "
            when(binding.chipGroup1.checkedChipId){
                binding.theory.id->{
                    query += "and isPractical = 0 "
                }
                binding.prac.id->{
                    query += "and isPractical = 1 "
                }
            }
            when(binding.chipGroup2.checkedChipId){
                binding.everyone.id->{
                    query += "and isBatch2 IS NULL "
                }
                binding.bat1.id->{
                    query += "and isBatch2 = 0 "
                }
                binding.bat2.id->{
                    query += "and isBatch2 = 1 "
                }
            }
            if(firstDate!=null && lastDate!=null){
                query += "and dateNtime >= ${firstDate!!.timeInMillis} and dateNtime <= ${lastDate!!.timeInMillis} "
            }
            lifecycleScope.launch {
//                println(query)
                val allHist = AppDB.getInstance(requireActivity()).historyDAO().getHistorySave(SimpleSQLiteQuery(query))
                if (allHist.isEmpty()) {
                    Toast.makeText(
                        requireActivity(),
                        "No Attendance Records",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                else{
                    launch {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            try {
                                saveFile(
                                    makeData(allHist, subj),
                                    "${subj.subName} ${subj.sem} ${subj.div}"
                                )
                            }catch (_:Exception){
                                Toast.makeText(requireActivity(), "Unable to save file", Toast.LENGTH_SHORT).show()
                            }

                        } else {
                            saveFileBelowQ(
                                makeData(allHist, subj),
                                "${subj.subName} ${subj.sem} ${subj.div}"
                            )
                        }
                    }
                }
            }
        }

        binding.from.setOnClickListener {
            if(selectedPos==-1){
                Toast.makeText(requireActivity(), "Select a subject", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {

                val datePicker = MaterialDatePicker.Builder.dateRangePicker()
                    .setCalendarConstraints(constraints)
                    .build()

                datePicker.show(requireActivity().supportFragmentManager, "DatePicker")

                datePicker.addOnPositiveButtonClickListener { selection ->
                    val firstDate2 = selection.first ?: return@addOnPositiveButtonClickListener
                    val lastDate2 = selection.second ?: return@addOnPositiveButtonClickListener

                    val dateFormatter = SimpleDateFormat("dd MMM", Locale.getDefault())

                    firstDate?.timeInMillis = firstDate2
                    lastDate?.timeInMillis = lastDate2
                    lastDate?.add(Calendar.DAY_OF_MONTH, 1)

                    binding.from.text = dateFormatter.format(firstDate2)
                    binding.to.text = dateFormatter.format(lastDate2)
                }
            }

        }
        binding.to.setOnClickListener { binding.from.performClick() }
    }

    private fun makeData(allHist: List<HistoryEntity>, subj: SubjectEntity):String{
        var data = "subject,${subj.subName}\nsemester,${subj.sem}\ndivision,${subj.div}"

//                DATE
        data+="\nSession Date,"
        var format = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        for (h in allHist){
            data+=format.format(h.dateNtime.time)+","
        }

//                Time
        data+="\nSession Time,"
        format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        for (h in allHist){
            data+=format.format(h.dateNtime.time)+","
        }

//                Practicals
        data+="\nType of Lecture,"
        for (h in allHist){
            data+=( if(h.isPractical) "Practical" else if (subj.hasTheory) "Theory" else "-")+","
        }

//                Batch
        data+="\nBatch / Group,"
        for (h in allHist){
            data+=( if(h.isBatch2==null) "" else if(h.isBatch2) "Batch 2" else "Batch 1")+","
        }

//                Points
        data+="\nPoints,"
        for (h in allHist){
            data+="${h.points},"
        }

//                Rolls
        data+="\n\nRoll No"
        var t = ArrayList<String>()
        when(binding.chipGroup2.checkedChipId){
            binding.everyone.id->{
                t.addAll(subj.bat1)
                if(subj.bat2 != null) {
                    t.addAll(subj.bat2)
                }
                t.sortWith(com.meet.attenadmin.RollOrder)
            }
            binding.bat1.id->{
                t = subj.bat1
            }
            else->{
                t = subj.bat2!!
            }
        }

//        ABSENT / PRESENT
        for(r in t) {
            data+="\n$r,"
            for (h in allHist) {
                data += (if (h.done?.contains(r)!! || h.donef?.contains(r)!!) "Present" else if(h.remain?.contains(r)!!) "Absent" else "-") + ","
            }
        }
        return data
    }

    private suspend fun saveFileBelowQ(data: String, fileName: String){
        var dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
        if (!dir.exists()) {
            dir.mkdir()
        }
        dir = File(dir.absolutePath+"/Atten Admin/")
        if (!dir.exists()) {
            dir.mkdir()
        }
        var file = File(dir, "$fileName.csv")
        var cnt = 0
        while(file.exists()){
            cnt++
            file = File(dir, "$fileName ($cnt).csv")
        }
        try {
            withContext(Dispatchers.IO) {
                val os = FileOutputStream(file)
                os.write(data.toByteArray())
                os.close()
            }
            Toast.makeText(requireActivity(), "File saved in Documents/Atten Admin/", Toast.LENGTH_LONG).show()
        } catch (_: IOException) {
            //Handle exception
            Toast.makeText(requireActivity(), "Unable to save file", Toast.LENGTH_SHORT).show()
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun saveFile(data:String, fileName:String) {

        val values = ContentValues()

        values.put(
            MediaStore.MediaColumns.DISPLAY_NAME,
            "$fileName.csv"
        ) //file name

        values.put(
            MediaStore.MediaColumns.MIME_TYPE,
            "text/csv"
        ) //file extension, will automatically add to file

        values.put(
            MediaStore.MediaColumns.RELATIVE_PATH,
            Environment.DIRECTORY_DOCUMENTS + "/Atten Admin/"
        ) //end "/" is not mandatory


        val uri: Uri? = requireActivity().contentResolver.insert(
            MediaStore.Files.getContentUri("external"),
            values
        ) //important!


        val outputStream: OutputStream? = requireActivity().contentResolver.openOutputStream(uri!!)

        withContext(Dispatchers.IO){
            outputStream?.write(data.toByteArray())
            outputStream?.close()
        }


        Toast.makeText(requireActivity(), "File saved in Documents/Atten Admin/", Toast.LENGTH_LONG).show()

    }
}