package com.meet.attenadmin.explore

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.meet.attenadmin.R
import com.meet.attenadmin.RollPercent
import com.meet.attenadmin.databinding.ScoresAdapterBinding

class ScoresAdapter(
    private val context: Context,
    private val subId:Long,
    private val myRolls:ArrayList<RollPercent>
): RecyclerView.Adapter<ScoresAdapter.Holder>() {

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val roll: TextView = itemView.findViewById(R.id.rollNo)
        val percentCnt: TextView = itemView.findViewById(R.id.percent_cnt)
        private val lay: LinearLayout = itemView.findViewById(R.id.RollLay)
        val percent: TextView = itemView.findViewById(R.id.percent)
        val normalColor = percentCnt.textColors

        init {
            lay.setOnClickListener {
                val i = Intent(context,ScoreDetail::class.java)
                i.putExtra("SubId",subId)
                i.putExtra("roll",myRolls[absoluteAdapterPosition].roll)
                context.startActivity(i)
            }
            lay.setOnLongClickListener {
                if(sorted){
                    sortKarDescend()
                }
                else{
                    sortKarAscend()
                }
                true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ScoresAdapterBinding.inflate(inflater, parent, false)
        return Holder(binding.root)
    }


    override fun getItemCount(): Int {
        return myRolls.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.roll.text = myRolls[position].roll
        holder.percentCnt.text = myRolls[position].percent.toString().split(".")[0]
        holder.percent.text = ".${myRolls[position].percent.toString().split(".")[1]} %"
        // Students below the attendance limit are shown in red
        if (myRolls[position].roll in lowRolls) {
            val red = MaterialColors.getColor(holder.itemView, com.google.android.material.R.attr.colorError)
            holder.percentCnt.setTextColor(red)
            holder.percent.setTextColor(red)
        } else {
            holder.percentCnt.setTextColor(holder.normalColor)
            holder.percent.setTextColor(holder.normalColor)
        }
    }

    fun share() {

        var text = ""
        for(i in 0 until myRolls.size){
            text+="${myRolls[i].roll}     ${myRolls[i].percent} %\n"
        }

        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, text)
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }

    private var lowRolls: Set<String> = emptySet()

    @SuppressLint("NotifyDataSetChanged")
    fun highlight(rolls: Set<String>) {
        lowRolls = rolls
        notifyDataSetChanged()
    }

    private var sorted = false
    private var sortedAsc = true
    fun sortKarAscend(notify: Boolean = true){
        if(sorted){
            if(sortedAsc){ return }
            myRolls.reverse()
            sortedAsc = true
            notifyDataSetChanged()
            return
        }
        myRolls.sortBy { it.percent }
        sorted = true
        if(notify){
            notifyDataSetChanged()
        }
    }
    fun sortKarDescend(){
        if(sorted) {
            if(!sortedAsc){ return }
            myRolls.reverse()
            notifyDataSetChanged()
            sortedAsc = false
            return
        }
        sortKarAscend(false)
        sortKarDescend()
    }

}