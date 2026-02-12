package com.meet.attenadmin.maingroup

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.meet.attenadmin.R
import com.meet.attenadmin.database.HistoryDAO
import com.meet.attenadmin.homeGroup.Home
import java.util.Calendar

class HistoryAdapter(private val dataList:ArrayList<HistoryDAO.HistoryHistory>, private val context:Context) : RecyclerView.Adapter<HistoryAdapter.Holder>() {

    private val mnths = arrayOf("January","February","March","April","May","June","July","August","September","October","November","December")

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val className = itemView.findViewById<TextView>(R.id.class_name)
        val classDetail = itemView.findViewById<TextView>(R.id.class_detail)
        val singleChar = itemView.findViewById<TextView>(R.id.single_char)
        val batchName = itemView.findViewById<TextView>(R.id.batch_name)
        val wasBatch = itemView.findViewById<MaterialCardView>(R.id.wasBatch)
        val wasPractical = itemView.findViewById<MaterialCardView>(R.id.wasPractical)
        val lay = itemView.findViewById<LinearLayout>(R.id.click_lay)
        init {
            lay.setOnClickListener {
                val o = dataList[absoluteAdapterPosition]
                val i = Intent(context,Home::class.java)
                i.putExtra("edit",true)
                i.putExtra("transactionId",o.id)
                context.startActivity(i)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
        val view: View = inflater.inflate(R.layout.adapter_history, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: Holder, position: Int) {
        val myObj = dataList[position]
        holder.singleChar.text = myObj.subName.slice(0..0).uppercase()
        holder.className.text = "${myObj.subName} ${myObj.sem} ${myObj.div}"
        val c = myObj.dateNtime
        val amPm = if (c.get(Calendar.AM_PM)==1) "PM" else "AM"
        val hr = if (c.get(Calendar.HOUR).toString().length==1) c.get(Calendar.HOUR).toString().replace("0","12") else c.get(Calendar.HOUR)
        holder.classDetail.text = "${mnths[c.get(Calendar.MONTH)]} ${c.get(Calendar.DATE)}, ${c.get(Calendar.YEAR)} • $hr:${String.format("%02d",c.get(Calendar.MINUTE))} $amPm"

        if(myObj.isBatch2!=null){
            if(!myObj.isBatch2){
                holder.batchName.text = "Batch 1"
                holder.wasBatch.visibility = View.VISIBLE
            }
            else{
                holder.batchName.text = "Batch 2"
                holder.wasBatch.visibility = View.VISIBLE
            }
        }

        if(myObj.isPractical){
            holder.wasPractical.visibility = View.VISIBLE
        }
    }

    fun addData(res: List<HistoryDAO.HistoryHistory>) {
        val ps = dataList.size
        dataList.addAll(res)
//        println(dataList)
        notifyItemRangeInserted(ps,dataList.size-1)
    }
}