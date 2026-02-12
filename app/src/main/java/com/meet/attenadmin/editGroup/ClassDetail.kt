package com.meet.attenadmin.editGroup

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.getkeepsafe.taptargetview.TapTarget
import com.getkeepsafe.taptargetview.TapTargetSequence
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.meet.attenadmin.R
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.database.SubjectEntity
import com.meet.attenadmin.databinding.FragmentClassDetailBinding
import kotlinx.coroutines.launch

/**
 * Step 1 of adding / editing a subject:
 * name, standard/class, division, number of students, theory / practical (each optional, with hours),
 * and whether the class is split into 2 batches.
 */
class ClassDetail : Fragment() {

    private val viewModel: EditModel by activityViewModels()
    private var typeChanged: () -> Boolean = { false }
    lateinit var binding:FragmentClassDetailBinding

    companion object {
        private const val MAX_STUDENTS = 500
        private const val MAX_HOURS = 9
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentClassDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Fill the form from the model (editing, or coming back from the roll-number screen)
        binding.headText.text = if (viewModel.isEdit) "Edit Subject" else getString(R.string.add_subject_details)
        binding.editTextSubName.setText(viewModel.subject)
        binding.editTextStd.setText(viewModel.sem)
        binding.editTextDiv.setText(viewModel.div)
        if (viewModel.studentCount > 0) binding.editTextCount.setText(viewModel.studentCount.toString())
        binding.isBatch.isChecked = viewModel.hasBatch2
        binding.theoryPtsCount.text = viewModel.theoryPts.toString()
        // Type: Theory, Practical or nothing (never both)
        val hadBoth = viewModel.hasTheory && viewModel.hasPractical
        when {
            hadBoth -> binding.typeGroup.clearCheck()
            viewModel.hasTheory -> binding.typeGroup.check(binding.typeTheory.id)
            viewModel.hasPractical -> binding.typeGroup.check(binding.typePractical.id)
            else -> binding.typeGroup.clearCheck()
        }
        binding.typeNote.visibility = if (hadBoth) View.VISIBLE else View.GONE
        binding.typeNote.text = "This subject currently has both Theory and Practical. Pick one to change it."
        var typeTouched = false
        binding.typeGroup.setOnCheckedStateChangeListener { _, _ ->
            typeTouched = true
            binding.typeNote.visibility = View.GONE
        }
        typeChanged = { typeTouched }

        binding.editTextSubName.doOnTextChanged { _, _, _, _ -> binding.subNameLayout.error = null }
        binding.editTextCount.doOnTextChanged { _, _, _, _ -> binding.countLayout.error = null }

        binding.isBatch.setOnCheckedChangeListener { _, b ->
            viewModel.setBatches(b)
        }

        stepper(binding.subTheory, binding.addTheory, binding.theoryPtsCount)

        binding.next.setOnClickListener { onNext() }

        binding.delete.setOnClickListener {
            if(!viewModel.isEdit){
                requireActivity().finish()
                return@setOnClickListener
            }
            MaterialAlertDialogBuilder(requireActivity())
                .setTitle("Delete Subject?")
                .setIcon(R.drawable.warning)
                .setCancelable(true)
                .setMessage("• All your history records and data related to this subject will get deleted.\n• Please save all important data before proceeding.")
                .setNeutralButton("Cancel") { _, _ -> }
                .setNegativeButton("No") { _, _ ->  }
                .setPositiveButton("Yes") { _, _ ->
                    lifecycleScope.launch {
                        AppDB.getInstance(requireActivity()).subjectDAO()
                            .deleteSubject(
                                SubjectEntity(
                                    viewModel.id,
                                    viewModel.subject,
                                    viewModel.sem,
                                    viewModel.div,
                                    viewModel.bat1,
                                    if(viewModel.hasBatch2) viewModel.bat2 else null,
                                    viewModel.hasPractical,
                                    viewModel.theoryPts,
                                    viewModel.pracPts,
                                    viewModel.isShare,
                                    viewModel.hasTheory
                                )
                            )
                        Toast.makeText(requireActivity(), "Subject Deleted", Toast.LENGTH_SHORT).show()
                        requireActivity().finish()
                    }
                }
                .show()
        }

            }

    private fun onNext() {
        val name = binding.editTextSubName.text.toString().trim()
        val std = binding.editTextStd.text.toString().trim()
        val div = binding.editTextDiv.text.toString().trim()
        val countText = binding.editTextCount.text.toString().trim()

        if (name.isEmpty()) {
            binding.subNameLayout.error = "Enter the subject name"
            return
        }
        for ((text, layout) in listOf(name to binding.subNameLayout, std to binding.stdLayout, div to binding.divLayout)) {
            if (text.contains("~") || text.contains("__,__")) {
                layout.error = "This character is not allowed"
                return
            }
        }
        val count = countText.toIntOrNull()
        if (count == null || count < 1) {
            binding.countLayout.error = "Enter how many students are in the class"
            return
        }
        if (count > MAX_STUDENTS) {
            binding.countLayout.error = "Maximum is $MAX_STUDENTS students"
            return
        }

        viewModel.subject = name
        viewModel.sem = std
        viewModel.div = div
        val hours = binding.theoryPtsCount.text.toString().toInt()
        val keepBoth = viewModel.hasTheory && viewModel.hasPractical && !typeChanged()
        if (keepBoth) {
            // Older subject with both types, type not changed: keep it as it is
            viewModel.theoryPts = hours
        } else {
            viewModel.hasTheory = binding.typeGroup.checkedChipId == binding.typeTheory.id
            viewModel.hasPractical = binding.typeGroup.checkedChipId == binding.typePractical.id
            viewModel.theoryPts = hours
            viewModel.pracPts = hours
        }
        if (viewModel.hasBatch2 != binding.isBatch.isChecked) viewModel.setBatches(binding.isBatch.isChecked)

        viewModel.applyStudentCount(count)?.let {
            Toast.makeText(requireActivity(), it, Toast.LENGTH_LONG).show()
        }

        val imm = requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.root.windowToken, 0)
        viewModel.forNext.next()
    }

    private fun stepper(minus: View, plus: View, value: TextView) {
        minus.setOnClickListener {
            val v = value.text.toString().toInt()
            if (v <= 1) Toast.makeText(requireActivity(), "Minimum is 1", Toast.LENGTH_SHORT).show()
            else value.text = (v - 1).toString()
        }
        plus.setOnClickListener {
            val v = value.text.toString().toInt()
            if (v >= MAX_HOURS) Toast.makeText(requireActivity(), "Maximum is $MAX_HOURS", Toast.LENGTH_SHORT).show()
            else value.text = (v + 1).toString()
        }
    }

    private fun intro(){
        val shared = requireActivity().getSharedPreferences("admin", Context.MODE_PRIVATE)
        if(shared.getBoolean("editIntroDetails",false)){
            return
        }

        TapTargetSequence(requireActivity())
            .targets(
                TapTarget.forView(binding.theoryPtsCount, "Hours per session", "How many hours one session lasts. Attendance percentages are weighed by hours. Keep it 1 if unsure.")
                    .cancelable(false)
            )
            .listener(object : TapTargetSequence.Listener {
                override fun onSequenceFinish() {
                    shared.edit().putBoolean("editIntroDetails",true).apply()
                }

                override fun onSequenceStep(lastTarget: TapTarget, targetClicked: Boolean) {}

                override fun onSequenceCanceled(lastTarget: TapTarget) {}
            }).start()
    }
}
