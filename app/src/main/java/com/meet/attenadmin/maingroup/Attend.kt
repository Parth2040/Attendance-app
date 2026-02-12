package com.meet.attenadmin.maingroup

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.getkeepsafe.taptargetview.TapTarget
import com.getkeepsafe.taptargetview.TapTargetSequence
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.databinding.FragmentAttendBinding
import com.meet.attenadmin.editGroup.ClassEdit
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class Attend : Fragment() {

    private lateinit var binding:FragmentAttendBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?): View {
        binding = FragmentAttendBinding.inflate(layoutInflater)
        return binding.root
    }

    private lateinit var horizontalAdapter: HorizontalAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // UI Logic

        binding.addStart.setOnClickListener {
            startActivity(Intent(requireActivity(), ClassEdit::class.java))
        }

        binding.recycler.layoutManager = LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
    }

    override fun onResume() {
        super.onResume()
        val db = AppDB.getInstance(requireActivity().applicationContext).subjectDAO()
        lifecycleScope.launch {
            val result = db.getAllSubjectNamesId()
            horizontalAdapter = HorizontalAdapter(
                requireActivity(),
                result
            )
            if (result.isEmpty()) {
                binding.normal.visibility = View.GONE
                binding.addStart.visibility = View.VISIBLE
            } else {
                binding.normal.visibility = View.VISIBLE
                binding.addStart.visibility = View.GONE
            }
            binding.recycler.adapter = horizontalAdapter
                    }
    }

    private suspend fun intro(){
        val shared = requireActivity().getSharedPreferences("admin", Context.MODE_PRIVATE)
        if(shared.getBoolean("attenIntroHome",false) || binding.recycler.adapter?.itemCount == 0){
            return
        }
        delay(10)
        val holder = horizontalAdapter.getFirst()

        TapTargetSequence(requireActivity())
            .targets(
                TapTarget.forView(holder.itemView, "Well Done!!", "Click to analyze the attendance data.\nLong Click to edit Details.")
                    .cancelable(false)
                    .tintTarget(false)
                    .targetRadius(185),
                TapTarget.forView(holder.tick, "Mark Attendance", "Click to take a new attendance.")
                    .cancelable(false)
            )
            .listener(object : TapTargetSequence.Listener {
                // This listener will tell us when interesting(tm) events happen in regards
                // to the sequence
                override fun onSequenceFinish() {
                    shared.edit().putBoolean("attenIntroHome",true).apply()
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