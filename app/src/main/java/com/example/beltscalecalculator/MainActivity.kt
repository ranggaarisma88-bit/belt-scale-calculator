package com.example.beltscalecalculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var btnInfo: Button
    private lateinit var etTagId: EditText
    private lateinit var etTolerance: EditText
    private lateinit var etOldCoef1: EditText
    private lateinit var etActual1: EditText
    private lateinit var etDisplay1: EditText
    private lateinit var btnToggleTest2: Button
    private lateinit var layoutTest2: LinearLayout
    private lateinit var etActual2: EditText
    private lateinit var etDisplay2: EditText
    private lateinit var btnCalculate: Button
    private lateinit var btnReset: Button
    private lateinit var layoutResultCard: LinearLayout
    private lateinit var tvResult: TextView
    private lateinit var btnCopy: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        window.statusBarColor = Color.parseColor("#0D0E12")
        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        btnInfo = findViewById(R.id.btnInfo)
        etTagId = findViewById(R.id.etTagId)
        etTolerance = findViewById(R.id.etTolerance)
        etOldCoef1 = findViewById(R.id.etOldCoef1)
        etActual1 = findViewById(R.id.etActual1)
        etDisplay1 = findViewById(R.id.etDisplay1)
        btnToggleTest2 = findViewById(R.id.btnToggleTest2)
        layoutTest2 = findViewById(R.id.layoutTest2)
        etActual2 = findViewById(R.id.etActual2)
        etDisplay2 = findViewById(R.id.etDisplay2)
        btnCalculate = findViewById(R.id.btnCalculate)
        btnReset = findViewById(R.id.btnReset)
        layoutResultCard = findViewById(R.id.layoutResultCard)
        tvResult = findViewById(R.id.tvResult)
        btnCopy = findViewById(R.id.btnCopy)
    }

    private fun setupListeners() {
        btnInfo.setOnClickListener {
            showInfoDialog()
        }

        btnToggleTest2.setOnClickListener {
            if (layoutTest2.visibility == View.GONE) {
                layoutTest2.visibility = View.VISIBLE
                btnToggleTest2.text = "- HIDE TEST 2"
            } else {
                layoutTest2.visibility = View.GONE
                btnToggleTest2.text = "+ ADD TEST 2"
                etActual2.text.clear()
                etDisplay2.text.clear()
            }
        }

        btnCalculate.setOnClickListener {
            calculateCalibration()
        }

        btnReset.setOnClickListener {
            resetAll()
        }

        btnCopy.setOnClickListener {
            copyResultToClipboard()
        }
    }

    private fun calculateCalibration() {
        val tagId = etTagId.text.toString().trim()

        val toleranceStr = etTolerance.text.toString().trim()
        val tolerance = if (toleranceStr.isEmpty()) 0.5 else toleranceStr.toDoubleOrNull()
        if (tolerance == null || tolerance < 0.0) {
            Toast.makeText(this, "Tolerance tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        val oldCoefStr = etOldCoef1.text.toString().trim()
        val oldCoef1 = if (oldCoefStr.isEmpty()) 1.0 else oldCoefStr.toDoubleOrNull()
        if (oldCoef1 == null || oldCoef1 <= 0.0) {
            Toast.makeText(this, "Old Coef (K1) harus lebih besar dari 0", Toast.LENGTH_SHORT).show()
            return
        }

        val actual1 = etActual1.text.toString().trim().toDoubleOrNull()
        val display1 = etDisplay1.text.toString().trim().toDoubleOrNull()

        if (actual1 == null || actual1 <= 0.0 || display1 == null || display1 <= 0.0) {
            Toast.makeText(this, "Isi Actual dan Display Test 1 dengan nilai > 0", Toast.LENGTH_SHORT).show()
            return
        }

        val diff1 = display1 - actual1
        val errorPct1 = (diff1 / actual1) * 100.0
        val newCoef1 = oldCoef1 * (actual1 / display1)
        val isPass1 = abs(errorPct1) <= tolerance

        val isTest2Active = layoutTest2.visibility == View.VISIBLE
        val actual2Str = etActual2.text.toString().trim()
        val display2Str = etDisplay2.text.toString().trim()
        val hasTest2Input = isTest2Active && (actual2Str.isNotEmpty() || display2Str.isNotEmpty())

        var actual2 = 0.0
        var display2 = 0.0
        var diff2 = 0.0
        var errorPct2 = 0.0
        var newCoef2 = 0.0
        var isPass2 = false

        if (hasTest2Input) {
            val parsedActual2 = actual2Str.toDoubleOrNull()
            val parsedDisplay2 = display2Str.toDoubleOrNull()
            if (parsedActual2 == null || parsedActual2 <= 0.0 || parsedDisplay2 == null || parsedDisplay2 <= 0.0) {
                Toast.makeText(this, "Isi Actual 2 dan Display 2 dengan nilai > 0", Toast.LENGTH_SHORT).show()
                return
            }
            actual2 = parsedActual2
            display2 = parsedDisplay2
            diff2 = display2 - actual2
            errorPct2 = (diff2 / actual2) * 100.0
            newCoef2 = newCoef1 * (actual2 / display2)
            isPass2 = abs(errorPct2) <= tolerance
        }

        val resultBuilder = SpannableStringBuilder()

        if (tagId.isNotEmpty()) {
            resultBuilder.append(String.format(Locale.US, "Tag ID    : %s\n", tagId))
        }
        resultBuilder.append(String.format(Locale.US, "Tolerance : ±%.2f %%\n", tolerance))
        resultBuilder.append("------------------------------\n")
        resultBuilder.append("TEST 1\n")
        resultBuilder.append(String.format(Locale.US, "Old Coef  : %.4f\n", oldCoef1))
        resultBuilder.append(String.format(Locale.US, "Actual    : %.2f kg\n", actual1))
        resultBuilder.append(String.format(Locale.US, "Display   : %.2f kg\n", display1))
        resultBuilder.append(String.format(Locale.US, "Diff      : %+.2f kg\n", diff1))
        resultBuilder.append(String.format(Locale.US, "Error     : %+.2f %%\n", errorPct1))
        resultBuilder.append("Status    : ")
        appendColoredStatus(resultBuilder, isPass1)
        resultBuilder.append("\n")
        resultBuilder.append(String.format(Locale.US, "New Coef  : %.4f", newCoef1))

        if (hasTest2Input) {
            resultBuilder.append("\n------------------------------\n")
            resultBuilder.append("TEST 2 (VERIFICATION)\n")
            resultBuilder.append(String.format(Locale.US, "Init Coef : %.4f\n", newCoef1))
            resultBuilder.append(String.format(Locale.US, "Actual 2  : %.2f kg\n", actual2))
            resultBuilder.append(String.format(Locale.US, "Display 2 : %.2f kg\n", display2))
            resultBuilder.append(String.format(Locale.US, "Diff 2    : %+.2f kg\n", diff2))
            resultBuilder.append(String.format(Locale.US, "Error 2   : %+.2f %%\n", errorPct2))
            resultBuilder.append("Status    : ")
            appendColoredStatus(resultBuilder, isPass2)
            resultBuilder.append("\n")
            resultBuilder.append(String.format(Locale.US, "New Coef 2: %.4f", newCoef2))
        }

        tvResult.text = resultBuilder
        layoutResultCard.visibility = View.VISIBLE
    }

    private fun appendColoredStatus(builder: SpannableStringBuilder, isPass: Boolean) {
        val statusText = if (isPass) "PASS" else "OUT OF TOLERANCE"
        val statusColor = if (isPass) {
            Color.parseColor("#34D399")
        } else {
            Color.parseColor("#F87171")
        }
        val start = builder.length
        builder.append(statusText)
        val end = builder.length
        builder.setSpan(
            ForegroundColorSpan(statusColor),
            start,
            end,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }

    private fun showInfoDialog() {
        val message = """
            Rumus Kalibrasi Belt Scale (Span Correction):

            1. Selisih (Diff):
               Diff = Display - Actual

            2. Persentase Error:
               Error (%) = (Diff ÷ Actual) × 100

            3. Koefisien Baru (Span Factor):
               New Coef = Old Coef × (Actual ÷ Display)

            4. Evaluasi Toleransi:
               • PASS jika |Error| ≤ Tolerance (±%)
               • OUT OF TOLERANCE jika |Error| > Tolerance

            5. Verifikasi Test 2:
               Jika Test 2 diaktifkan, New Coef dari Test 1 digunakan sebagai koefisien awal (Init Coef) untuk Test 2.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Rumus Kalibrasi Belt Scale")
            .setMessage(message)
            .setPositiveButton("TUTUP", null)
            .show()
    }

    private fun copyResultToClipboard() {
        val resultText = tvResult.text.toString()
        if (resultText.isEmpty()) {
            Toast.makeText(this, "Belum ada hasil untuk disalin", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("BeltScaleResult", resultText)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Hasil berhasil disalin ke Clipboard", Toast.LENGTH_SHORT).show()
    }

    private fun resetAll() {
        etTagId.text.clear()
        etTolerance.setText("0.5")
        etOldCoef1.text.clear()
        etActual1.text.clear()
        etDisplay1.text.clear()
        etActual2.text.clear()
        etDisplay2.text.clear()

        layoutTest2.visibility = View.GONE
        btnToggleTest2.text = "+ ADD TEST 2"

        tvResult.text = ""
        layoutResultCard.visibility = View.GONE
    }
}
