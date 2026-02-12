package com.meet.attenadmin.explore

import com.meet.attenadmin.R

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.databinding.ActivityScoreDetailBinding
import kotlinx.coroutines.launch
import kotlin.math.round

class ScoreDetail : AppCompatActivity() {

    private lateinit var binding: ActivityScoreDetailBinding

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        DynamicColors.applyToActivityIfAvailable(this)
        binding = ActivityScoreDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.topAppBar.setNavigationOnClickListener { finish() }

            val subId = intent.getLongExtra("SubId",0L)
            val roll = intent.getStringExtra("roll")!!

            binding.topAppBar.title = roll
            lifecycleScope.launch {
                val obj = AppDB.getInstance(this@ScoreDetail).historyDAO().getPresentAbsentCnt(subId,roll)
                val sub =  AppDB.getInstance(this@ScoreDetail).subjectDAO().getSubject(subId)

                binding.singleChar.text = sub.subName.slice(0..0).uppercase()
                binding.subject.text = "${sub.subName} ${sub.sem} ${sub.div}".trim()
                val allTotal = obj.theoryTotal + obj.practicalTotal
                binding.percentage.text = if (allTotal == 0) "0" else (round((obj.theoryPresent + obj.practicalPresent).toFloat() / allTotal.toFloat() * 100)).toInt().toString()

                fun pct(p: Int, t: Int) = (if (t == 0) 0 else (p.toFloat() / t.toFloat() * 100).toInt()).toString() + " %"
                val hasTheoryData = sub.hasTheory || obj.theoryTotal > 0
                val hasPracData = sub.hasPractical || obj.practicalTotal > 0

                if (hasPracData && !hasTheoryData) {
                    // Practical-only subject: show its numbers in the first block
                    binding.theoryLabel.setText(R.string.practical)
                    binding.theoryPresent.text = obj.practicalPresent.toString()
                    binding.theoryTotal.text = obj.practicalTotal.toString()
                    binding.theoryAbsent.text = (obj.practicalTotal - obj.practicalPresent).toString()
                    binding.theoryPercent.text = pct(obj.practicalPresent, obj.practicalTotal)
                    binding.practicals.visibility = View.GONE
                } else {
                    // No type chosen: the sessions are simply "Sessions"
                    if (!sub.hasTheory && !sub.hasPractical) binding.theoryLabel.text = "Sessions"
                    binding.theoryPresent.text = obj.theoryPresent.toString()
                    binding.theoryTotal.text = obj.theoryTotal.toString()
                    binding.theoryAbsent.text = (obj.theoryTotal - obj.theoryPresent).toString()
                    binding.theoryPercent.text = pct(obj.theoryPresent, obj.theoryTotal)

                    binding.practicals.visibility = if (hasPracData) View.VISIBLE else View.GONE
                    binding.practicalPresent.text = obj.practicalPresent.toString()
                    binding.practicalTotal.text = obj.practicalTotal.toString()
                    binding.practicalAbsent.text = (obj.practicalTotal - obj.practicalPresent).toString()
                    binding.practicalPercent.text = pct(obj.practicalPresent, obj.practicalTotal)
                }
            }

        binding.floatingActionButton2.setOnClickListener{
            share()
        }
    }

    private fun share() {

        var text = "Roll number: ${binding.topAppBar.title}\n"
        text += "Subject: ${binding.subject.text}\n"
        text += "Attendance Average: ${binding.percentage.text}\n"
        text += "Theory Average: ${binding.theoryPercent.text}\n"
        text += "Theory Present Count: ${binding.theoryPresent.text}\n"
        text += "Theory Absent Count: ${binding.theoryAbsent.text}\n"
        text += "Theory Total Count: ${binding.theoryTotal.text}\n"
        text += "Practical Average: ${binding.practicalPercent.text}\n"
        text += "Practical Present Count: ${binding.practicalPresent.text}\n"
        text += "Practical Absent Count: ${binding.practicalAbsent.text}\n"
        text += "Practical Total Count: ${binding.practicalTotal.text}\n"

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(intent, "Share via"))
    }
}