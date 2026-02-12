package com.meet.attenadmin

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.meet.attenadmin.databinding.ActivitySplashBinding
import com.meet.attenadmin.maingroup.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class Splash : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
//        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        val binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        permissions()
    }

    private fun permissions() {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 111)
        }
        else if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 111)
        }
        else{
            lifecycleScope.launch {
                delay(1200)
                // No intro slides: go straight to the name screen (first run) or the app
                if(!LocalUser.isSetUp(this@Splash)) {
                    startActivity(Intent(this@Splash,SignIn::class.java))
                }
                else{
                    startActivity(Intent(this@Splash, MainActivity::class.java))
                }
            }
        }

    }
    override fun onRequestPermissionsResult(requestCode: Int,permissions: Array<out String>,grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when(requestCode){
            111 -> {
                if(grantResults.isEmpty()||grantResults[0] != PackageManager.PERMISSION_GRANTED){
                    Toast.makeText(this, "Please Allow this Permission", Toast.LENGTH_SHORT).show()
//                    println("Please Allow this Permission$permissions")
                }
                permissions()
            }
        }
    }
}