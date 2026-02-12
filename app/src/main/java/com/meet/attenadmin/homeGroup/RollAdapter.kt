package com.meet.attenadmin.homeGroup

import android.content.Context
import android.content.res.Configuration
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.recyclerview.widget.RecyclerView
import com.meet.attenadmin.R
import com.meet.attenadmin.RollBox

/**
 * Grid of roll-number cards. Tapping a card asks [onTap] for the next state
 * (present -> absent -> not marked) and recolours the card.
 */
class RollAdapter(
    private val mContext: Context,
    private val width: Int,
    private val data: ArrayList<RollBox>,
    private val onTap: (RollBox) -> Boolean?
) : RecyclerView.Adapter<RollAdapter.Holder>() {

    private val isNight = mContext.resources?.configuration?.uiMode?.and(Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    private val bgAbsent = colorDr(R.drawable.rounded, if (isNight) R.color.md_theme_dark_errorContainer else R.color.md_theme_light_errorContainer)
    private val bgPresent = colorDr(R.drawable.rounded, if (isNight) R.color.md_theme_dark_greenContainer else R.color.md_theme_light_greenContainer)
    private val bgNeutral = colorDr(R.drawable.rounded, if (isNight) R.color.md_theme_dark_surfaceVariant else R.color.md_theme_light_surfaceVariant)

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tv: TextView = itemView.findViewById(R.id.roll_txt)
        val lay: CardView = itemView.findViewById(R.id.lay)
        val outer: FrameLayout = itemView.findViewById(R.id.outer)
        val lockimg: ImageView = itemView.findViewById(R.id.locking)
        val name: TextView = itemView.findViewById(R.id.name)

        init {
            outer.setOnClickListener {
                val pos = absoluteAdapterPosition
                if (pos == RecyclerView.NO_POSITION || pos >= data.size) return@setOnClickListener
                val d = data[pos]
                d.isAbsent = onTap(d)
                if (pos < data.size && data[pos] === d) notifyItemChanged(pos)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.singleview, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val d = data[position]
        holder.tv.text = d.roll
        holder.outer.layoutParams = LinearLayout.LayoutParams(width, holder.outer.layoutParams.height)
        holder.lockimg.visibility = View.GONE
        holder.name.visibility = View.GONE
        when (d.isAbsent) {
            true -> {
                holder.lay.background = bgAbsent
                holder.tv.setTextColor(color(if (isNight) R.color.md_theme_dark_onErrorContainer else R.color.md_theme_light_onErrorContainer))
            }
            false -> {
                holder.lay.background = bgPresent
                holder.tv.setTextColor(color(if (isNight) R.color.md_theme_dark_onGreenContainer else R.color.md_theme_light_onGreenContainer))
            }
            null -> {
                holder.lay.background = bgNeutral
                holder.tv.setTextColor(color(if (isNight) R.color.md_theme_dark_onSurfaceVariant else R.color.md_theme_light_onSurfaceVariant))
            }
        }
    }

    override fun getItemCount(): Int = data.size

    @android.annotation.SuppressLint("NotifyDataSetChanged")
    fun replaceAll(items: List<RollBox>) {
        data.clear()
        data.addAll(items)
        notifyDataSetChanged()
    }

    private fun color(id: Int) = ContextCompat.getColor(mContext, id)

    private fun colorDr(drawableId: Int, colorId: Int): Drawable {
        val drawable = ContextCompat.getDrawable(mContext, drawableId)
        val wrapped = DrawableCompat.wrap(drawable!!.mutate())
        DrawableCompat.setTint(wrapped, ContextCompat.getColor(mContext, colorId))
        return wrapped
    }
}
