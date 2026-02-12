package com.meet.attenadmin

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import com.meet.attenadmin.databinding.ActivitySettingBinding

class Setting : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        DynamicColors.applyToActivityIfAvailable(this)
        val binding = ActivitySettingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.optionBackup.setOnClickListener { saveBackup.launch(Backup.suggestedName()) }
        binding.optionRestore.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Restore data?")
                .setIcon(R.drawable.warning)
                .setMessage("Pick a backup file. Everything currently in the app will be replaced by the backup.")
                .setNegativeButton("Cancel") { _, _ -> }
                .setPositiveButton("Pick file") { _, _ -> pickBackup.launch(arrayOf("*/*")) }
                .show()
        }

        binding.option1.setOnClickListener {
            startActivity(Intent(this@Setting,Details::class.java))
        }

        // College Wi-Fi auto login needed the internet; it is hidden in the offline app.
        binding.option3.visibility = android.view.View.GONE

        // About Developer and the app version row are not shown
        binding.optionLast.visibility = android.view.View.GONE
        (binding.version.parent as android.view.View).visibility = android.view.View.GONE

    }

    // "Back up data": the teacher chooses where to save the file (phone, Google Drive, ...)
    private val saveBackup = registerForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri == null) return@registerForActivityResult
        val loading = showLoadingDialog(this)
        lifecycleScope.launch {
            try {
                Backup.export(this@Setting, uri)
                Toast.makeText(this@Setting, "Backup saved", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Toast.makeText(this@Setting, "Could not save the backup", Toast.LENGTH_LONG).show()
            } finally {
                loading.dismiss()
            }
        }
    }

    // "Restore data": check the picked file, confirm, then replace the data and restart the app
    private val pickBackup = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@registerForActivityResult
        val loading = showLoadingDialog(this)
        lifecycleScope.launch {
            val summary = try {
                Backup.check(this@Setting, uri)
            } catch (e: Exception) {
                loading.dismiss()
                MaterialAlertDialogBuilder(this@Setting)
                    .setTitle("Can't restore")
                    .setMessage(e.message ?: "This file can't be restored.")
                    .setPositiveButton("OK") { _, _ -> }
                    .show()
                return@launch
            }
            loading.dismiss()
            MaterialAlertDialogBuilder(this@Setting)
                .setTitle("Replace all data?")
                .setIcon(R.drawable.warning)
                .setMessage("This backup has ${summary.subjects} subject(s) and ${summary.sessions} attendance session(s).\n\nAll subjects and attendance now in the app will be replaced. This can't be undone.")
                .setCancelable(false)
                .setNegativeButton("Cancel") { _, _ -> Backup.discardChecked(this@Setting) }
                .setPositiveButton("Restore") { _, _ -> restore() }
                .show()
        }
    }

    private fun restore() {
        val loading = showLoadingDialog(this)
        lifecycleScope.launch {
            try {
                Backup.replaceData(this@Setting)
            } catch (e: Exception) {
                loading.dismiss()
                Toast.makeText(this@Setting, "Restore failed", Toast.LENGTH_LONG).show()
                return@launch
            }
            Toast.makeText(this@Setting, "Data restored", Toast.LENGTH_SHORT).show()
            // Start fresh so every screen reads the restored data
            val i = packageManager.getLaunchIntentForPackage(packageName)!!
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(i)
            finishAffinity()
            Runtime.getRuntime().exit(0)
        }
    }
}
