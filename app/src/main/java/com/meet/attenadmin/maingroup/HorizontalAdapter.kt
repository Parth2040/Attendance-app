package com.meet.attenadmin.maingroup

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButtonToggleGroup
import com.meet.attenadmin.R
import com.meet.attenadmin.database.SubjectDAO
import com.meet.attenadmin.editGroup.ClassEdit
import com.meet.attenadmin.explore.Explore
import com.meet.attenadmin.homeGroup.Home

class HorizontalAdapter(
    private val context: Context,
    private val data: List<SubjectDAO.SubjectHome>
) : RecyclerView.Adapter<HorizontalAdapter.Holder>() {

    var holders = ArrayList<Holder>()

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView){
        private var submit:Button
        var tick:ImageView
        var editLay:LinearLayout
        private var clickLay:LinearLayout
        var subName:TextView
        var single:TextView
        var lecture:LinearLayout
        var toggleButton3:MaterialButtonToggleGroup
        private var toggleButton2:MaterialButtonToggleGroup
        private var prac:Button
        private var everyone:Button
        private var bat2:Button

        init {
            tick = itemView.findViewById(R.id.tick)
            editLay = itemView.findViewById(R.id.editLay)
            clickLay = itemView.findViewById(R.id.click_lay)
            subName = itemView.findViewById(R.id.sub_name)
            single = itemView.findViewById(R.id.single_char)
            lecture = itemView.findViewById(R.id.lecture)
            toggleButton3 = itemView.findViewById(R.id.toggleButton3)
            toggleButton2 = itemView.findViewById(R.id.toggleButton2)
            toggleButton2 = itemView.findViewById(R.id.toggleButton2)
            submit = itemView.findViewById(R.id.submit)
            prac = itemView.findViewById(R.id.prac)
            everyone = itemView.findViewById(R.id.everyone)
            bat2 = itemView.findViewById(R.id.bat2)

            clickLay.setOnLongClickListener {
                val i = Intent(context,ClassEdit::class.java)
                i.putExtra("edit",true)
                i.putExtra("id",data[absoluteAdapterPosition].id)
                context.startActivity(i)
                true
            }
            clickLay.setOnClickListener {
                val i = Intent(context,Explore::class.java)
                i.putExtra("id",data[absoluteAdapterPosition].id)
                context.startActivity(i)
            }
            submit.setOnClickListener {
                startAttendance(data[absoluteAdapterPosition])
            }
        }

        /** Opens the marking screen. Everyone starts present; tap a card to mark absent. */
        fun startAttendance(obj: SubjectDAO.SubjectHome) {
            val i = Intent(context, Home::class.java)
            i.putExtra("edit",false)
            i.putExtra("classId",obj.id)
            // Practical-only subjects record practical sessions; Theory-only and no-type subjects record normal ones.
            // (Only older subjects with both types show the Theory/Practical choice.)
            val isPractical = if (obj.hasTheory && obj.hasPractical) toggleButton2.checkedButtonId == prac.id
                              else obj.hasPractical
            i.putExtra("isPractical",isPractical)
            val hasBatches = obj.bat2 != null
            i.putExtra("isBatch2",hasBatches && toggleButton3.checkedButtonId == bat2.id)
            i.putExtra("isEveryone",!hasBatches || toggleButton3.checkedButtonId == everyone.id)
            closeOthers()
            context.startActivity(i)
        }
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
//        val view: View = inflater.inflate(R.layout.select_box, parent, false)
        val view: View = inflater.inflate(R.layout.adapter_main, parent, false)
        return Holder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.lecture.visibility = if (data[position].hasPractical && data[position].hasTheory) View.VISIBLE else View.GONE
        holder.toggleButton3.visibility = if (data[position].bat2 == null) View.GONE else View.VISIBLE

        holder.subName.text = "${data[position].subName} ${data[position].sem} ${data[position].div}".trim()
        holder.single.text = data[position].subName.slice(0..0).uppercase()

        holder.tick.setOnClickListener {
            val subject = data[holder.absoluteAdapterPosition]
            val needsChoice = (subject.hasPractical && subject.hasTheory) || subject.bat2 != null
            if (!needsChoice) {
                // Nothing to choose (no theory/practical split, no batches): go straight to marking
                holder.startAttendance(subject)
                return@setOnClickListener
            }
            val prev = holder.editLay.visibility == View.VISIBLE
            closeOthers()
            holder.editLay.visibility = if(prev) View.GONE else View.VISIBLE
        }
        holders.add(holder)
    }

    private fun closeOthers() {
        for (i in holders){
            i.editLay.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    fun getFirst():HorizontalAdapter.Holder{
        return holders[0]
    }
}