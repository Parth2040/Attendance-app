package com.meet.attenadmin

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import android.view.View
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.meet.attenadmin.database.AppDB
import com.meet.attenadmin.databinding.ActivityDetailsBinding
import kotlinx.coroutines.launch

class Details : AppCompatActivity() {

    lateinit var binding:ActivityDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
//        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        binding = ActivityDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadSignIn()

        val sharedPreferences = getSharedPreferences("admin", Context.MODE_PRIVATE)

        binding.collegeEdt.setText(sharedPreferences.getString("myCollege","").toString())

        binding.save.setOnClickListener {

            val first = binding.fnameEdt.text.toString().trim()
            val last = binding.lnameEdt.text.toString().trim()
            if(first==""){
                binding.fname.error = "Enter your name"
                return@setOnClickListener
            }
            if(binding.collegeEdt.text.toString().trim()==""){
                binding.college.error = "Enter institute name"
                return@setOnClickListener
            }
            LocalUser.setName(this, "$first $last".trim().replace("~", ""))
            val editor =  sharedPreferences.edit()
            editor.putString("myCollege",binding.collegeEdt.text.toString().trim())
            editor.apply()
            Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
            finish()
        }

        binding.signOut.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Sign out ?")
                .setIcon(R.drawable.warning)
                .setCancelable(true)
                .setMessage("• All your history records and subjects data will get reset as it is stored locally. YOU WON'T BE ABLE TO RETRIEVE THIS DATA.\n• Please save all important data before proceeding.")
                .setNeutralButton("Cancel") { _, _ -> }
                .setNegativeButton("No") { _, _ -> }
                .setPositiveButton("Yes") { _, _ ->
                    lifecycleScope.launch {
                        AppDB.getInstance(this@Details).historyDAO().deleteAllUsers()
                        AppDB.getInstance(this@Details).subjectDAO().deleteAllUsers()
                        LocalUser.clear(this@Details)
                        Toast.makeText(this@Details, "Signing out...", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this@Details,SignIn::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                    }
                }
                .show()
        }

        binding.clearHistory.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Clear History ?")
                .setIcon(R.drawable.warning)
                .setCancelable(true)
                .setMessage("• All your history records data will get reset. YOU WON'T BE ABLE TO RETRIEVE THIS DATA.\n• Please save all important data before proceeding.")
                .setNeutralButton("Cancel") { _, _ -> }
                .setNegativeButton("No") { _, _ -> }
                .setPositiveButton("Yes") { _, _ ->
                    lifecycleScope.launch {
                        AppDB.getInstance(this@Details).historyDAO().deleteAllUsers()
                        Toast.makeText(this@Details, "History Cleared...", Toast.LENGTH_SHORT).show()
                    }
                }
                .show()
        }

        binding.deleteAccount.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Delete Account ?")
                .setCancelable(true)
                .setMessage("Deleting account is a one time step that can't be undone.\n • You can never create a new account with same email address.\n • Deleting your account is permanent and cannot be undone.\n • All your data, including profile, history and usage, will be removed.")
                .setNeutralButton("Cancel") { _, _ -> }
                .setNegativeButton("No") { _, _ -> }
                .setPositiveButton("Yes") { _, _ ->
                    //todo work with api calls
//                    println("delete")
                }
                .show()
        }
    }

    private fun loadSignIn() {
        if(!LocalUser.isSetUp(this)){
            startActivity(Intent(this,SignIn::class.java))
            finish()
            return
        }
        val name = LocalUser.name(this)
        binding.fnameEdt.setText(name.substringBefore(" "))
        binding.lnameEdt.setText(if (name.contains(" ")) name.substringAfter(" ") else "")
        binding.fnameEdt.isEnabled = true
        binding.lnameEdt.isEnabled = true
        binding.email.visibility = View.GONE
        // No online account any more, so there is nothing to delete remotely.
        binding.deleteAccount.visibility = View.GONE
        binding.imageView5.setImageResource(R.drawable.round_account_circle_24)
    }
}
