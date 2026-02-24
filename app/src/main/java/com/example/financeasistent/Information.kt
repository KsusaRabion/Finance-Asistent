package com.example.financeasistent

import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.lifecycle.lifecycleScope
import com.example.financeasistent.data.AppDatabase
import com.example.financeasistent.data.OperationEntity
import kotlinx.coroutines.launch
import com.google.android.material.snackbar.Snackbar

class Information : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.information)

        val backButton: Button = findViewById(R.id.backButton2)
        val container: LinearLayout = findViewById(R.id.grafik)

        showActivityNotification("Переход", "Вы перешли на экран информации")
        Snackbar.make(findViewById(android.R.id.content),
            "Переход на экран информации", Snackbar.LENGTH_SHORT).show()

        backButton.setOnClickListener {
            Snackbar.make(findViewById(android.R.id.content),
                "Возврат на главный экран", Snackbar.LENGTH_SHORT).show()
            finish()
        }

        val db = AppDatabase.getInstance(applicationContext)
        val dao = db.operationDao()

        lifecycleScope.launch {
            val operations: List<OperationEntity> = dao.getAll()
            val categoryTotals = mutableMapOf<String, Int>()
            var totalExpense = 0

            for (op in operations) {
                if (op.type == "Расход") {
                    val category = op.category.ifBlank { "Без категории" }
                    categoryTotals[category] = (categoryTotals[category] ?: 0) + op.amount
                    totalExpense += op.amount
                }
            }
            for ((category, sum) in categoryTotals) {
                val label = TextView(this@Information).apply {
                    text = "$category: $sum"
                    textSize = 16f
                }
                container.addView(label)
                val progress = ProgressBar(this@Information, null, android.R.attr.progressBarStyleHorizontal).apply {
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
