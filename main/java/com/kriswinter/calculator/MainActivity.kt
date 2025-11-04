package com.kriswinter.calculator

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.pow
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    private lateinit var display: EditText
    private var currentInput = StringBuilder()
    private var currentOperator = ""
    private var previousValue = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupNumberButtons()
        setupOperatorButtons()
        setupActionButtons()
        setupScientificButtons()
        aboutApp()
    }

    private fun initializeViews() {
        display = findViewById(R.id.work_field)
        display.setText("0")
    }

    private fun clearCalculator() {
        currentInput.clear()
        currentOperator = ""
        previousValue = 0.0
        display.setText("0")
    }

    private fun updateDisplay() {
        display.setText(
            if (currentInput.isEmpty()) "0"
            else
                currentInput.toString()
        )
    }

    private fun appendNumber(number: String) {
        currentInput.append(number)
        updateDisplay()
    }

    private fun isValidNumber(input: String): Boolean {
        if (input.isEmpty()) return false
        if (input.endsWith(".") && input != "0." && input != ".") {
            return false
        }
        return try {
            input.toDouble()
            true
        }
        catch (_: NumberFormatException) {
            false
        }
    }

    private fun abs(value: Double): Double{
        return if (value < 0)
            -value
        else
            value
    }

    private fun formatDouble(value: Double): String {
        if (value % 1 == 0.0 && value >= Long.MIN_VALUE.toDouble() && value <= Long.MAX_VALUE.toDouble()){
            return value.toLong().toString()
        }
        if (abs(value) >= 1e10 || abs(value) <= 1e-10) {
            return String.format("%.6e", value)
                .replace(",", ".")
                .replace("e+", "E")
                .replace("e-", "E-")
        }
        val formatted = String.format("%.10f", value)
            .replace(",", ".")
            .trimEnd('0')
            .trimEnd('.')
        return formatted.ifEmpty { "0" }
    }

    private fun formatResult(result: Double): String {
        return try {
            if (result.isInfinite() || result.isNaN()) {
                "∞"
            } else {
                formatDouble(result)
            }
        } catch (_: Exception) {
            "Error"
        }
    }

    private fun calculateResult(): Boolean{
        if (currentOperator.isEmpty())
            return false
        val currentValue = if (currentInput.isNotEmpty()){
            if (!isValidNumber(currentInput.toString())){
                display.setText("Error")
                return false
            }
            currentInput.toString().toDouble()
        }
        else if (previousValue != 0.0) {
            previousValue}
        else {
            0.0}
        var result = 0.0

        try {
            when(currentOperator){
                "+" -> result = previousValue + currentValue
                "-" -> result = previousValue - currentValue
                "*" -> result = previousValue * currentValue
                "/" -> {
                    if(currentValue != 0.0) {
                        result = previousValue / currentValue
                    }
                    else {
                        display.setText("∞")
                        return false
                    }
                }
                "^" -> result = previousValue.pow(currentValue)
            }
        }
        catch (_: Exception) {
            display.setText("Error")
            return false
        }
        currentInput.clear()
        currentInput.append(formatResult(result))
        previousValue = result
        updateDisplay()
        return true
    }

    private fun setupNumberButtons() {
        val numberButtons = listOf(
            R.id.zero_btn,
            R.id.one_btn,
            R.id.two_btn,
            R.id.three_btn,
            R.id.four_btn,
            R.id.five_btn,
            R.id.six_btn,
            R.id.seven_btn,
            R.id.eight_btn,
            R.id.nine_btn
        )
        numberButtons.forEach { buttonId ->
            findViewById<Button>(buttonId).setOnClickListener {
                val number = (it as Button).text.toString()
                appendNumber(number)
            }
        }
        findViewById<Button>(R.id.decimal_btn)?.setOnClickListener {
            if (currentInput.isEmpty()) {
                currentInput.append("0.")
                updateDisplay()
            }
            else if (!currentInput.contains(".")) {
                currentInput.append(".")
                updateDisplay()
            }
        }
    }

    private fun setupScientificButtons() {
        findViewById<Button>(R.id.sqrt_btn)?.setOnClickListener {
            if (currentInput.isNotEmpty() && isValidNumber(currentInput.toString())) {
                val value = currentInput.toString().toDouble()
                if (value >= 0) {
                    val result = sqrt(value)
                    currentInput.clear()
                    currentInput.append(formatResult(result))
                    updateDisplay()
                } else {
                    display.setText("Error")
                }
            }
            else if (currentInput.isEmpty() && currentOperator.isNotEmpty() && previousValue != 0.0) {
                val value = previousValue
                if (value >= 0) {
                    val result = sqrt(value)
                    currentInput.clear()
                    currentInput.append(formatResult(result))
                    previousValue = result
                    updateDisplay()
                } else {
                    display.setText("Error")
                }
            }
            else if (currentInput.isEmpty()) {
                display.setText("0")
                val result = sqrt(0.0)
                currentInput.clear()
                currentInput.append(formatResult(result))
                updateDisplay()
            }
        }

        findViewById<Button>(R.id.pow_btn)?.setOnClickListener {
            if (currentInput.isNotEmpty() && isValidNumber(currentInput.toString())) {
                if (currentOperator.isEmpty()) {
                    previousValue = currentInput.toString().toDouble()
                    currentOperator = "^"
                    currentInput.clear()
                } else {
                    calculateResult()
                    previousValue = currentInput.toString().toDouble()
                    currentOperator = "^"
                    currentInput.clear()
                }
            }
            else if (currentInput.isEmpty() && previousValue != 0.0) {
                currentOperator = "^"
            }
            else if (currentInput.isEmpty()) {
                previousValue = 0.0
                currentOperator = "^"
                currentInput.clear()
            }
        }
    }

    private fun setupOperatorButtons() {
        val operatorButtons = mapOf(
            R.id.plus_btn to "+",
            R.id.minus_btn to "-",
            R.id.multipply_btn to "*",
            R.id.division_btn to "/"
        )

        operatorButtons.forEach { (buttonId, operator) ->
            findViewById<Button>(buttonId).setOnClickListener {
                if (currentInput.isNotEmpty()) {
                    if (currentOperator.isEmpty()) {
                        previousValue = currentInput.toString().toDouble()
                    } else {
                        calculateResult()
                    }
                    currentOperator = operator
                    currentInput.clear()
                }
            }
        }
    }

    private fun setupActionButtons(){
        findViewById<Button>(R.id.equal_btn).setOnClickListener {
            if (currentInput.isNotEmpty() && currentOperator.isNotEmpty()) {
                calculateResult()
                currentOperator = ""
            }
        }

        findViewById<Button>(R.id.clear_btn).setOnClickListener {
            clearCalculator()
        }

        findViewById<Button>(R.id.delete_btn).setOnClickListener {
            if (currentInput.isNotEmpty()){
                currentInput.deleteCharAt(currentInput.length - 1)
                updateDisplay()
            }
        }
    }

    private fun aboutApp(){
        findViewById<Button>(R.id.developer_menu).setOnClickListener {
            startActivity(Intent(this@MainActivity, AboutActivity::class.java))
        }
    }
}