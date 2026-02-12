package com.meet.attenadmin

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import com.github.appintro.AppIntro2

class MyIntro : AppIntro2() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        addSlide(MyIntroFragment(R.drawable.bg,R.drawable.intro1,"Quick Attendance","Everyone starts present. Tap a roll number to mark it absent, tap again to make it present."))
        addSlide(MyIntroFragment(R.drawable.bg,R.drawable.intro2,"Accurate Records","This app stores attendance history, which can be exported as a CSV file, reducing paperwork and saving time."))
        addSlide(MyIntroFragment(R.drawable.bg,R.drawable.intro3,"Works Offline","Everything is saved on this phone. No internet, Bluetooth or account needed."))

        isWizardMode = true
    }

    override fun onDonePressed(currentFragment: Fragment?) {
        super.onDonePressed(currentFragment)
        getSharedPreferences("admin", Context.MODE_PRIVATE).edit().putBoolean("introNeed",true).apply()
        startActivity(Intent(this, SignIn::class.java))
    }
}