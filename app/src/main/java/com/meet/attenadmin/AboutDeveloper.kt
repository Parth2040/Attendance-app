package com.meet.attenadmin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.meet.attenadmin.databinding.ActivityAboutDeveloperBinding

class AboutDeveloper : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAboutDeveloperBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.version.text = BuildConfig.VERSION_NAME

        binding.linkedin.setOnClickListener {
            intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.linkedin.com/in/meet-patel-90416b226/"))
            startActivity(intent)
        }
        binding.instagram.setOnClickListener {
            intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/meetpatel_2801/"))
            startActivity(intent)
        }
        binding.github.setOnClickListener {
            intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/meet244/"))
            startActivity(intent)
        }
        binding.mail.setOnClickListener {
            val intent = Intent(Intent.ACTION_SENDTO)
            intent.data = Uri.parse("mailto:")
            intent.putExtra(Intent.EXTRA_EMAIL, arrayOf("meet2005pokar@gmail.com"))
            intent.putExtra(Intent.EXTRA_SUBJECT, "Hey, I am using your android app(Atten)!!")
            intent.putExtra(Intent.EXTRA_TEXT, "Hey Meet! I wanted to talk to you about ")
            startActivity(Intent.createChooser(intent,"Connect on mail using"))
        }
//        binding.send.setOnClickListener {
//            if(binding.message.text.toString()!="") {
//                val intent = Intent(Intent.ACTION_SENDTO)
//                intent.data = Uri.parse("mailto:")
//                intent.putExtra(Intent.EXTRA_EMAIL, arrayOf("meet2005pokar@gmail.com"))
//                intent.putExtra(
//                    Intent.EXTRA_SUBJECT,
//                    "Hey, I am using your android app(Attendance)!!"
//                )
//                intent.putExtra(
//                    Intent.EXTRA_TEXT,
//                    "Hey Meet! I wanted to tell to you that :\n" + binding.message.text.toString()
//                )
//                startActivity(Intent.createChooser(intent, "Connect on mail using"))
//            }
//        }
    }
}