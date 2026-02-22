package com.example.financeasistent

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import com.google.android.material.snackbar.Snackbar

class Information : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.information)

        val backButton: Button = findViewById(R.id.backButton2)
        val container: LinearLayout = findViewById(R.id.grafik)
        val sharedPref = getSharedPreferences("finance_data", MODE_PRIVATE)
        val data = sharedPref.getString("operations_list", null)
        val categoryTotals = mutableMapOf<String, Int>()
        var totalExpense = 0

        // --- уведомление и Snackbar при переходе ---
        showActivityNotification("Переход", "Вы перешли на экран информации")
        Snackbar.make(findViewById(android.R.id.content),
            "Переход на экран информации", Snackbar.LENGTH_SHORT).show()

        backButton.setOnClickListener {
            Snackbar.make(findViewById(android.R.id.content),
                "Возврат на главный экран", Snackbar.LENGTH_SHORT).show()

            finish()
        }

        if (!data.isNullOrEmpty()) {
            val items = data.split(";")
            for (item in items) {
                val parts = item.split("|")
                if (parts.size == 4) {
                    val category = parts[1].ifBlank { "Без категории" }
                    val amount = parts[2].toIntOrNull() ?: 0
                    val type = parts[3]

                    if (type == "Расход") {
                        categoryTotals[category] = (categoryTotals[category] ?: 0) + amount
                        totalExpense += amount
                    }
                }
            }
        }

        // Добавляем надпись и строку для каждой категории
        for ((category, sum) in categoryTotals) {
            val label = TextView(this).apply {
                text = "$category: $sum"
                textSize = 16f
            }
            container.addView(label)

            val progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = totalExpense
                progress = sum
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            DrawableCompat.setTint(progress.progressDrawable, Color.parseColor("#373C59"))
            container.addView(progress)
        }
    }

    private fun showActivityNotification(title: String, message: String) {
        val channelId = "activity_channel"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Activity Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify((0..10000).random(), notification)
    }
}
