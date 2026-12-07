package com.example.storagelab // keep your existing package name

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask4Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Creates /data/data/<package>/shared_prefs/app_settings.xml
        val prefs = getSharedPreferences("app_settings", MODE_PRIVATE)

        // 1. Save preferences
        b.btnSavePrefs.setOnClickListener {
            val name = b.etUsername.text.toString().ifBlank { "Guest" }
            val size = b.etFontSize.text.toString().toIntOrNull() ?: 16
            val dark = b.cbDarkMode.isChecked

            prefs.edit()
                .putString("username", name)
                .putInt("font_size", size)
                .putBoolean("dark_mode", dark)
                .apply()

            show("Saved -> username=$name, font_size=$size, dark_mode=$dark")
        }

        // 2. Load preferences
        b.btnLoadPrefs.setOnClickListener {
            val name = prefs.getString("username", "Not set")
            val size = prefs.getInt("font_size", 16)
            val dark = prefs.getBoolean("dark_mode", false)

            b.etUsername.setText(name)
            b.etFontSize.setText(size.toString())
            b.cbDarkMode.isChecked = dark
            b.tvOutput.textSize = size.toFloat()

            show("Loaded -> username=$name, font_size=$size, dark_mode=$dark")
        }

        // 3. Clear all preferences
        b.btnClearPrefs.setOnClickListener {
            prefs.edit().clear().apply()
            b.etUsername.text.clear()
            b.etFontSize.text.clear()
            b.cbDarkMode.isChecked = false
            b.tvOutput.textSize = 14f
            show("Cleared all SharedPreferences")
        }
    }
}