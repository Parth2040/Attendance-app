package com.meet.attenadmin.homeGroup

import android.graphics.Insets
import android.os.Build
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.meet.attenadmin.RollBox
import com.meet.attenadmin.databinding.FragmentSoloBinding
import java.lang.Math.floorDiv

/** "All" tab: every roll number in one grid. Tap cycles present -> absent -> not marked. */
class Solo : Fragment() {
    private val viewModel: HomeModel by activityViewModels()

    private lateinit var binding :FragmentSoloBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,savedInstanceState: Bundle?): View {
        binding = FragmentSoloBinding.inflate(layoutInflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val width = screenWidth(this)
        val cnt = floorDiv(width,360).coerceAtLeast(1)
        binding.SoloRecycle.layoutManager = GridLayoutManager(requireActivity(), cnt)

        val rolls = ArrayList<RollBox>()
        for (r in viewModel.current){
            rolls.add(RollBox(r, viewModel.stateOf(r)))
        }

        binding.SoloRecycle.adapter = RollAdapter(requireActivity(), width / cnt, rolls) { rb ->
            viewModel.cycle(rb.roll)
        }
    }
}

fun screenWidth(fragment: Fragment): Int {
    val activity = fragment.requireActivity()
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val insets: Insets = activity.windowManager.currentWindowMetrics.windowInsets
            .getInsetsIgnoringVisibility(WindowInsets.Type.systemBars())
        activity.windowManager.currentWindowMetrics.bounds.width() - insets.left - insets.right
    } else {
        val displayMetrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        activity.windowManager.defaultDisplay.getMetrics(displayMetrics)
        displayMetrics.widthPixels
    }
}
