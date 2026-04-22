package com.acilsms.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CountDownTimer
import android.telephony.SmsManager
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.acilsms.app.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var countDownTimer: CountDownTimer? = null
    private var isSending = false

    companion object {
        const val SMS_PERMISSION_CODE = 101
        const val COUNTDOWN_SECONDS = 5L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Kilit ekranında göster
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )

        setupUI()
    }

    private fun setupUI() {
        // Acil butonuna basılınca geri sayaç başlat
        binding.btnEmergency.setOnClickListener {
            if (!isSending) {
                startCountdown()
            }
        }

        // İptal butonu
        binding.btnCancel.setOnClickListener {
            cancelCountdown()
        }

        // Ayarlar butonu
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun startCountdown() {
        val prefs = getSharedPreferences("AcilSMS", MODE_PRIVATE)
        val phone1 = prefs.getString("phone1", "") ?: ""
        val phone2 = prefs.getString("phone2", "") ?: ""
        val phone3 = prefs.getString("phone3", "") ?: ""
        val message = prefs.getString("message", "") ?: ""

        if (phone1.isEmpty() && phone2.isEmpty() && phone3.isEmpty()) {
            Toast.makeText(this, "Lütfen önce ayarlardan numara giriniz!", Toast.LENGTH_LONG).show()
            return
        }
        if (message.isEmpty()) {
            Toast.makeText(this, "Lütfen önce ayarlardan mesaj giriniz!", Toast.LENGTH_LONG).show()
            return
        }

        isSending = true
        binding.btnEmergency.isEnabled = false
        binding.layoutCountdown.visibility = android.view.View.VISIBLE
        binding.btnCancel.visibility = android.view.View.VISIBLE

        countDownTimer = object : CountDownTimer(COUNTDOWN_SECONDS * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsLeft = (millisUntilFinished / 1000) + 1
                binding.tvCountdown.text = secondsLeft.toString()
                binding.tvCountdownLabel.text = "saniye sonra SMS gönderilecek"
            }

            override fun onFinish() {
                binding.layoutCountdown.visibility = android.view.View.GONE
                binding.btnCancel.visibility = android.view.View.GONE
                checkPermissionAndSend()
            }
        }.start()
    }

    private fun cancelCountdown() {
        countDownTimer?.cancel()
        countDownTimer = null
        isSending = false
        binding.btnEmergency.isEnabled = true
        binding.layoutCountdown.visibility = android.view.View.GONE
        binding.btnCancel.visibility = android.view.View.GONE
        Toast.makeText(this, "İptal edildi.", Toast.LENGTH_SHORT).show()
    }

    private fun checkPermissionAndSend() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.SEND_SMS),
                SMS_PERMISSION_CODE
            )
        } else {
            sendEmergencySMS()
        }
    }

    private fun sendEmergencySMS() {
        val prefs = getSharedPreferences("AcilSMS", MODE_PRIVATE)
        val phones = listOf(
            prefs.getString("phone1", "") ?: "",
            prefs.getString("phone2", "") ?: "",
            prefs.getString("phone3", "") ?: ""
        ).filter { it.isNotEmpty() }

        val message = prefs.getString("message", "") ?: ""
        val smsManager = SmsManager.getDefault()
        var successCount = 0

        phones.forEach { phone ->
            try {
                smsManager.sendTextMessage(phone, null, message, null, null)
                successCount++
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        isSending = false
        binding.btnEmergency.isEnabled = true

        if (successCount > 0) {
            binding.tvStatus.text = "✓ SMS $successCount kişiye gönderildi!"
            binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.success_green))
            binding.tvStatus.visibility = android.view.View.VISIBLE

            // 5 saniye sonra durum mesajını gizle
            binding.tvStatus.postDelayed({
                binding.tvStatus.visibility = android.view.View.GONE
            }, 5000)
        } else {
            Toast.makeText(this, "SMS gönderilemedi! Lütfen tekrar deneyin.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendEmergencySMS()
            } else {
                isSending = false
                binding.btnEmergency.isEnabled = true
                Toast.makeText(this, "SMS izni verilmedi!", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
