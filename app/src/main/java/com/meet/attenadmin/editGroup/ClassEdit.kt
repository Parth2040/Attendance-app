package com.meet.attenadmin.editGroup

import android.os.Build
import android.os.Bundle
import android.window.OnBackInvokedDispatcher
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.viewModelScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.meet.attenadmin.R
import com.meet.attenadmin.databinding.ActivityClassEditBinding
import kotlinx.coroutines.launch

class ClassEdit : AppCompatActivity() {

    private val viewModel: EditModel by viewModels()

    private lateinit var binding:ActivityClassEditBinding
    private lateinit var classDetail :ClassDetail
    private val addRoll = AddRoll()
    private var isNext = false

    interface ForNext{
        fun next()
        fun prev()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        DynamicColors.applyToActivityIfAvailable(this)
        binding = ActivityClassEditBinding.inflate(layoutInflater)
        setContentView(binding.root)

        try {
            viewModel.viewModelScope.launch {
                if (intent.getBooleanExtra("edit",false)) {
                    viewModel.setEdit(intent.getLongExtra("id", 0), this@ClassEdit)
                }
                classDetail = ClassDetail()
                val ft = supportFragmentManager
                    .beginTransaction()
                    .replace(binding.mainLay.id, classDetail)
                ft.commit()
            }
        }
        catch (_:Exception){}

        viewModel.forNext = object:ForNext{
            override fun next() {
                nextFrag()
            }

            override fun prev() {
               prevFrag()
            }

        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ) {
                if(isNext){
                    prevFrag()
                }
                else{
                    if(viewModel.isEdit){
                        MaterialAlertDialogBuilder(this)
                            .setTitle("Save Changes ?")
                            .setIcon(R.drawable.warning)
                            .setCancelable(true)
                            .setMessage("Do you want to save your work ?")
                            .setNeutralButton("Cancel") { _, _ -> }
                            .setNegativeButton("No") { _, _ ->
                                finish()
                            }
                            .setPositiveButton("Yes") { _, _ ->
                                viewModel.save(this)
                                finish()
                            }
                            .show()
                    }
                    else{
                        finish()
                    }
                }
            }
        } else {
            onBackPressedDispatcher.addCallback(this /* lifecycle owner */, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if(isNext){
                        prevFrag()
                    }
                    else{
                        if(viewModel.isEdit){
                            MaterialAlertDialogBuilder(this@ClassEdit)
                                .setTitle("Save Changes ?")
                                .setIcon(R.drawable.warning)
                                .setCancelable(true)
                                .setMessage("Do you want to save your work ?")
                                .setNeutralButton("Cancel") { _, _ -> }
                                .setNegativeButton("No") { _, _ ->
                                    finish()
                                }
                                .setPositiveButton("Yes") { _, _ ->
                                    viewModel.save(this@ClassEdit)
                                    finish()
                                }
                                .show()
                        }
                        else{
                            finish()
                        }
                    }
                }
            })
        }

    }

    private fun nextFrag () {
        isNext = true
        val ft1 = supportFragmentManager
            .beginTransaction()
            .replace(binding.mainLay.id, addRoll)
        ft1.commit()
    }

    private fun prevFrag () {
        isNext = false
        val ft1 = supportFragmentManager
            .beginTransaction()
            .replace(binding.mainLay.id, classDetail)
        ft1.commit()
    }

}