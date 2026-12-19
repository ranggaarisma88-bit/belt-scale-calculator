package com.example.beltscalecalculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private var isTest2Visible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_main)

        val etTagId = findViewById<EditText>(R.id.etTagId)
        val etTolerance = findViewById<EditText>(R.id.etTolerance)
        val etOldCoef1 = findViewById<EditText>(R.id.etOldCoef1)
        val etActual1 = findViewById<EditText>(R.id.etActual1)
        val etDisplay1 = findViewById<EditText>(R.id.etDisplay1)

        val btnToggleTest2 = findViewById<Button>(R.id.btnToggleTest2)
        val layoutTest2 = findViewById<LinearLayout>(R.id.layoutTest2)
        val etActual2 = findViewById<EditText>(R.id.etActual2)
        val etDisplay2 = findViewById<EditText>(R.id.etDisplay2)

        val btnCalculate = findViewById<Button>(R.id.btnCalculate)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val btnCopy = findViewById<Button>(R.id.btnCopy)

        btnToggleTest2.setOnClickListener {
            isTest2Visible = !isTest2Visible
            if (isTest2Visible) {
                layoutTest2.visibility = View.VISIBLE
                btnToggleTest2.text = "- Hapus Test 2"
            } else {
                layoutTest2.visibility = View.GONE
                btnToggleTest2.text = "+ Tambah Test 2"
                etActual2.text.clear()
                etDisplay2.text.clear()
            }
        }

        btnCalculate.setOnClickListener {
            val tagId = etTagId.text.toString().ifBlank { "-" }
            val tolerance = etTolerance.text.toString().toDoubleOrNull() ?: 0.5
            val oldCoef = etOldCoef1.text.toString().toDoubleOrNull() ?: 1.000
            val actual1 = etActual1.text.toString().toDoubleOrNull()
            val display1 = etDisplay1.text.toString().toDoubleOrNull()

            if (actual1 == null || display1 == null || display1 == 0.0 || actual1 == 0.0) {
                Toast.makeText(this, "Isi Actual dan Display Test 1 dengan benar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val diff1 = display1 - actual1
            val errorPct1 = (diff1 / actual1) * 100.0
            val newCoef1 = oldCoef * (actual1 / display1)
            val isPass1 = abs(errorPct1) <= tolerance
            val status1 = if (isPass1) "PASS" else "OUT OF TOLERANCE"

            val sb = StringBuilder()
            sb.append("Tag ID    : $tagId\n")
            sb.append("Tolerance : ±$tolerance%\n")
            sb.append("========================\n")
            sb.append("[TEST 1]\n")
            sb.append("Diff      : %+.2f kg\n".format(diff1))
            sb.append("Error     : %+.3f%%\n".format(errorPct1))
            sb.append("Status    : $status1\n")
            sb.append("New Coef  : %.5f\n".format(newCoef1))

            var finalPass = isPass1

            if (isTest2Visible) {
                val actual2 = etActual2.text.toString().toDoubleOrNull()
                val display2 = etDisplay2.text.toString().toDoubleOrNull()

                if (actual2 != null && display2 != null && actual2 != 0.0 && display2 != 0.0) {
                    val diff2 = display2 - actual2
                    val errorPct2 = (diff2 / actual2) * 100.0
                    val newCoef2 = newCoef1 * (actual2 / display2)
                    val isPass2 = abs(errorPct2) <= tolerance
                    val status2 = if (isPass2) "PASS" else "OUT OF TOLERANCE"
                    finalPass = isPass2

                    sb.append("------------------------\n")
                    sb.append("[TEST 2 - VERIFIKASI]\n")
                    sb.append("Diff      : %+.2f kg\n".format(diff2))
                    sb.append("Error     : %+.3f%%\n".format(errorPct2))
                    sb.append("Status    : $status2\n")
                    sb.append("Adj. Coef : %.5f\n".format(newCoef2))
                }
            }

            tvResult.text = sb.toString()
            tvResult.setTextColor(if (finalPass) Color.parseColor("#065F46") else Color.parseColor("#991B1B"))
            btnCopy.visibility = View.VISIBLE
        }

        btnCopy.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Belt Scale Result", tvResult.text.toString())
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, "Hasil kalibrasi disalin!", Toast.LENGTH_SHORT).show()
        }

        btnReset.setOnClickListener {
            etTagId.text.clear()
            etTolerance.setText("0.5")
            etOldCoef1.text.clear()
            etActual1.text.clear()
            etDisplay1.text.clear()
            etActual2.text.clear()
            etDisplay2.text.clear()
            tvResult.text = "Hasil akan muncul di sini..."
            tvResult.setTextColor(Color.parseColor("#0F172A"))
            btnCopy.visibility = View.GONE
        }
    }
}
