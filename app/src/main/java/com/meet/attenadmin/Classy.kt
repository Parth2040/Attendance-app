package com.meet.attenadmin

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window

class RollBox(
    val roll:String,
    // true -> absent  |  false -> present  |  null -> not marked yet
    var isAbsent:Boolean? = null
)

/**
 * Sorts roll numbers the way people expect: 1, 2, 10 (not 1, 10, 2), and A2 before A10.
 */
object RollOrder : Comparator<String> {
    private val chunk = Regex("\\d+|\\D+")
    override fun compare(a: String, b: String): Int {
        val pa = chunk.findAll(a).map { it.value }.toList()
        val pb = chunk.findAll(b).map { it.value }.toList()
        for (i in 0 until minOf(pa.size, pb.size)) {
            val x = pa[i]; val y = pb[i]
            val nx = x.toBigIntegerOrNull(); val ny = y.toBigIntegerOrNull()
            val c = if (nx != null && ny != null) nx.compareTo(ny) else x.compareTo(y, ignoreCase = true)
            if (c != 0) return c
        }
        return if (pa.size != pb.size) pa.size - pb.size else a.compareTo(b)
    }
}

class RollPercent(
    var roll:String,
    var percent:Float=0f
)

fun showLoadingDialog(context: Context): Dialog {
    val dialog = Dialog(context)
    dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
    dialog.setCancelable(false)
    dialog.setContentView(R.layout.loading)
    dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

    // Show the dialog
    dialog.show()

    return dialog
}