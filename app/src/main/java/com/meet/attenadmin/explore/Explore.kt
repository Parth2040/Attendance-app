package com.meet.attenadmin.explore

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.meet.attenadmin.CustomBarChartRender
import com.meet.attenadmin.R
import com.meet.attenadmin.RollPercent
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.database.HistoryDAO
import com.meet.attenadmin.database.SubjectEntity
import com.meet.attenadmin.databinding.ActivityExploreBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DecimalFormat


class Explore : AppCompatActivity() {
    lateinit var binding:ActivityExploreBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExploreBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }

        Glide.with(this)
            .load(R.drawable.create)
            .into(binding.imageView)

        binding.RV.layoutManager = LinearLayoutManager(this,LinearLayoutManager.VERTICAL, false)
        lifecycleScope.launch(Dispatchers.Main) {
            val id = intent.getLongExtra("id",0L)
            val sub = AppDB.getInstance(this@Explore).subjectDAO().getSubject(id)

            val rolls = sub.bat1
            if(sub.bat2!=null){
                rolls.addAll(sub.bat2)
            }

            val myRolls = ArrayList<HistoryDAO.MyRollStatus>()
            val myRolls2 = ArrayList<RollPercent>()
            val pers = ArrayList<String>()

            val adapter:ScoresAdapter
            withContext(Dispatchers.Default) {
                for (r in rolls) {

                    val myRoll = AppDB.getInstance(this@Explore).historyDAO().getPresentAbsentCnt(id, r)

                    myRolls.add(myRoll)

                    val rollPercent = RollPercent(r)
                    val prezent = myRoll.theoryPresent + myRoll.practicalPresent
                    val totalz = myRoll.theoryTotal + myRoll.practicalTotal
                    val decimalFormat = DecimalFormat("0.00")
                    if(totalz == 0){
                        rollPercent.percent = decimalFormat.format(0.00).toFloat()
                    }
                    else{
                        rollPercent.percent = decimalFormat.format((100*prezent.toFloat())/totalz.toFloat()).toFloat()
                    }
                    myRolls2.add(rollPercent)
                }
                adapter = ScoresAdapter(this@Explore,id,myRolls2)

                binding.chipAsc.setOnClickListener {
                    adapter.sortKarAscend()
                    binding.chipGrp.isSelectionRequired = true
                }
                binding.chipDesc.setOnClickListener {
                    adapter.sortKarDescend()
                    binding.chipGrp.isSelectionRequired = true
                }
            }

            // Only students who have had at least one session can be defaulters
            val counted = HashSet<String>()
            for (i in rolls.indices) {
                if (myRolls[i].theoryTotal + myRolls[i].practicalTotal > 0) counted.add(rolls[i])
            }
            setUpDefaulters(sub, myRolls2, counted, adapter)

            makeChart(rolls,myRolls, if (sub.hasTheory || sub.hasPractical) "Theory" else "Attendance")
            binding.other.visibility = View.GONE
            delay(50)
            binding.RV.adapter = adapter
            binding.floatingActionButton.setOnClickListener{
                adapter.share()
            }
        }

    }

    companion object {
        const val PREF_LIMIT = "defaulterLimit"
        const val DEFAULT_LIMIT = 75
        private val LIMITS = intArrayOf(50, 60, 65, 70, 75, 80, 85, 90)
    }

    /** Card listing students whose attendance is below the limit (75% unless the teacher changes it). */
    private fun setUpDefaulters(sub: SubjectEntity, all: List<RollPercent>, counted: Set<String>, adapter: ScoresAdapter) {
        val prefs = getSharedPreferences("admin", Context.MODE_PRIVATE)
        val subjectName = "${sub.subName} ${sub.sem} ${sub.div}".trim().replace(Regex("\\s+"), " ")

        fun defaulters(limit: Int) = all
            .filter { it.roll in counted && it.percent < limit }
            .sortedBy { it.percent }

        fun show() {
            val limit = prefs.getInt(PREF_LIMIT, DEFAULT_LIMIT)
            val list = defaulters(limit)
            adapter.highlight(list.map { it.roll }.toSet())
            if (counted.isEmpty()) {
                binding.defaulterCard.visibility = View.GONE
                return
            }
            binding.defaulterCard.visibility = View.VISIBLE
            binding.defaulterTitle.text = when (list.size) {
                0 -> "Nobody is below $limit%"
                1 -> "1 student below $limit%"
                else -> "${list.size} students below $limit%"
            }
            binding.defaulterList.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            binding.defaulterList.text = list.joinToString("\n") { "Roll ${it.roll}  —  ${it.percent}%" }
            binding.defaulterShare.isEnabled = list.isNotEmpty()
        }

        binding.defaulterLimit.setOnClickListener {
            val current = prefs.getInt(PREF_LIMIT, DEFAULT_LIMIT)
            val labels = LIMITS.map { "Below $it%" }.toTypedArray()
            MaterialAlertDialogBuilder(this)
                .setTitle("Attendance limit")
                .setSingleChoiceItems(labels, LIMITS.indexOf(current).coerceAtLeast(0)) { d, which ->
                    prefs.edit().putInt(PREF_LIMIT, LIMITS[which]).apply()
                    show()
                    d.dismiss()
                }
                .setNegativeButton("Cancel") { _, _ -> }
                .show()
        }

        binding.defaulterShare.setOnClickListener {
            val limit = prefs.getInt(PREF_LIMIT, DEFAULT_LIMIT)
            val list = defaulters(limit)
            val text = "$subjectName — students below $limit% attendance\n\n" +
                list.joinToString("\n") { "Roll ${it.roll}: ${it.percent}%" }
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_TEXT, text)
            startActivity(Intent.createChooser(intent, "Share via"))
        }

        show()
    }

    private fun makeChart(rolls:ArrayList<String>, myRolls:ArrayList<HistoryDAO.MyRollStatus>, firstLabel: String) {
        val barChart = binding.chart

        barChart.setScaleEnabled(true)
        barChart.setPinchZoom(false)
        barChart.isScaleYEnabled = false

        val entries1 = ArrayList<BarEntry>()
        val entries2 = ArrayList<BarEntry>()
//        val labels = ArrayList<String>()

        // Add data
        for(r in rolls){
            val ind = rolls.indexOf(r)
            entries1.add(BarEntry(ind.toFloat(), if(myRolls[ind].theoryTotal!=0) myRolls[ind].theoryPresent.toFloat()*100/myRolls[ind].theoryTotal.toFloat() else 0f))
            entries2.add(BarEntry(ind.toFloat(), if(myRolls[ind].practicalTotal!=0) myRolls[ind].practicalPresent.toFloat()*100/myRolls[ind].practicalTotal.toFloat() else 0f))
        }
//        for (i in 0..10) {
//            val value1 = (0..100).random().toFloat()
//            val value2 = (0..100).random().toFloat()
//
//            entries1.add(BarEntry(i.toFloat(), value1))
//            entries2.add(BarEntry(i.toFloat(), value2))
//            labels.add("Bar $i")
//        }

        val barDataSet1 = BarDataSet(entries1, firstLabel)
        val barDataSet2 = BarDataSet(entries2, "Practical")
        if (entries2.all { it.y == 0f }) {
            // No practical sessions: hide the empty practical bars from the legend and labels
            barDataSet2.label = ""
            barDataSet2.form = com.github.mikephil.charting.components.Legend.LegendForm.NONE
            barDataSet2.setDrawValues(false)
        }

        if(isDarkTheme()){
            // DARK MODE
            barDataSet1.color = ContextCompat.getColor(this, R.color.md_theme_dark_primary)
            barDataSet2.color = ContextCompat.getColor(this, R.color.md_theme_dark_tertiary)
            barChart.xAxis.textColor = Color.WHITE // X-axis labels
            barChart.axisLeft.textColor = Color.WHITE // Left Y-axis labels
            barChart.axisRight.textColor = Color.WHITE // Right Y-axis labels
            barChart.legend.textColor = Color.WHITE // Legend labels
            barChart.axisLeft.textColor = Color.WHITE
            barDataSet1.valueTextColor = Color.WHITE
            barDataSet2.valueTextColor = Color.WHITE
        }
        else {
            barDataSet1.color = ContextCompat.getColor(this, R.color.md_theme_light_primary)
            barDataSet2.color = ContextCompat.getColor(this, R.color.md_theme_light_tertiary)
        }

        val barData = BarData(barDataSet1, barDataSet2)
        barData.barWidth = 0.4f

        barChart.data = barData

        val xAxis = barChart.xAxis
        xAxis.setDrawGridLines(false)
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setCenterAxisLabels(true)
//        xAxis.granularity = 0.95f

        xAxis.granularity = 1f // Set the granularity to 1 to display all labels

        val xAxisValueFormatter = IndexAxisValueFormatter(rolls)
        xAxis.valueFormatter = xAxisValueFormatter

        barChart.zoom(entries1.size.toFloat()/7.5f, 0f, 0f, 0f)

        barChart.axisRight.isEnabled = false
        barChart.axisLeft.isEnabled = true
        barChart.axisLeft.axisMinimum = 0f
        barChart.axisLeft.axisMaximum = 100f
        barChart.axisLeft.granularity = 10f

        val groupSpace = 0.18f
        val barWidth = 0.4f
        val barSpace = 0.01f
        xAxis.axisMinimum = 0f
        xAxis.axisMaximum = entries1.size.toFloat()
        val totalBarWidth = (barWidth + barSpace) * 2 + groupSpace
        val startOffset = (1 - totalBarWidth) / 2
        barChart.xAxis.axisMinimum = 0f - startOffset
        barChart.groupBars(0f, groupSpace, barSpace)

        xAxis.xOffset = -(barWidth / 2) // Adjust the x-axis label offset
        
        barChart.description = null

        barChart.isHighlightPerTapEnabled = false

        val barChartRender = CustomBarChartRender(barChart, barChart.animator, barChart.viewPortHandler)
        barChartRender.setRadius(25)
        barChartRender.initBuffers()
        barChart.renderer = barChartRender

        barChart.invalidate()
    }
    private fun isDarkTheme(): Boolean {
        val currentNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return currentNightMode == Configuration.UI_MODE_NIGHT_YES
    }


}