package com.meet.attenadmin.editGroup

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textview.MaterialTextView
import com.meet.attenadmin.R

class AddRollAdapter(
    private val context: Context,
    private val datalist:ArrayList<String>,
    private val renameModel: AddRoll.RenameModel,
    isNight: Boolean,
    private val isB1: Boolean
):RecyclerView.Adapter<AddRollAdapter.Holder>() {
//    private val isDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    private val coloring =
        if(isB1)
            if(isNight) R.color.md_theme_dark_primaryContainer else R.color.md_theme_light_primaryContainer
        else
            if(isNight) R.color.md_theme_dark_tertiaryContainer else R.color.md_theme_light_tertiaryContainer
//    if (isDynamic) if(isNight) com.google.android.material.R.color.m3_ref_palette_dynamic_tertiary30 else com.google.android.material.R.color.m3_ref_palette_dynamic_tertiary90 else if(isNight) R.color.md_theme_dark_tertiaryContainer else R.color.md_theme_light_tertiaryContainer

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView){
        val roll: TextView = itemView.findViewById(R.id.rollNo)
        private val img: ImageView = itemView.findViewById(R.id.editRoll)
        val lay:LinearLayout = itemView.findViewById(R.id.RollLay)

        init {
            img.setOnClickListener {
//                println(datalist)
//                println(isTColor)
                val dialog = Dialog(context)
                dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

                dialog.setContentView(R.layout.fragment_add_roll_dialogue_1)
                dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                dialog.setCancelable(false)

                val roll = dialog.findViewById<TextInputEditText>(R.id.roll)
                val ok = dialog.findViewById<Button>(R.id.AddRoll)
                val cancel = dialog.findViewById<Button>(R.id.cancel)
                dialog.findViewById<MaterialTextView>(R.id.head).text = context.getString(R.string.edit_roll_number)

                roll.setText(datalist[absoluteAdapterPosition])

                ok.setOnClickListener {
                    dialog.dismiss()
                    renameModel.rename(datalist[absoluteAdapterPosition], roll.text.toString(), isB1)
                    datalist[absoluteAdapterPosition] = roll.text.toString()
                    notifyItemChanged(absoluteAdapterPosition)
                }

                cancel.setOnClickListener {
                    dialog.dismiss()
                }

                dialog.show()
            }
            lay.setOnClickListener { img.performClick() }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val inflater = LayoutInflater.from(parent.context)
        val view: View = inflater.inflate(R.layout.fragment_add_roll_adapter, parent, false)
        return Holder(view)
    }

    override fun getItemCount(): Int {
        return datalist.size
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.roll.text = datalist[position]
        holder.lay.setBackgroundColor(ContextCompat.getColor(context,coloring))
    }

    fun rollAt(pos:Int):String{
        return datalist[pos]
    }

    fun addItem() {
        notifyItemInserted(datalist.size - 1)
    }

    fun removeItem(position: Int) {
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, datalist.size)
    }

    fun addAutoRolls(count:Int){
        try {
            notifyItemRangeInserted(datalist.size-count,datalist.size)
        }catch (_:Exception){}
    }


}