package com.meet.attenadmin.homeGroup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.meet.attenadmin.R
import com.meet.attenadmin.RollBox
import com.meet.attenadmin.databinding.FragmentSplitBinding

/**
 * "Absent" / "Present" tabs: the chosen group on top, everyone else below.
 * Tapping a card cycles its state and moves it to the right list.
 */
class Split : Fragment() {
    private val viewModel: HomeModel by activityViewModels()

    private lateinit var binding : FragmentSplitBinding
    private lateinit var topAdapter: RollAdapter
    private lateinit var bottomAdapter: RollAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?): View {
        binding = FragmentSplitBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val width = screenWidth(this)
        val cnt = Math.floorDiv(width, 360).coerceAtLeast(1)

        binding.RV1.layoutManager = GridLayoutManager(requireActivity(), cnt)
        binding.RV2.layoutManager = GridLayoutManager(requireActivity(), cnt)

        val onTap: (RollBox) -> Boolean? = { rb ->
            val next = viewModel.cycle(rb.roll)
            binding.root.post { refresh() }
            next
        }
        topAdapter = RollAdapter(requireActivity(), width / cnt, ArrayList(), onTap)
        bottomAdapter = RollAdapter(requireActivity(), width / cnt, ArrayList(), onTap)
        binding.RV1.adapter = topAdapter
        binding.RV2.adapter = bottomAdapter

        binding.textView1.setText(if (viewModel.isLastSplitAbsent) R.string.absent else R.string.present)
        binding.textView2.setText(if (viewModel.isLastSplitAbsent) R.string.present else R.string.absent)
        refresh()
    }

    private fun refresh() {
        val wanted: Boolean = viewModel.isLastSplitAbsent
        val top = ArrayList<RollBox>()
        val bottom = ArrayList<RollBox>()
        for (r in viewModel.current) {
            val state = viewModel.stateOf(r)
            if (state == wanted) top.add(RollBox(r, state)) else bottom.add(RollBox(r, state))
        }
        topAdapter.replaceAll(top)
        bottomAdapter.replaceAll(bottom)
        binding.nothing1.visibility = if (top.isEmpty()) View.VISIBLE else View.GONE
        binding.nothing2.visibility = if (bottom.isEmpty()) View.VISIBLE else View.GONE
    }
}
