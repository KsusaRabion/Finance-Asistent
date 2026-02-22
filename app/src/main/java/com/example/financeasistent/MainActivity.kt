package com.example.financeasistent

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.*import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {

    private val operations = mutableListOf<Operation>()

    data class Operation(
        val date: String,
        val category: String,
        val amount: Int,
        val type: String
    )

    private var balance = 0
    private var income = 0
    private var expense = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout)

        Toast.makeText(this, "onCreate: Активность создана", Toast.LENGTH_SHORT).show()
        Log.d("Lifecycle", "onCreate вызван")

        val balanceText: TextView = findViewById(R.id.balance)
        val incomeText: TextView = findViewById(R.id.income)
        val expenseText: TextView = findViewById(R.id.consumption)
        val sumEditText: EditText = findViewById(R.id.sum)
        val radioIncome: RadioButton = findViewById(R.id.incomeAddButton)
        val radioExpense: RadioButton = findViewById(R.id.consumptionAddButton)
        val categorySpinner: Spinner = findViewById(R.id.categorySpinner)
        val addButton: Button = findViewById(R.id.addButton)
        val operationsTable: TableLayout = findViewById(R.id.Table)
        val allTableButton: RadioButton = findViewById(R.id.allTableButton)
        val incomeTableButton: RadioButton = findViewById(R.id.incomeTableButton)
        val consumptionTableButton: RadioButton = findViewById(R.id.consumptionTableButton)
        val analiticButton: Button = findViewById(R.id.analiticButton)

        val categories = arrayOf(" ", "Еда", "Одежда", "Транспорт", "Отдых", "Зарплата", "Подарки")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        categorySpinner.adapter = adapter

        loadOperations()
        updateTable("Все", operationsTable)

        balanceText.text = "$balance"
        incomeText.text = "$income"
        expenseText.text = "$expense"


        radioIncome.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) radioExpense.isChecked = false
        }
        radioExpense.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) radioIncome.isChecked = false
        }

        addButton.setOnClickListener {
            val amount = sumEditText.text.toString().toIntOrNull() ?: 0
            val category = categorySpinner.selectedItem?.toString() ?: " "
            val type = when {
                radioIncome.isChecked -> "Доход"
                radioExpense.isChecked -> "Расход"
                else -> ""
            }

            if (type.isNotEmpty() && amount > 0) {
                if (type == "Доход") {
                    income += amount
                    balance += amount
                } else {
                    expense += amount
                    balance -= amount
                }

                val date = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
                val operation = Operation(date, category, amount, type)
                operations.add(operation)

                saveOperations()

                balanceText.text = "$balance"
                incomeText.text = "$income"
                expenseText.text = "$expense"

                sumEditText.text.clear()
                radioIncome.isChecked = false
                radioExpense.isChecked = false

                updateTable("Все", operationsTable)
                allTableButton.isChecked = true
                incomeTableButton.isChecked = false
                consumptionTableButton.isChecked = false
            }
        }

        allTableButton.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                incomeTableButton.isChecked = false
                consumptionTableButton.isChecked = false
                updateTable("Все", operationsTable)
            }
        }
        incomeTableButton.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                allTableButton.isChecked = false
                consumptionTableButton.isChecked = false
                updateTable("Доход", operationsTable)
            }
        }
        consumptionTableButton.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                allTableButton.isChecked = false
                incomeTableButton.isChecked = false
                updateTable("Расход", operationsTable)
            }
        }

        analiticButton.setOnClickListener{
            val intent = Intent(this, Information::class.java)
            startActivity(intent)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100 // requestCode
                )
            }
        }

    }
    override fun onStart() {
        super.onStart()
        Toast.makeText(this, "onStart: Активность запущена", Toast.LENGTH_SHORT).show()
        Log.d("Lifecycle", "onStart вызван")
    }

    private var isFirstResume = true

    override fun onResume() {
        super.onResume()
        Toast.makeText(this, "onResume: Активность активна", Toast.LENGTH_SHORT).show()
        Log.d("Lifecycle", "onResume вызван")

        if (!isFirstResume) {
            // Уведомление и Snackbar только при возврате
            showActivityNotification("Возврат", "Вы вернулись на главный экран")
            Snackbar.make(findViewById(android.R.id.content),
                "Возврат на главный экран", Snackbar.LENGTH_SHORT).show()
        }
        isFirstResume = false
    }

    override fun onPause() {
        super.onPause()
        Toast.makeText(this, "onPause: Активность приостановлена", Toast.LENGTH_SHORT).show()
        Log.d("Lifecycle", "onPause вызван")
    }
    override fun onStop() {
        super.onStop()
        Toast.makeText(this, "onStop: Активность остановлена", Toast.LENGTH_SHORT).show()
        Log.d("Lifecycle", "onStop вызван")
    }
    override fun onDestroy() {
        super.onDestroy()
        Toast.makeText(this, "onDestroy: Активность уничтожена", Toast.LENGTH_SHORT).show()
        Log.d("Lifecycle", "onDestroy вызван")
    }
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED) {
        }
    }


    private fun updateTable(filter: String, operationsTable: TableLayout) {
        if (operationsTable.childCount > 1) {
            operationsTable.removeViews(1, operationsTable.childCount - 1)
        }

        val filtered = when (filter) {
            "Доход" -> operations.filter { it.type == "Доход" }
            "Расход" -> operations.filter { it.type == "Расход" }
            else -> operations
        }

        for (op in filtered) {
            val row = TableRow(this)
            val dateView = TextView(this)
            val categoryView = TextView(this)
            val amountView = TextView(this)

            dateView.text = op.date
            categoryView.text = op.category
            amountView.text = if (op.type == "Доход") "+${op.amount}" else "-${op.amount}"

            row.addView(dateView)
            row.addView(categoryView)
            row.addView(amountView)

            operationsTable.addView(row)
            if (balance < 5) {
                showBudgetWarning()
                Handler(Looper.getMainLooper()).postDelayed({ showBudgetWarning() }, 60_000)
            }
        }
    }
    private fun saveOperations() {
        val sharedPref = getSharedPreferences("finance_data", MODE_PRIVATE)
        val editor = sharedPref.edit()
        val data = operations.joinToString(";") { "${it.date}|${it.category}|${it.amount}|${it.type}" }
        editor.putString("operations_list", data)
        editor.apply()
    }
    private fun loadOperations() {
        val sharedPref = getSharedPreferences("finance_data", MODE_PRIVATE)
        val data = sharedPref.getString("operations_list", null)

        if (!data.isNullOrEmpty()) {
            operations.clear()
            val items = data.split(";")
            for (item in items) {
                val parts = item.split("|")
                if (parts.size == 4) {
                    val op = Operation(parts[0], parts[1], parts[2].toIntOrNull() ?: 0, parts[3])
                    operations.add(op)

                    if (op.type == "Доход") {
                        income += op.amount
                        balance += op.amount
                    } else {
                        expense += op.amount
                        balance -= op.amount
                    }
                }
            }
        }
    }
    private fun showBudgetWarning() {
        val channelId = "budget_channel"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Budget Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        // Intent для перехода на MainActivity
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Внимание: расходы!")
            .setContentText("Баланс меньше 5. Лимит расходов приближен.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)   // ← теперь переход на MainActivity
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)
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
