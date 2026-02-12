package com.meet.attenadmin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment

class MyIntroFragment(val bg: Int, val img: Int, val title: String = "", val desc: String = "") : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_my_intro, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireView().findViewById<ConstraintLayout>(R.id.main).setBackgroundResource(bg)
        requireView().findViewById<ImageView>(R.id.image).setImageResource(img)
        requireView().findViewById<TextView>(R.id.title).text = title
        requireView().findViewById<TextView>(R.id.description).text = desc

        // The old "get the student app" button is not used any more.
        requireView().findViewById<Button>(R.id.button).visibility = View.GONE
    }

}