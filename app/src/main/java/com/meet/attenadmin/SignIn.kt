package com.meet.attenadmin

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.meet.attenadmin.databinding.ActivitySignInBinding
import com.meet.attenadmin.maingroup.MainActivity

/** Welcome screen: asks for the teacher's name instead of Google sign-in. */
class SignIn : AppCompatActivity() {

    private lateinit var binding: ActivitySignInBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The old terms/privacy links pointed at the retired website.
        binding.info.visibility = View.GONE

        binding.nameEdt.setText(LocalUser.name(this))
        binding.nameEdt.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(binding.nameEdt.windowToken, 0)
                true
            } else {
                false
            }
        }

        binding.google.setOnClickListener {
            val name = binding.nameEdt.text.toString().trim()
            if (name.isEmpty()) {
                binding.nameLayout.error = "Enter your name"
                return@setOnClickListener
            }
            binding.nameLayout.error = null
            LocalUser.setName(this, name.replace("~", ""))
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        var back = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) {
                if(System.currentTimeMillis().toInt()<back+2000){
                    finishAffinity()
                    finishAndRemoveTask()
                }
                else{
                    back = System.currentTimeMillis().toInt()
                    Toast.makeText(this@SignIn, "Press back again to exit", Toast.LENGTH_SHORT).show()
                }
            }
        }
        else {
            onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (System.currentTimeMillis().toInt() < back + 2000) {
                        finishAffinity()
                        finishAndRemoveTask()
                    } else {
                        back = System.currentTimeMillis().toInt()
                        Toast.makeText(
                            this@SignIn,
                            "Press back again to exit",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            })
        }

    }
}
