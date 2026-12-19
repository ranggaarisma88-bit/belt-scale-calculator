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
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

class MainActivity : AppCompatActivity() {

    private data class DropTestResult(
        val testNumber: Int,
        val oldCoef: Double,
        val wb: Double,
        val bw: Double,
        val diff: Double,
        val errorPct: Double,
        val newCoef: Double,
        val isPass: Boolean,
        val statusText: String
    )

    private lateinit var scrollView: ScrollView
    private lateinit var btnInfo: Button
    private lateinit var etTagId: EditText
    private lateinit var etTolerance: EditText

    private lateinit var etOldCoef1: EditText
    private lateinit var etWb1: EditText
    private lateinit var etBw1: EditText

    private lateinit var btnToggleTest2: Button
    private lateinit var layoutTest2: LinearLayout
    private lateinit var etOldCoef2: EditText
    private lateinit var etWb2: EditText
    private lateinit var etBw2: EditText

    private lateinit var btnToggleTest3: Button
    private lateinit var layoutTest3: LinearLayout
    private lateinit var etOldCoef3: EditText
    private lateinit var etWb3: EditText
    private lateinit var etBw3: EditText

    private lateinit var btnCalculate: Button
    private lateinit var btnReset: Button

    private lateinit var layoutResultCard: LinearLayout
    private lateinit var tvReportDate: TextView
    private lateinit var tvResult: TextView
    private lateinit var btnCopyReport: Button

    private val indoSymbols = DecimalFormatSymbols(Locale("in", "ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val weightFormatter = DecimalFormat("#,##0.##", indoSymbols)
    private val pctFormatter = DecimalFormat("0.00", indoSymbols)
    private val tolFormatter = DecimalFormat("0.##", indoSymbols)

    private var lastAutoOldCoef2: String? = null
    private var lastAutoOldCoef3: String? = null
    private var lastPlainReport: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        window.statusBarColor = Color.parseColor("#0D0E12")
        setContentView(R.layout.activity_main)

        initViews()
        setupListeners()
    }

    private fun initViews() {
        scrollView = findViewById(R.id.scrollView)
        btnInfo = findViewById(R.id.btnInfo)
        etTagId = findViewById(R.id.etTagId)
        etTolerance = findViewById(R.id.etTolerance)

        etOldCoef1 = findViewById(R.id.etOldCoef1)
        etWb1 = findViewById(R.id.etWb1)
        etBw1 = findViewById(R.id.etBw1)

        btnToggleTest2 = findViewById(R.id.btnToggleTest2)
        layoutTest2 = findViewById(R.id.layoutTest2)
        etOldCoef2 = findViewById(R.id.etOldCoef2)
        etWb2 = findViewById(R.id.etWb2)
        etBw2 = findViewById(R.id.etBw2)

        btnToggleTest3 = findViewById(R.id.btnToggleTest3)
        layoutTest3 = findViewById(R.id.layoutTest3)
        etOldCoef3 = findViewById(R.id.etOldCoef3)
        etWb3 = findViewById(R.id.etWb3)
        etBw3 = findViewById(R.id.etBw3)

        btnCalculate = findViewById(R.id.btnCalculate)
        btnReset = findViewById(R.id.btnReset)

        layoutResultCard = findViewById(R.id.layoutResultCard)
        tvReportDate = findViewById(R.id.tvReportDate)
        tvResult = findViewById(R.id.tvResult)
        btnCopyReport = findViewById(R.id.btnCopyReport)
    }

    private fun setupListeners() {
        btnInfo.setOnClickListener {
            showInfoDialog()
        }

        btnToggleTest2.setOnClickListener {
            if (layoutTest2.visibility == View.GONE) {
                layoutTest2.visibility = View.VISIBLE
                btnToggleTest2.text = "- Hapus Test 2"
                btnToggleTest3.visibility = View.VISIBLE
                prefillNextCoef(etOldCoef1, etWb1, etBw1, etOldCoef2, isForTest2 = true)
            } else {
                layoutTest2.visibility = View.GONE
                btnToggleTest2.text = "+ Add Test 2"
                etOldCoef2.text.clear()
                etWb2.text.clear()
                etBw2.text.clear()
                lastAutoOldCoef2 = null

                layoutTest3.visibility = View.GONE
                btnToggleTest3.visibility = View.GONE
                btnToggleTest3.text = "+ Add Test 3"
                etOldCoef3.text.clear()
                etWb3.text.clear()
                etBw3.text.clear()
                lastAutoOldCoef3 = null
            }
        }

        btnToggleTest3.setOnClickListener {
            if (layoutTest3.visibility == View.GONE) {
                layoutTest3.visibility = View.VISIBLE
                btnToggleTest3.text = "- Hapus Test 3"
                prefillNextCoef(etOldCoef2, etWb2, etBw2, etOldCoef3, isForTest2 = false)
            } else {
                layoutTest3.visibility = View.GONE
                btnToggleTest3.text = "+ Add Test 3"
                etOldCoef3.text.clear()
                etWb3.text.clear()
                etBw3.text.clear()
                lastAutoOldCoef3 = null
            }
        }

        btnCalculate.setOnClickListener {
            calculateDropTests()
        }

        btnReset.setOnClickListener {
            resetAll()
        }

        btnCopyReport.setOnClickListener {
            copyReportToClipboard()
        }
    }

    private fun prefillNextCoef(
        prevOldEt: EditText,
        prevWbEt: EditText,
        prevBwEt: EditText,
        targetOldEt: EditText,
        isForTest2: Boolean
    ) {
        if (targetOldEt.text.toString().trim().isNotEmpty()) return

        val tolerance = parseDouble(etTolerance.text.toString()) ?: 0.5
        val prevOld = parseDouble(prevOldEt.text.toString()) ?: if (isForTest2) 1.0 else return
        val prevWb = parseDouble(prevWbEt.text.toString()) ?: return
        val prevBw = parseDouble(prevBwEt.text.toString()) ?: return
        if (prevOld <= 0.0 || prevWb <= 0.0 || prevBw <= 0.0) return

        val errorPct = abs((prevWb - prevBw) / prevWb) * 100.0
        val nextCoef = if (errorPct > tolerance) {
            roundCoef3((prevWb / prevBw) * prevOld)
        } else {
            roundCoef3(prevOld)
        }
        val formatted = formatCoef3(nextCoef)
        targetOldEt.setText(formatted)
        if (isForTest2) {
            lastAutoOldCoef2 = formatted
        } else {
            lastAutoOldCoef3 = formatted
        }
    }

    private fun calculateDropTests() {
        val tagId = etTagId.text.toString().trim()
        val tolRaw = etTolerance.text.toString().trim()
        val tolerance = if (tolRaw.isEmpty()) 0.5 else parseDouble(tolRaw)
        if (tolerance == null || tolerance < 0.0) {
            Toast.makeText(this, "Tolerance tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        val oldCoef1Raw = etOldCoef1.text.toString().trim()
        val oldCoef1 = if (oldCoef1Raw.isEmpty()) 1.0 else parseDouble(oldCoef1Raw)
        if (oldCoef1 == null || oldCoef1 <= 0.0) {
            Toast.makeText(this, "Old Coef Test 1 harus lebih besar dari 0", Toast.LENGTH_SHORT).show()
            return
        }

        val wb1 = parseDouble(etWb1.text.toString())
        val bw1 = parseDouble(etBw1.text.toString())
        if (wb1 == null || wb1 <= 0.0 || bw1 == null || bw1 <= 0.0) {
            Toast.makeText(this, "Isi WB dan BW Test 1 dengan nilai > 0", Toast.LENGTH_SHORT).show()
            return
        }

        val results = mutableListOf<DropTestResult>()
        val res1 = evaluateTest(1, oldCoef1, wb1, bw1, tolerance)
        results.add(res1)

        val test2Visible = layoutTest2.visibility == View.VISIBLE
        val wb2Raw = etWb2.text.toString().trim()
        val bw2Raw = etBw2.text.toString().trim()
        val hasTest2Input = test2Visible && (wb2Raw.isNotEmpty() || bw2Raw.isNotEmpty())

        val test3Visible = layoutTest3.visibility == View.VISIBLE
        val wb3Raw = etWb3.text.toString().trim()
        val bw3Raw = etBw3.text.toString().trim()
        val hasTest3Input = test3Visible && (wb3Raw.isNotEmpty() || bw3Raw.isNotEmpty())

        if (hasTest3Input && !hasTest2Input) {
            Toast.makeText(this, "Isi Test 2 terlebih dahulu sebelum Test 3", Toast.LENGTH_SHORT).show()
            return
        }

        var res2: DropTestResult? = null
        if (hasTest2Input) {
            val wb2 = parseDouble(wb2Raw)
            val bw2 = parseDouble(bw2Raw)
            if (wb2 == null || wb2 <= 0.0 || bw2 == null || bw2 <= 0.0) {
                Toast.makeText(this, "Isi WB dan BW Test 2 dengan nilai > 0", Toast.LENGTH_SHORT).show()
                return
            }

            val oldCoef2Text = etOldCoef2.text.toString().trim()
            val shouldAutoFill2 = oldCoef2Text.isEmpty() || oldCoef2Text == lastAutoOldCoef2
            val oldCoef2 = if (shouldAutoFill2) {
                val formatted = formatCoef3(res1.newCoef)
                etOldCoef2.setText(formatted)
                lastAutoOldCoef2 = formatted
                res1.newCoef
            } else {
                val parsed = parseDouble(oldCoef2Text)
                if (parsed == null || parsed <= 0.0) {
                    Toast.makeText(this, "Old Coef Test 2 harus lebih besar dari 0", Toast.LENGTH_SHORT).show()
                    return
                }
                parsed
            }

            res2 = evaluateTest(2, oldCoef2, wb2, bw2, tolerance)
            results.add(res2)
        } else if (test2Visible && etOldCoef2.text.toString().trim().isEmpty()) {
            val formatted = formatCoef3(res1.newCoef)
            etOldCoef2.setText(formatted)
            lastAutoOldCoef2 = formatted
        }

        if (hasTest3Input && res2 != null) {
            val wb3 = parseDouble(wb3Raw)
            val bw3 = parseDouble(bw3Raw)
            if (wb3 == null || wb3 <= 0.0 || bw3 == null || bw3 <= 0.0) {
                Toast.makeText(this, "Isi WB dan BW Test 3 dengan nilai > 0", Toast.LENGTH_SHORT).show()
                return
            }

            val oldCoef3Text = etOldCoef3.text.toString().trim()
            val shouldAutoFill3 = oldCoef3Text.isEmpty() || oldCoef3Text == lastAutoOldCoef3
            val oldCoef3 = if (shouldAutoFill3) {
                val formatted = formatCoef3(res2.newCoef)
                etOldCoef3.setText(formatted)
                lastAutoOldCoef3 = formatted
                res2.newCoef
            } else {
                val parsed = parseDouble(oldCoef3Text)
                if (parsed == null || parsed <= 0.0) {
                    Toast.makeText(this, "Old Coef Test 3 harus lebih besar dari 0", Toast.LENGTH_SHORT).show()
                    return
                }
                parsed
            }

            val res3 = evaluateTest(3, oldCoef3, wb3, bw3, tolerance)
            results.add(res3)
        } else if (test3Visible && res2 != null && etOldCoef3.text.toString().trim().isEmpty()) {
            val formatted = formatCoef3(res2.newCoef)
            etOldCoef3.setText(formatted)
            lastAutoOldCoef3 = formatted
        }

        renderLogBookReport(tagId, tolerance, results)
    }

    private fun evaluateTest(
        testNumber: Int,
        oldCoef: Double,
        wb: Double,
        bw: Double,
        tolerance: Double
    ): DropTestResult {
        val diff = bw - wb
        val errorPct = abs((wb - bw) / wb) * 100.0
        val isPass = errorPct <= tolerance
        val newCoef = if (isPass) {
            roundCoef3(oldCoef)
        } else {
            roundCoef3((wb / bw) * oldCoef)
        }
        val statusText = if (isPass) {
            "PASS · PERTAHANKAN OLD COEF"
        } else {
            "UPDATE COEF (Error > Tolerance)"
        }

        return DropTestResult(
            testNumber = testNumber,
            oldCoef = oldCoef,
            wb = wb,
            bw = bw,
            diff = diff,
            errorPct = errorPct,
            newCoef = newCoef,
            isPass = isPass,
            statusText = statusText
        )
    }

    private fun renderLogBookReport(
        tagId: String,
        tolerance: Double,
        results: List<DropTestResult>
    ) {
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val tolText = tolFormatter.format(tolerance)

        tvReportDate.text = "$dateStr $timeStr"

        val displayBuilder = SpannableStringBuilder()
        val copyBuilder = StringBuilder()

        val headerLine = "DROP TEST LOG BOOK · PRECIA MOLEN i40 BS\n"
        displayBuilder.append(headerLine)
        copyBuilder.append("*DROP TEST LOG BOOK · PRECIA MOLEN i40 BS*\n")

        val metaDate = "Tanggal   : $dateStr ($timeStr)\n"
        displayBuilder.append(metaDate)
        copyBuilder.append(metaDate)

        if (tagId.isNotEmpty()) {
            val metaTag = "Tag ID    : $tagId\n"
            displayBuilder.append(metaTag)
            copyBuilder.append(metaTag)
        }

        val metaTol = "Tolerance : ±$tolText%\n"
        displayBuilder.append(metaTol)
        copyBuilder.append(metaTol)

        val divider = "----------------------------------------\n"
        displayBuilder.append(divider)
        copyBuilder.append(divider)

        for (res in results) {
            val title = "TEST ${res.testNumber}\n"
            val oldLine = "Old Coef  : ${formatCoef3(res.oldCoef)}\n"
            val wbLine = "WB (Ref)  : ${formatWeight(res.wb)} kg\n"
            val bwLine = "BW (i40)  : ${formatWeight(res.bw)} kg\n"
            val diffLine = "Diff      : ${formatDiff(res.diff)}\n"
            val errLine = "Error     : ${pctFormatter.format(res.errorPct)}%\n"
            val newCoefLine = "New Coef  : ${formatCoef3(res.newCoef)}\n"

            displayBuilder.append(title)
            displayBuilder.append(oldLine)
            displayBuilder.append(wbLine)
            displayBuilder.append(bwLine)
            displayBuilder.append(diffLine)
            displayBuilder.append(errLine)
            displayBuilder.append(newCoefLine)
            displayBuilder.append("Status    : ")
            appendColoredStatus(displayBuilder, res.statusText, res.isPass)
            displayBuilder.append("\n")
            displayBuilder.append(divider)

            copyBuilder.append("*TEST ${res.testNumber}*\n")
            copyBuilder.append(oldLine)
            copyBuilder.append(wbLine)
            copyBuilder.append(bwLine)
            copyBuilder.append(diffLine)
            copyBuilder.append(errLine)
            copyBuilder.append(newCoefLine)
            copyBuilder.append("Status    : ${res.statusText}\n")
            copyBuilder.append(divider)
        }

        if (results.size > 1) {
            val totalWb = results.sumOf { it.wb }
            val totalBw = results.sumOf { it.bw }
            val totalDiff = totalBw - totalWb
            val combinedCoef = roundCoef3((totalWb / totalBw) * results.first().oldCoef)
            val totalErrorPct = abs((totalWb - totalBw) / totalWb) * 100.0

            val sumTitle = "RINGKASAN GABUNGAN (${results.size} TEST)\n"
            val sumWb = "Total WB      : ${formatWeight(totalWb)} kg\n"
            val sumBw = "Total BW      : ${formatWeight(totalBw)} kg\n"
            val sumDiff = "Total Diff    : ${formatDiff(totalDiff)}\n"
            val sumErr = "Total Error   : ${pctFormatter.format(totalErrorPct)}%\n"
            val sumCoef = "Combined Coef : ${formatCoef3(combinedCoef)}\n"

            displayBuilder.append(sumTitle)
            displayBuilder.append(sumWb)
            displayBuilder.append(sumBw)
            displayBuilder.append(sumDiff)
            displayBuilder.append(sumErr)
            displayBuilder.append(sumCoef)
            displayBuilder.append(divider)

            copyBuilder.append("*RINGKASAN GABUNGAN (${results.size} TEST)*\n")
            copyBuilder.append(sumWb)
            copyBuilder.append(sumBw)
            copyBuilder.append(sumDiff)
            copyBuilder.append(sumErr)
            copyBuilder.append(sumCoef)
            copyBuilder.append(divider)
        }

        val finalTest = results.last()
        val finalLine = "FINAL COEF (TEST ${finalTest.testNumber}) : ${formatCoef3(finalTest.newCoef)}"
        displayBuilder.append(finalLine)
        copyBuilder.append("*$finalLine*")

        lastPlainReport = copyBuilder.toString()
        tvResult.text = displayBuilder
        layoutResultCard.visibility = View.VISIBLE

        layoutResultCard.post {
            scrollView.smoothScrollTo(0, layoutResultCard.top)
        }
    }

    private fun appendColoredStatus(
        builder: SpannableStringBuilder,
        statusText: String,
        isPass: Boolean
    ) {
        val color = if (isPass) {
            Color.parseColor("#34D399")
        } else {
            Color.parseColor("#F87171")
        }
        val start = builder.length
        builder.append(statusText)
        val end = builder.length
        builder.setSpan(
            ForegroundColorSpan(color),
            start,
            end,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }

    private fun showInfoDialog() {
        val message = """
            PROSEDUR & RUMUS DROP TEST
            Standar Indikator Precia Molen i40 BS

            1. Persiapan & Zero Check:
               • Jalankan belt conveyor dalam kondisi kosong minimal 2–3 putaran penuh dan lakukan Zero Calibration di indikator i40 BS.
               • Catat Span Coefficient aktif saat ini sebagai Old Coef (default 1.000).

            2. Pelaksanaan Drop Test:
               • Ambil totalizer awal indikator i40 BS (atau reset batch totalizer).
               • Lewatkan material uji di atas Belt Weigher, catat pembacaan indikator sebagai BW / i40 BS (kg).
               • Timbang material yang sama di jembatan timbang / timbangan referensi sebagai WB / Timbangan (kg).

            3. Rumus Perhitungan:
               • Diff (kg) = BW - WB
               • Error (%) = |(WB - BW) ÷ WB| × 100
               • New Coef = (WB ÷ BW) × Old Coef

            4. Aturan Keputusan:
               • Error > Tolerance (±%):
                 Update Span Coefficient di menu kalibrasi i40 BS ke nilai New Coef, lalu lanjutkan Test 2 / Test 3 untuk verifikasi.
               • Error ≤ Tolerance (±%):
                 PASS — Pertahankan Old Coef agar tidak terjadi over-adjustment.

            5. Summary Gabungan (Multi-Test):
               Combined Coef = (Total WB ÷ Total BW) × Old Coef 1
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Drop Test Precia Molen i40 BS")
            .setMessage(message)
            .setPositiveButton("TUTUP", null)
            .show()
    }

    private fun copyReportToClipboard() {
        if (lastPlainReport.isEmpty()) {
            Toast.makeText(this, "Belum ada laporan untuk disalin", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("PreciaMolenDropTestReport", lastPlainReport)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Log Book Report disalin ke Clipboard", Toast.LENGTH_SHORT).show()
    }

    private fun resetAll() {
        etTagId.text.clear()
        etTolerance.setText("0.5")
        etOldCoef1.text.clear()
        etWb1.text.clear()
        etBw1.text.clear()

        etOldCoef2.text.clear()
        etWb2.text.clear()
        etBw2.text.clear()
        layoutTest2.visibility = View.GONE
        btnToggleTest2.text = "+ Add Test 2"
        lastAutoOldCoef2 = null

        etOldCoef3.text.clear()
        etWb3.text.clear()
        etBw3.text.clear()
        layoutTest3.visibility = View.GONE
        btnToggleTest3.visibility = View.GONE
        btnToggleTest3.text = "+ Add Test 3"
        lastAutoOldCoef3 = null

        tvResult.text = ""
        lastPlainReport = ""
        layoutResultCard.visibility = View.GONE
    }

    private fun parseDouble(raw: String): Double? {
        val cleaned = raw.trim().replace(',', '.')
        if (cleaned.isEmpty()) return null
        return cleaned.toDoubleOrNull()
    }

    private fun roundCoef3(value: Double): Double {
        return (value * 1000.0).roundToLong() / 1000.0
    }

    private fun formatCoef3(value: Double): String {
        return String.format(Locale.US, "%.3f", roundCoef3(value))
    }

    private fun formatWeight(value: Double): String {
        return weightFormatter.format(value)
    }

    private fun formatDiff(diff: Double): String {
        return when {
            abs(diff) < 1e-6 -> "0 kg"
            diff > 0 -> "+${formatWeight(diff)} kg"
            else -> "-${formatWeight(abs(diff))} kg"
        }
    }
}
