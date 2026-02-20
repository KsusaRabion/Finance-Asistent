package com.example.financeasistent

import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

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
    }

    override fun onStart() {
        super.onStart()
        Toast.makeText(this, "onStart: Активность запущена", Toast.LENGTH_SHORT).show()
        Log.d("Lifecycle", "onStart вызван")
    }
    override fun onResume() {
        super.onResume()
        Toast.makeText(this, "onResume: Активность активна", Toast.LENGTH_SHORT).show()
        Log.d("Lifecycle", "onResume вызван")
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
}
