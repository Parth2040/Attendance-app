package com.meet.attenadmin.maingroup

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.meet.attenadmin.R
import com.meet.attenadmin.Setting
import com.meet.attenadmin.databinding.ActivityMainBinding
import com.meet.attenadmin.editGroup.ClassEdit
import kotlin.system.exitProcess

class MainActivity : AppCompatActivity() {

    private lateinit var binding:ActivityMainBinding
    private lateinit var history:History
    private lateinit var save:Save
    private val attend = Attend()

    override fun onCreate(savedInstanceState: Bundle?) {
//        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.addFloatAtten.setOnClickListener {
            startActivity(Intent(this, ClassEdit::class.java))
        }

        binding.bottomNavigation.setOnItemSelectedListener {
            when(it.itemId){
                R.id.menu_item_Atten->{
                    binding.addFloatAtten.visibility = View.VISIBLE
                    val ft = supportFragmentManager
                        .beginTransaction()
                        .replace(binding.mainLay.id, attend)
                    ft.commit()
                }
                R.id.menu_item_history->{
                    binding.addFloatAtten.visibility = View.GONE
                    if(!this::history.isInitialized){
                        history = History()
                    }
                    val ft = supportFragmentManager
                        .beginTransaction()
                        .replace(binding.mainLay.id, history)
                    ft.commit()
                }
                R.id.menu_item_save->{
                    binding.addFloatAtten.visibility = View.GONE
                    if(!this::save.isInitialized){
                        save = Save()
                    }
                    val ft = supportFragmentManager
                        .beginTransaction()
                        .replace(binding.mainLay.id, save)
                    ft.commit()
                }
            }
            true
        }

        binding.topAppBar.setOnMenuItemClickListener {
            startActivity(Intent(this,Setting::class.java))
            true
        }

        val ft = supportFragmentManager
            .beginTransaction()
            .replace(binding.mainLay.id, attend)
        ft.commit()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) {
                finishAffinity()
                exitProcess(0)
            }
        }
        else {
            onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    finishAffinity()
                    exitProcess(0)
                }
            })
        }
    }
}