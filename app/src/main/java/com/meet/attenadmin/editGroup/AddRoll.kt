package com.meet.attenadmin.editGroup

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.Context
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.getkeepsafe.taptargetview.TapTarget
import com.getkeepsafe.taptargetview.TapTargetSequence
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.meet.attenadmin.R
import com.meet.attenadmin.databinding.FragmentAddRollBinding
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator


class AddRoll : Fragment() {

    private val viewModel: EditModel by activityViewModels()
    lateinit var binding:FragmentAddRollBinding

    lateinit var adapter1:AddRollAdapter
    lateinit var adapter2:AddRollAdapter

    var isNight = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?): View {
        binding = FragmentAddRollBinding.inflate(inflater,container,false)
        return binding.root
    }

    interface RenameModel{
        fun rename(old: String, newRoll:String, isB1:Boolean)
    }

    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isNight = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

//        batches or single logic
        if (!viewModel.hasBatch2) {
            binding.batches.visibility = View.GONE
            binding.recyclerView2.visibility = View.GONE
        }
//        if (requireActivity().getSharedPreferences("admin", Context.MODE_PRIVATE)
//                .getBoolean("hints", true)
//        ) {
//            binding.hint.visibility = View.VISIBLE
//        }
        binding.addNewRoll.setOnClickListener {
//            requireActivity().window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)

            val dialog = Dialog(requireActivity())
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            dialog.setContentView(R.layout.fragment_add_roll_dialogue_1)
            dialog.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            dialog.setCancelable(false)

            val roll = dialog.findViewById<TextInputEditText>(com.meet.attenadmin.R.id.roll)
            roll.requestFocus()
            val ok = dialog.findViewById<Button>(R.id.AddRoll)
            val cancel = dialog.findViewById<Button>(com.meet.attenadmin.R.id.cancel)

            ok.setOnClickListener {
                if (viewModel.bat1.contains(roll.text.toString())) {
                    roll.error = "This Roll Number is already in batch 1."
                } else if (viewModel.bat2.contains(roll.text.toString())) {
                    roll.error = "This Roll Number is already in batch 2."
                } else if (roll.text.toString().contains("__,__")) {
                    roll.error = "__,__ is not allowed"
                } else {
                    viewModel.bat1.add(roll.text.toString())
                    adapter1.addItem()
                    viewModel.lastAddedRoll = roll.text.toString()
                    dialog.dismiss()
                                    }
            }

            cancel.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }
        if (viewModel.bat1.size == 0 && viewModel.bat2.size == 0) {
            binding.addNewRoll.performClick()
//            requireActivity().window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)  not working
        } else {
            if (viewModel.bat2.size != 0) {
                viewModel.lastAddedRoll = viewModel.bat2[viewModel.bat2.size - 1]
            } else {
                viewModel.lastAddedRoll = viewModel.bat1[viewModel.bat1.size - 1]
            }
        }

        binding.autoGenerate.setOnClickListener {
            val dialog = Dialog(requireActivity())

            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

            dialog.setContentView(R.layout.fragment_add_roll_dialogue_2)
            dialog.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            dialog.setCancelable(false)

            val count = dialog.findViewById<TextInputEditText>(R.id.count)
            val info = dialog.findViewById<TextView>(R.id.info)
            val info2 = dialog.findViewById<TextView>(R.id.info2)
            val ok = dialog.findViewById<Button>(R.id.AddRoll)
            val cancel = dialog.findViewById<Button>(R.id.cancel)
            val errCard = dialog.findViewById<MaterialCardView>(R.id.errorCard)
            val toggle = dialog.findViewById<MaterialButtonToggleGroup>(R.id.toggleButton)

            val colr = ContextCompat.getColor(requireActivity(), if(isNight) R.color.md_theme_dark_primaryContainer else R.color.md_theme_light_primaryContainer)
            dialog.findViewById<Button>(R.id.bat2).setOnClickListener {
                dialog.findViewById<Button>(R.id.bat1).setBackgroundColor(ContextCompat.getColor(requireActivity(),R.color.transparent))
                dialog.findViewById<Button>(R.id.bat2).setBackgroundColor(colr)
            }
            dialog.findViewById<Button>(R.id.bat1).setOnClickListener {
                dialog.findViewById<Button>(R.id.bat1).setBackgroundColor(colr)
                dialog.findViewById<Button>(R.id.bat2).setBackgroundColor(ContextCompat.getColor(requireActivity(),R.color.transparent))
            }
            dialog.findViewById<Button>(R.id.bat1).performClick()

            if(!viewModel.hasBatch2){
                toggle.visibility = View.GONE
            }

            if (!possibleIncrement()) {
                errCard.visibility = View.VISIBLE
                info.visibility = View.GONE
                toggle.visibility = View.GONE
                ok.isEnabled = false
            }
            else {
                count.doOnTextChanged { _, _, _, _ ->
                    if (count.text.toString() == "" || count.text.toString() == "0") {
                        return@doOnTextChanged
                    }
                    val isB1 = toggle.checkedButtonId == dialog.findViewById<Button>(R.id.bat1).id
                    var last = ""
                    try {
                        last = viewModel.bat1[viewModel.bat1.size-1]
                        if(!isB1 && viewModel.bat2.size!=0){
                            last = viewModel.bat2[viewModel.bat2.size-1]
                        }
                    }
                    catch (_:Exception){
                        info2.visibility = View.GONE
                    }
                    if (last == ""){
                        info2.visibility = View.GONE
                        return@doOnTextChanged
                    }

                    info2.text = incPredict(last,count.text.toString().toInt())
                }
            }

            ok.setOnClickListener {
                if (count.text.toString().toInt() > 200) {
                    count.error = getString(R.string.less_than_200)
                }
                else {
                    val isB1 = toggle.checkedButtonId == dialog.findViewById<Button>(R.id.bat1).id
                    var last = viewModel.bat1[viewModel.bat1.size-1]
                    if(!isB1 && viewModel.bat2.size!=0){
                        last = viewModel.bat2[viewModel.bat2.size-1]
                    }
                    val pattern = Regex("(\\d+)")
                    val a = pattern.find(last)

                    val v= a?.value!!
                    val len = v.length
                    val i = v.toInt()

                    var change = false
                    var addedCnt = 0
                    for (f in i+1..i+count.text.toString().toInt()){
                        val n = String.format("%0${len}d",f)
                        val new = last.replace(v,n)
                        if(!(viewModel.bat1.contains(new) || viewModel.bat2.contains(new))){
                            if(isB1) {
                                viewModel.bat1.add(new)
                            }else{
                                viewModel.bat2.add(new)
                            }
                            change = true
                            addedCnt++
                        }
                    }
                    if(change) {
                        viewModel.lastAddedRoll = viewModel.bat1[viewModel.bat1.size-1]
                        if(isB1) {
                            adapter1.addAutoRolls(addedCnt)
                        }else{
                            adapter2.addAutoRolls(addedCnt)
                        }
                    }
                    dialog.dismiss()
                }
            }
            cancel.setOnClickListener {
                dialog.dismiss()
            }

            toggle.addOnButtonCheckedListener { _, _, _ ->
                if (count.text.toString() == "" || count.text.toString() == "0") {
                    return@addOnButtonCheckedListener
                }
                val isB1 = toggle.checkedButtonId == dialog.findViewById<Button>(R.id.bat1).id
                var last = ""
                try {
                    last = viewModel.bat1[viewModel.bat1.size-1]
                    if(!isB1 && viewModel.bat2.size!=0){
                        last = viewModel.bat2[viewModel.bat2.size-1]
                    }
                }
                catch (_:Exception){
                    info2.visibility = View.GONE
                }
                if (last == ""){
                    info2.visibility = View.GONE
                    return@addOnButtonCheckedListener
                }

                info2.text = incPredict(last,count.text.toString().toInt())
            }

            dialog.show()
        }

        binding.previous.setOnClickListener {
            viewModel.forNext.prev()
        }

        binding.done.setOnClickListener {
            if (viewModel.hasBatch2) {
                if (viewModel.bat1.size == 0 || viewModel.bat2.size == 0) {
                    Toast.makeText(
                        requireActivity(),
                        "Each batch needs at least 1 roll number",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
            } else {
                if (viewModel.bat1.size == 0) {
                    Toast.makeText(
                        requireActivity(),
                        "Please add at least 1 roll number",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
            }
            viewModel.save(requireActivity().applicationContext)
            Toast.makeText(requireActivity(), "Changes Saved!", Toast.LENGTH_SHORT).show()
            requireActivity().finish()
        }

        binding.recyclerView1.layoutManager = LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)

        // check if to initialize adapter on not for first time
        // Rebuild every time: the student list may have changed on the previous screen
        run {
            val renameModel = object : RenameModel {
                override fun rename(old: String, newRoll: String, isB1: Boolean) {
                    if (isB1) {
                        viewModel.bat1[viewModel.bat1.indexOf(old)] = newRoll
                    } else {
                        viewModel.bat2[viewModel.bat2.indexOf(old)] = newRoll
                    }
                    viewModel.lastAddedRoll = newRoll
                }
            }

            adapter1 = AddRollAdapter(requireActivity(), viewModel.bat1, renameModel, isNight, true)


        }
        run {
            val renameModel = object : RenameModel {
                override fun rename(old: String, newRoll: String, isB1: Boolean) {
                    if (isB1) {
                        viewModel.bat1[viewModel.bat1.indexOf(old)] = newRoll
                    } else {
                        viewModel.bat2[viewModel.bat2.indexOf(old)] = newRoll
                    }
                    viewModel.lastAddedRoll = newRoll
                }
            }

            if(viewModel.hasBatch2) {
                adapter2 = AddRollAdapter(requireActivity(), viewModel.bat2, renameModel, isNight, false)
            }
        }

        binding.recyclerView1.adapter = adapter1

        val simpleItemTouchCallback1: ItemTouchHelper.SimpleCallback = object : ItemTouchHelper.SimpleCallback(0, if (viewModel.hasBatch2) ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT else ItemTouchHelper.LEFT) {
            override fun onMove(recyclerView: RecyclerView,viewHolder: RecyclerView.ViewHolder,target: RecyclerView.ViewHolder): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int)
            {
                val position = viewHolder.absoluteAdapterPosition

                val d = adapter1.rollAt(position)
                viewModel.bat1.remove(d)
                adapter1.removeItem(position)
                if (direction == ItemTouchHelper.LEFT) {
                    // delete
                }
                else {
                    viewModel.bat2.add(d)
                    adapter2.addItem()
                }
            }

            @SuppressLint("PrivateResource")
            override fun onChildDraw(c: Canvas, recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder, dX: Float, dY: Float, actionState: Int, isCurrentlyActive: Boolean) {
                RecyclerViewSwipeDecorator.Builder(
                    c,
                    binding.recyclerView1,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
                    .addSwipeLeftActionIcon(R.drawable.round_delete_48)
//                    .addSwipeLeftPadding(1, 3F, 3f, 3f)
                    .addSwipeLeftBackgroundColor(
                        ContextCompat.getColor(
                            requireActivity(),
                            if (isNight) R.color.md_theme_dark_errorContainer else R.color.md_theme_light_errorContainer
                        )
                    )

                    .addSwipeRightBackgroundColor(
                        ContextCompat.getColor(
                            requireActivity(),
                            if(isNight) R.color.md_theme_dark_tertiaryContainer else R.color.md_theme_light_tertiaryContainer
//                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) if(isNight) com.google.android.material.R.color.m3_ref_palette_dynamic_tertiary30 else com.google.android.material.R.color.m3_ref_palette_dynamic_tertiary90 else if(isNight) R.color.md_theme_dark_tertiaryContainer else R.color.md_theme_light_tertiaryContainer
                        )
                    )
                    .addSwipeRightActionIcon(R.drawable.batch)
//                    .addSwipeRightPadding(1, 3F, 3f, 3f)

//                    .addCornerRadius(1, 5)
                    .setSwipeLeftLabelTextSize(1, 23f)
                    .setSwipeRightLabelTextSize(1, 23f)
                    .setActionIconTint(
                        ContextCompat.getColor(
                            requireActivity(),
                            if (isNight) R.color.white else R.color.black
                        )
                    )
                    .setSwipeLeftLabelColor(
                        ContextCompat.getColor(
                            requireActivity(),
                            R.color.black
                        )
                    )
                    .setSwipeRightLabelColor(
                        ContextCompat.getColor(
                            requireActivity(),
                            R.color.black
                        )
                    )

                    .create()
                    .decorate()

                super.onChildDraw(
                    c,
                    recyclerView,
                    viewHolder,
                    dX,
                    dY,
                    actionState,
                    isCurrentlyActive
                )
            }

        }

        val itemTouchHelper1 = ItemTouchHelper(simpleItemTouchCallback1)
        itemTouchHelper1.attachToRecyclerView(binding.recyclerView1)

        if (viewModel.hasBatch2) {
            binding.recyclerView2.layoutManager = LinearLayoutManager(requireActivity(), LinearLayoutManager.VERTICAL, false)
            binding.recyclerView2.adapter = adapter2
            val simpleItemTouchCallback2: ItemTouchHelper.SimpleCallback = object :
                ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
                override fun onMove(
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean {
                    return false
                }

                override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                    val position = viewHolder.absoluteAdapterPosition

                    val d = adapter2.rollAt(position)
                    viewModel.bat2.remove(d)
                    adapter2.removeItem(position)

                    if (direction == ItemTouchHelper.LEFT) {
                        // delete
                    } else {
                        if (viewModel.hasBatch2) {
                            // change
                            viewModel.bat1.add(d)
                            adapter1.addItem()
                        }
                    }

                }

                @SuppressLint("PrivateResource")
                override fun onChildDraw(
                    c: Canvas,
                    recyclerView: RecyclerView,
                    viewHolder: RecyclerView.ViewHolder,
                    dX: Float,
                    dY: Float,
                    actionState: Int,
                    isCurrentlyActive: Boolean
                ) {
                    RecyclerViewSwipeDecorator.Builder(
                        c,
                        binding.recyclerView2,
                        viewHolder,
                        dX,
                        dY,
                        actionState,
                        isCurrentlyActive
                    )
                        .addSwipeLeftActionIcon(R.drawable.round_delete_48)
//                        .addSwipeLeftPadding(1, 3F, 3f, 3f)
                        .addSwipeLeftBackgroundColor(
                            ContextCompat.getColor(
                                requireActivity(),
                                if (isNight) R.color.md_theme_dark_errorContainer else R.color.md_theme_light_errorContainer
                            )
                        )

                        .addSwipeRightBackgroundColor(
                            ContextCompat.getColor(
                                requireActivity(),
                                if(isNight) R.color.md_theme_dark_primaryContainer else R.color.md_theme_light_primaryContainer
                            )
                        )
                        .addSwipeRightActionIcon(R.drawable.batch)
//                        .addSwipeRightPadding(1, 3F, 3f, 3f)

//                        .addCornerRadius(1, 5)
                        .setSwipeLeftLabelTextSize(1, 23f)
                        .setSwipeRightLabelTextSize(1, 23f)
                        .setActionIconTint(
                            ContextCompat.getColor(
                                requireActivity(),
                                if (isNight) R.color.white else R.color.black
                            )
                        )
                        .setSwipeLeftLabelColor(
                            ContextCompat.getColor(
                                requireActivity(),
                                R.color.black
                            )
                        )
                        .setSwipeRightLabelColor(
                            ContextCompat.getColor(
                                requireActivity(),
                                R.color.black
                            )
                        )

                        .create()
                        .decorate()

                    super.onChildDraw(
                        c,
                        recyclerView,
                        viewHolder,
                        dX,
                        dY,
                        actionState,
                        isCurrentlyActive
                    )
                }
            }
            val itemTouchHelper2 = ItemTouchHelper(simpleItemTouchCallback2)
            itemTouchHelper2.attachToRecyclerView(binding.recyclerView2)
        }
    }

    /**
     * This function checks whether a valid roll value can be incremented.
     * @return True if there is a valid roll value that can be incremented, otherwise false.
     */
    private fun possibleIncrement(): Boolean {
        // Check if there was a previously added roll value
        if(viewModel.lastAddedRoll != null){
            // Define a regular expression pattern to match any sequence of one or more digits
            val pattern = Regex("(\\d+)")
            // Find all matches of the pattern in the last added roll value
            val matches = pattern.findAll(viewModel.lastAddedRoll!!)
            // If there is exactly one match, return true (indicating that the roll value can be incremented)
            if(matches.count() == 1){
                return true
            }
        }
        // If there is no previously added roll value or there is either no match or more than one match found, return false
        return false
    }

    private fun intro(){
        val shared = requireActivity().getSharedPreferences("admin", Context.MODE_PRIVATE)
        if(shared.getBoolean("editAddRoll",false)){
            return
        }

        TapTargetSequence(requireActivity())
            .targets(
                TapTarget.forView(binding.autoGenerate, "Auto add next Roll numbers", "Click to auto add next roll numbers by specifying the count. Your last added roll number should contain a number eg A001, 45, DS34")
                    .targetRadius(100)
                    .tintTarget(false)
                    .cancelable(false)

            )
            .listener(object : TapTargetSequence.Listener {
                // This listener will tell us when interesting(tm) events happen in regards
                // to the sequence
                override fun onSequenceFinish() {
                    shared.edit().putBoolean("editAddRoll",true).apply()
                }

                override fun onSequenceStep(lastTarget: TapTarget, targetClicked: Boolean) {
                    // Perform action for the current target
                }

                override fun onSequenceCanceled(lastTarget: TapTarget) {
                    // Boo
                }
            }).start()
    }

    private fun incPredict(last:String, count:Int): String {
        val pattern = Regex("(\\d+)")
        val a = pattern.find(last)

        val v= a?.value!!
        val len = v.length
        val i = v.toInt()

        val start = last.replace(v,String.format("%0${len}d",i+1))
        val end = last.replace(v,String.format("%0${len}d",i+count))
        return "$start to $end would be added"
    }

}