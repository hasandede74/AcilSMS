package com.acilsms.app

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.acilsms.app.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadSettings()

        binding.btnSave.setOnClickListener {
            saveSettings()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences("AcilSMS", MODE_PRIVATE)
        binding.etPhone1.setText(prefs.getString("phone1", ""))
        binding.etPhone2.setText(prefs.getString("phone2", ""))
        binding.etPhone3.setText(prefs.getString("phone3", ""))
        binding.etMessage.setText(prefs.getString("message", "ACİL YARDIM! Lütfen beni arayın, yardıma ihtiyacım var."))
    }

    private fun saveSettings() {
        val phone1 = binding.etPhone1.text.toString().trim()
        val phone2 = binding.etPhone2.text.toString().trim()
        val phone3 = binding.etPhone3.text.toString().trim()
        val message = binding.etMessage.text.toString().trim()

        if (phone1.isEmpty() && phone2.isEmpty() && phone3.isEmpty()) {
            Toast.makeText(this, "En az bir telefon numarası giriniz!", Toast.LENGTH_SHORT).show()
            return
        }
        if (message.isEmpty()) {
            Toast.makeText(this, "Mesaj boş olamaz!", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("AcilSMS", MODE_PRIVATE)
        prefs.edit().apply {
            putString("phone1", phone1)
            putString("phone2", phone2)
            putString("phone3", phone3)
            putString("message", message)
            apply()
        }

        Toast.makeText(this, "Ayarlar kaydedildi ✓", Toast.LENGTH_SHORT).show()
        finish()
    }
}
