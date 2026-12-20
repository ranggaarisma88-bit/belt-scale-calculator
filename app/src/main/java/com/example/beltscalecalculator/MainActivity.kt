package com.example.beltscalecalculator

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

class MainActivity : AppCompatActivity() {

    private data class TestResult(
        val testNumber: Int,
        val oldCoef: Double,
        val actual: Double,
        val display: Double,
        val diff: Double,
        val errorPct: Double,
        val accuracy: Double,
        val finalCoef: Double,
        val isHeld: Boolean,
        val statusMessage: String
    )

    private lateinit var scrollView: ScrollView
    private lateinit var btnInfo: Button
    private lateinit var etTagId: EditText
    private lateinit var etTolerance: EditText
    private lateinit var etDate: EditText
    private lateinit var btnPickDate: ImageButton

    private lateinit var etOldCoef1: EditText
    private lateinit var etActual1: EditText
    private lateinit var etDisplay1: EditText

    private lateinit var btnToggleTest2: Button
    private lateinit var layoutTest2: LinearLayout
    private lateinit var etOldCoef2: EditText
    private lateinit var etActual2: EditText
    private lateinit var etDisplay2: EditText

    private lateinit var btnToggleTest3: Button
    private lateinit var layoutTest3: LinearLayout
    private lateinit var etOldCoef3: EditText
    private lateinit var etActual3: EditText
    private lateinit var etDisplay3: EditText

    private lateinit var btnCalculate: Button
    private lateinit var btnReset: Button

    private lateinit var layoutReportSection: LinearLayout
    private lateinit var layoutReportCard: LinearLayout
    private lateinit var tvReportDate: TextView
    private lateinit var tvReportSubtitle: TextView
    private lateinit var tvReportTagBadge: TextView

    private lateinit var cardReportTest1: LinearLayout
    private lateinit var tvReportT1Error: TextView
    private lateinit var tvReportT1OldCoef: TextView
    private lateinit var tvReportT1Actual: TextView
    private lateinit var tvReportT1Display: TextView
    private lateinit var tvReportT1Diff: TextView
    private lateinit var tvReportT1FinalCoef: TextView
    private lateinit var tvReportT1Status: TextView

    private lateinit var cardReportTest2: LinearLayout
    private lateinit var tvReportT2Error: TextView
    private lateinit var tvReportT2OldCoef: TextView
    private lateinit var tvReportT2Actual: TextView
    private lateinit var tvReportT2Display: TextView
    private lateinit var tvReportT2Diff: TextView
    private lateinit var tvReportT2FinalCoef: TextView
    private lateinit var tvReportT2Status: TextView

    private lateinit var cardReportTest3: LinearLayout
    private lateinit var tvReportT3Error: TextView
    private lateinit var tvReportT3OldCoef: TextView
    private lateinit var tvReportT3Actual: TextView
    private lateinit var tvReportT3Display: TextView
    private lateinit var tvReportT3Diff: TextView
    private lateinit var tvReportT3FinalCoef: TextView
    private lateinit var tvReportT3Status: TextView

    private lateinit var cardReportSummary: LinearLayout
    private lateinit var tvSummaryTotalActual: TextView
    private lateinit var tvSummaryTotalDisplay: TextView
    private lateinit var tvSummaryTotalDiff: TextView
    private lateinit var tvSummaryCombinedCoef: TextView

    private lateinit var tvFinalBannerTitle: TextView
    private lateinit var tvFinalBannerCoef: TextView
    private lateinit var tvFinalBannerPill: TextView
    private lateinit var btnDownloadReport: Button

    private val indoSymbols = DecimalFormatSymbols(Locale("in", "ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val weightFormatter = DecimalFormat("#,##0.##", indoSymbols)
    private val pctFormatter = DecimalFormat("0.00", indoSymbols)
    private val tolFormatter = DecimalFormat("0.##", indoSymbols)

    private var lastAutoOldCoef2: String? = null
    private var lastAutoOldCoef3: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        window.statusBarColor = Color.parseColor("#000000")
        window.navigationBarColor = Color.parseColor("#000000")
        setContentView(R.layout.activity_main)

        initViews()
        applyReportCardStyles()
        setTodayDate()
        setupListeners()
    }

    private fun initViews() {
        scrollView = findViewById(R.id.scrollView)
        btnInfo = findViewById(R.id.btnInfo)
        etTagId = findViewById(R.id.etTagId)
        etTolerance = findViewById(R.id.etTolerance)
        etDate = findViewById(R.id.etDate)
        btnPickDate = findViewById(R.id.btnPickDate)
        btnPickDate.setColorFilter(Color.parseColor("#E5E7EB"))

        etOldCoef1 = findViewById(R.id.etOldCoef1)
        etActual1 = findViewById(R.id.etActual1)
        etDisplay1 = findViewById(R.id.etDisplay1)

        btnToggleTest2 = findViewById(R.id.btnToggleTest2)
        layoutTest2 = findViewById(R.id.layoutTest2)
        etOldCoef2 = findViewById(R.id.etOldCoef2)
        etActual2 = findViewById(R.id.etActual2)
        etDisplay2 = findViewById(R.id.etDisplay2)

        btnToggleTest3 = findViewById(R.id.btnToggleTest3)
        layoutTest3 = findViewById(R.id.layoutTest3)
        etOldCoef3 = findViewById(R.id.etOldCoef3)
        etActual3 = findViewById(R.id.etActual3)
        etDisplay3 = findViewById(R.id.etDisplay3)

        btnCalculate = findViewById(R.id.btnCalculate)
        btnReset = findViewById(R.id.btnReset)

        layoutReportSection = findViewById(R.id.layoutReportSection)
        layoutReportCard = findViewById(R.id.layoutReportCard)
        tvReportDate = findViewById(R.id.tvReportDate)
        tvReportSubtitle = findViewById(R.id.tvReportSubtitle)
        tvReportTagBadge = findViewById(R.id.tvReportTagBadge)

        cardReportTest1 = findViewById(R.id.cardReportTest1)
        tvReportT1Error = findViewById(R.id.tvReportT1Error)
        tvReportT1OldCoef = findViewById(R.id.tvReportT1OldCoef)
        tvReportT1Actual = findViewById(R.id.tvReportT1Actual)
        tvReportT1Display = findViewById(R.id.tvReportT1Display)
        tvReportT1Diff = findViewById(R.id.tvReportT1Diff)
        tvReportT1FinalCoef = findViewById(R.id.tvReportT1FinalCoef)
        tvReportT1Status = findViewById(R.id.tvReportT1Status)

        cardReportTest2 = findViewById(R.id.cardReportTest2)
        tvReportT2Error = findViewById(R.id.tvReportT2Error)
        tvReportT2OldCoef = findViewById(R.id.tvReportT2OldCoef)
        tvReportT2Actual = findViewById(R.id.tvReportT2Actual)
        tvReportT2Display = findViewById(R.id.tvReportT2Display)
        tvReportT2Diff = findViewById(R.id.tvReportT2Diff)
        tvReportT2FinalCoef = findViewById(R.id.tvReportT2FinalCoef)
        tvReportT2Status = findViewById(R.id.tvReportT2Status)

        cardReportTest3 = findViewById(R.id.cardReportTest3)
        tvReportT3Error = findViewById(R.id.tvReportT3Error)
        tvReportT3OldCoef = findViewById(R.id.tvReportT3OldCoef)
        tvReportT3Actual = findViewById(R.id.tvReportT3Actual)
        tvReportT3Display = findViewById(R.id.tvReportT3Display)
        tvReportT3Diff = findViewById(R.id.tvReportT3Diff)
        tvReportT3FinalCoef = findViewById(R.id.tvReportT3FinalCoef)
        tvReportT3Status = findViewById(R.id.tvReportT3Status)

        cardReportSummary = findViewById(R.id.cardReportSummary)
        tvSummaryTotalActual = findViewById(R.id.tvSummaryTotalActual)
        tvSummaryTotalDisplay = findViewById(R.id.tvSummaryTotalDisplay)
        tvSummaryTotalDiff = findViewById(R.id.tvSummaryTotalDiff)
        tvSummaryCombinedCoef = findViewById(R.id.tvSummaryCombinedCoef)

        tvFinalBannerTitle = findViewById(R.id.tvFinalBannerTitle)
        tvFinalBannerCoef = findViewById(R.id.tvFinalBannerCoef)
        tvFinalBannerPill = findViewById(R.id.tvFinalBannerPill)
        btnDownloadReport = findViewById(R.id.btnDownloadReport)
    }

    private fun applyReportCardStyles() {
        val radiusCard = dpToPx(12f)
        val radiusPill = dpToPx(50f)

        cardReportTest1.background = createRoundedBg(Color.parseColor("#FFFFFF"), radiusCard)
        cardReportTest2.background = createRoundedBg(Color.parseColor("#FFFFFF"), radiusCard)
        cardReportTest3.background = createRoundedBg(Color.parseColor("#FFFFFF"), radiusCard)
        cardReportSummary.background = createRoundedBg(Color.parseColor("#F8FAFC"), radiusCard)
        tvReportTagBadge.background = createRoundedBg(Color.parseColor("#0F1115"), radiusPill)
    }

    private fun setTodayDate() {
        val todayStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        etDate.setText(todayStr)
    }

    private fun setupListeners() {
        btnInfo.setOnClickListener {
            showBestPracticeDialog()
        }

        btnPickDate.setOnClickListener {
            showDarkDatePicker()
        }

        btnToggleTest2.setOnClickListener {
            if (layoutTest2.visibility == View.GONE) {
                layoutTest2.visibility = View.VISIBLE
                btnToggleTest2.text = "- Hapus Test 2"
                btnToggleTest3.visibility = View.VISIBLE
                prefillNextCoefIfPossible(etOldCoef1, etActual1, etDisplay1, etOldCoef2, true)
            } else {
                layoutTest2.visibility = View.GONE
                btnToggleTest2.text = "+ Add Test 2"
                etOldCoef2.text.clear()
                etActual2.text.clear()
                etDisplay2.text.clear()
                lastAutoOldCoef2 = null

                layoutTest3.visibility = View.GONE
                btnToggleTest3.visibility = View.GONE
                btnToggleTest3.text = "+ Add Test 3"
                etOldCoef3.text.clear()
                etActual3.text.clear()
                etDisplay3.text.clear()
                lastAutoOldCoef3 = null
            }
        }

        btnToggleTest3.setOnClickListener {
            if (layoutTest3.visibility == View.GONE) {
                layoutTest3.visibility = View.VISIBLE
                btnToggleTest3.text = "- Hapus Test 3"
                prefillNextCoefIfPossible(etOldCoef2, etActual2, etDisplay2, etOldCoef3, false)
            } else {
                layoutTest3.visibility = View.GONE
                btnToggleTest3.text = "+ Add Test 3"
                etOldCoef3.text.clear()
                etActual3.text.clear()
                etDisplay3.text.clear()
                lastAutoOldCoef3 = null
            }
        }

        btnCalculate.setOnClickListener {
            calculateAndRenderReport()
        }

        btnReset.setOnClickListener {
            resetAll()
        }

        btnDownloadReport.setOnClickListener {
            downloadReportAsPng()
        }
    }

    private fun showDarkDatePicker() {
        val calendar = Calendar.getInstance()
        val typedDate = etDate.text.toString().trim()
        if (typedDate.isNotEmpty()) {
            try {
                val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                sdf.isLenient = false
                val parsedDate = sdf.parse(typedDate)
                if (parsedDate != null) {
                    calendar.time = parsedDate
                }
            } catch (_: Exception) {
            }
        }

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            android.R.style.Theme_Material_Dialog_Alert,
            { _, selectedYear, selectedMonth, selectedDay ->
                val formattedDate = String.format(
                    Locale.getDefault(),
                    "%02d/%02d/%04d",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear
                )
                etDate.setText(formattedDate)
                etDate.setSelection(formattedDate.length)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    private fun prefillNextCoefIfPossible(
        prevOldEt: EditText,
        prevActualEt: EditText,
        prevDisplayEt: EditText,
        targetOldEt: EditText,
        isForTest2: Boolean
    ) {
        if (targetOldEt.text.toString().trim().isNotEmpty()) return
        val tol = parseDouble(etTolerance.text.toString()) ?: 0.5
        val prevOld = parseDouble(prevOldEt.text.toString()) ?: if (isForTest2) 1.0 else return
        val prevActual = parseDouble(prevActualEt.text.toString()) ?: return
        val prevDisplay = parseDouble(prevDisplayEt.text.toString()) ?: return
        if (prevOld <= 0.0 || prevActual <= 0.0 || prevDisplay <= 0.0) return

        val diff = prevDisplay - prevActual
        val errorPct = abs((diff / prevActual) * 100.0)
        val finalCoef = if (errorPct < tol) {
            roundCoef3(prevOld)
        } else {
            roundCoef3(prevOld * (prevActual / prevDisplay))
        }
        val formatted = formatCoef3(finalCoef)
        targetOldEt.setText(formatted)
        if (isForTest2) {
            lastAutoOldCoef2 = formatted
        } else {
            lastAutoOldCoef3 = formatted
        }
    }

    private fun calculateAndRenderReport() {
        val tagId = etTagId.text.toString().trim()
        val tolInput = etTolerance.text.toString().trim()
        val tolerance = if (tolInput.isEmpty()) 0.5 else parseDouble(tolInput)
        if (tolerance == null || tolerance < 0.0) {
            Toast.makeText(this, "Nilai Tolerance tidak valid", Toast.LENGTH_SHORT).show()
            return
        }

        val oldCoef1Str = etOldCoef1.text.toString().trim()
        val oldCoef1 = if (oldCoef1Str.isEmpty()) 1.0 else parseDouble(oldCoef1Str)
        if (oldCoef1 == null || oldCoef1 <= 0.0) {
            Toast.makeText(this, "Old Coef (K1) harus lebih besar dari 0", Toast.LENGTH_SHORT).show()
            return
        }

        val actual1 = parseDouble(etActual1.text.toString())
        val display1 = parseDouble(etDisplay1.text.toString())
        if (actual1 == null || actual1 <= 0.0 || display1 == null || display1 <= 0.0) {
            Toast.makeText(this, "Isi Actual dan Display Test 1 (> 0)", Toast.LENGTH_SHORT).show()
            return
        }

        val results = mutableListOf<TestResult>()
        val result1 = computeTestResult(1, oldCoef1, actual1, display1, tolerance)
        results.add(result1)

        val test2Visible = layoutTest2.visibility == View.VISIBLE
        val actual2Raw = etActual2.text.toString().trim()
        val display2Raw = etDisplay2.text.toString().trim()
        val hasTest2Values = test2Visible && (actual2Raw.isNotEmpty() || display2Raw.isNotEmpty())

        val test3Visible = layoutTest3.visibility == View.VISIBLE
        val actual3Raw = etActual3.text.toString().trim()
        val display3Raw = etDisplay3.text.toString().trim()
        val hasTest3Values = test3Visible && (actual3Raw.isNotEmpty() || display3Raw.isNotEmpty())

        if (hasTest3Values && !hasTest2Values) {
            Toast.makeText(this, "Lengkapi Test 2 terlebih dahulu sebelum Test 3", Toast.LENGTH_SHORT).show()
            return
        }

        var result2: TestResult? = null
        if (hasTest2Values) {
            val actual2 = parseDouble(actual2Raw)
            val display2 = parseDouble(display2Raw)
            if (actual2 == null || actual2 <= 0.0 || display2 == null || display2 <= 0.0) {
                Toast.makeText(this, "Isi Actual dan Display Test 2 (> 0)", Toast.LENGTH_SHORT).show()
                return
            }

            val oldCoef2Text = etOldCoef2.text.toString().trim()
            val shouldAutoFill2 = oldCoef2Text.isEmpty() || oldCoef2Text == lastAutoOldCoef2
            val oldCoef2 = if (shouldAutoFill2) {
                val formatted = formatCoef3(result1.finalCoef)
                etOldCoef2.setText(formatted)
                lastAutoOldCoef2 = formatted
                result1.finalCoef
            } else {
                val parsed = parseDouble(oldCoef2Text)
                if (parsed == null || parsed <= 0.0) {
                    Toast.makeText(this, "Old Coef (K2) harus lebih besar dari 0", Toast.LENGTH_SHORT).show()
                    return
                }
                parsed
            }

            result2 = computeTestResult(2, oldCoef2, actual2, display2, tolerance)
            results.add(result2)
        } else if (test2Visible && etOldCoef2.text.toString().trim().isEmpty()) {
            val formatted = formatCoef3(result1.finalCoef)
            etOldCoef2.setText(formatted)
            lastAutoOldCoef2 = formatted
        }

        if (hasTest3Values && result2 != null) {
            val actual3 = parseDouble(actual3Raw)
            val display3 = parseDouble(display3Raw)
            if (actual3 == null || actual3 <= 0.0 || display3 == null || display3 <= 0.0) {
                Toast.makeText(this, "Isi Actual dan Display Test 3 (> 0)", Toast.LENGTH_SHORT).show()
                return
            }

            val oldCoef3Text = etOldCoef3.text.toString().trim()
            val shouldAutoFill3 = oldCoef3Text.isEmpty() || oldCoef3Text == lastAutoOldCoef3
            val oldCoef3 = if (shouldAutoFill3) {
                val formatted = formatCoef3(result2.finalCoef)
                etOldCoef3.setText(formatted)
                lastAutoOldCoef3 = formatted
                result2.finalCoef
            } else {
                val parsed = parseDouble(oldCoef3Text)
                if (parsed == null || parsed <= 0.0) {
                    Toast.makeText(this, "Old Coef (K3) harus lebih besar dari 0", Toast.LENGTH_SHORT).show()
                    return
                }
                parsed
            }

            val result3 = computeTestResult(3, oldCoef3, actual3, display3, tolerance)
            results.add(result3)
        } else if (test3Visible && result2 != null && etOldCoef3.text.toString().trim().isEmpty()) {
            val formatted = formatCoef3(result2.finalCoef)
            etOldCoef3.setText(formatted)
            lastAutoOldCoef3 = formatted
        }

        renderReport(tagId, tolerance, results)
    }

    private fun computeTestResult(
        testNumber: Int,
        oldCoef: Double,
        actual: Double,
        display: Double,
        tolerance: Double
    ): TestResult {
        val diff = display - actual
        val errorPct = abs((diff / actual) * 100.0)
        val accuracy = (100.0 - errorPct).coerceAtLeast(0.0)
        val isHeld = errorPct < tolerance
        val finalCoef = if (isHeld) {
            roundCoef3(oldCoef)
        } else {
            roundCoef3(oldCoef * (actual / display))
        }

        val tolText = tolFormatter.format(tolerance)
        val statusMessage = if (isHeld) {
            "Error < $tolText% · Pertahankan Old Coef"
        } else {
            "Error ≥ $tolText% · Update ke New Coef"
        }

        return TestResult(
            testNumber = testNumber,
            oldCoef = oldCoef,
            actual = actual,
            display = display,
            diff = diff,
            errorPct = errorPct,
            accuracy = accuracy,
            finalCoef = finalCoef,
            isHeld = isHeld,
            statusMessage = statusMessage
        )
    }

    private fun renderReport(tagId: String, tolerance: Double, results: List<TestResult>) {
        val typedDate = etDate.text.toString().trim()
        val reportDateStr = if (typedDate.isEmpty()) {
            val fallback = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            etDate.setText(fallback)
            fallback
        } else {
            typedDate
        }
        val tolText = tolFormatter.format(tolerance)

        tvReportDate.text = reportDateStr
        tvReportSubtitle.text = "Belt Scale · Tolerance ±$tolText%"
        if (tagId.isEmpty()) {
            tvReportTagBadge.text = "TAG: -"
        } else {
            tvReportTagBadge.text = "TAG: $tagId"
        }

        bindTestCard(
            results.getOrNull(0),
            cardReportTest1,
            tvReportT1Error,
            tvReportT1OldCoef,
            tvReportT1Actual,
            tvReportT1Display,
            tvReportT1Diff,
            tvReportT1FinalCoef,
            tvReportT1Status
        )
        bindTestCard(
            results.getOrNull(1),
            cardReportTest2,
            tvReportT2Error,
            tvReportT2OldCoef,
            tvReportT2Actual,
            tvReportT2Display,
            tvReportT2Diff,
            tvReportT2FinalCoef,
            tvReportT2Status
        )
        bindTestCard(
            results.getOrNull(2),
            cardReportTest3,
            tvReportT3Error,
            tvReportT3OldCoef,
            tvReportT3Actual,
            tvReportT3Display,
            tvReportT3Diff,
            tvReportT3FinalCoef,
            tvReportT3Status
        )

        if (results.size > 1) {
            val totalActual = results.sumOf { it.actual }
            val totalDisplay = results.sumOf { it.display }
            val totalDiff = totalDisplay - totalActual
            val combinedCoef = roundCoef3(results.first().oldCoef * (totalActual / totalDisplay))

            tvSummaryTotalActual.text = "${formatWeight(totalActual)} kg"
            tvSummaryTotalDisplay.text = "${formatWeight(totalDisplay)} kg"
            tvSummaryTotalDiff.text = formatDiffText(totalDiff)
            tvSummaryCombinedCoef.text = formatCoef3(combinedCoef)
            cardReportSummary.visibility = View.VISIBLE
        } else {
            cardReportSummary.visibility = View.GONE
        }

        val lastResult = results.last()
        tvFinalBannerTitle.text = "FINAL COEF (TEST ${lastResult.testNumber})"
        tvFinalBannerCoef.text = formatCoef3(lastResult.finalCoef)

        val accText = "${pctFormatter.format(lastResult.accuracy)}%"
        tvFinalBannerPill.text = "${lastResult.statusMessage} · Accuracy $accText"

        val pillRadius = dpToPx(50f)
        if (lastResult.isHeld) {
            tvFinalBannerPill.background = createRoundedBg(Color.parseColor("#064E3B"), pillRadius)
            tvFinalBannerPill.setTextColor(Color.parseColor("#34D399"))
        } else {
            tvFinalBannerPill.background = createRoundedBg(Color.parseColor("#3B2F0B"), pillRadius)
            tvFinalBannerPill.setTextColor(Color.parseColor("#FBBF24"))
        }

        layoutReportSection.visibility = View.VISIBLE
        layoutReportSection.post {
            scrollView.smoothScrollTo(0, layoutReportSection.top)
        }
    }

    private fun bindTestCard(
        result: TestResult?,
        card: LinearLayout,
        tvError: TextView,
        tvOldCoef: TextView,
        tvActual: TextView,
        tvDisplay: TextView,
        tvDiff: TextView,
        tvFinalCoef: TextView,
        tvStatus: TextView
    ) {
        if (result == null) {
            card.visibility = View.GONE
            return
        }

        card.visibility = View.VISIBLE
        tvError.text = "Error ${pctFormatter.format(result.errorPct)}%"

        val pillRadius = dpToPx(50f)
        if (result.isHeld) {
            tvError.background = createRoundedBg(Color.parseColor("#D1FAE5"), pillRadius)
            tvError.setTextColor(Color.parseColor("#065F46"))
        } else {
            tvError.background = createRoundedBg(Color.parseColor("#FEF3C7"), pillRadius)
            tvError.setTextColor(Color.parseColor("#92400E"))
        }

        tvOldCoef.text = formatCoef3(result.oldCoef)
        tvActual.text = "${formatWeight(result.actual)} kg"
        tvDisplay.text = "${formatWeight(result.display)} kg"
        tvDiff.text = "Diff: ${formatDiffText(result.diff)}"
        tvFinalCoef.text = "Final: ${formatCoef3(result.finalCoef)}"
        tvStatus.text = result.statusMessage
    }

    private fun downloadReportAsPng() {
        if (layoutReportSection.visibility != View.VISIBLE ||
            layoutReportCard.width <= 0 ||
            layoutReportCard.height <= 0
        ) {
            Toast.makeText(this, "Hitung laporan terlebih dahulu sebelum mengunduh", Toast.LENGTH_SHORT).show()
            return
        }

        val rawTag = etTagId.text.toString().trim()
        val safeTag = if (rawTag.isEmpty()) {
            "BeltScale"
        } else {
            rawTag.replace(Regex("[^A-Za-z0-9_-]"), "_")
        }

        val rawDate = etDate.text.toString().trim()
        val safeDate = if (rawDate.isEmpty()) {
            SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        } else {
            rawDate.replace('/', '-').replace(Regex("[^A-Za-z0-9_-]"), "_")
        }

        val fileName = "SpanReport_${safeTag}_${safeDate}.png"

        val bitmap = captureHighResBitmap(layoutReportCard, scaleFactor = 2f)
        try {
            saveBitmapToMediaStore(bitmap, fileName)
            Toast.makeText(this, "Laporan berhasil disimpan ke Galeri/Download!", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Gagal menyimpan laporan: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        } finally {
            bitmap.recycle()
        }
    }

    private fun captureHighResBitmap(view: View, scaleFactor: Float): Bitmap {
        val targetWidth = (view.width * scaleFactor).toInt().coerceAtLeast(1)
        val targetHeight = (view.height * scaleFactor).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#000000"))
        canvas.scale(scaleFactor, scaleFactor)
        view.draw(canvas)
        return bitmap
    }

    private fun saveBitmapToMediaStore(bitmap: Bitmap, fileName: String) {
        val resolver = contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "image/png")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                ?: throw IllegalStateException("Tidak dapat membuat file di MediaStore Downloads")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        throw IllegalStateException("Gagal menulis gambar PNG")
                    }
                } ?: throw IllegalStateException("OutputStream tidak tersedia")

                contentValues.clear()
                contentValues.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            }
        } else {
            val downloadsDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: filesDir
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }
            val imageFile = File(downloadsDir, fileName)
            FileOutputStream(imageFile).use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    throw IllegalStateException("Gagal menulis gambar PNG")
                }
            }

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.DATE_ADDED, System.currentTimeMillis() / 1000)
                @Suppress("DEPRECATION")
                put(MediaStore.Images.Media.DATA, imageFile.absolutePath)
            }
            resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        }
    }

    private fun showBestPracticeDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)

        val cardBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(Color.parseColor("#1A1D24"))
            cornerRadius = dpToPx(16f)
            setStroke(dpToPx(1f).toInt(), Color.parseColor("#2B303C"))
        }

        val rootCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = cardBg
            val pad = dpToPx(20f).toInt()
            setPadding(pad, pad, pad, pad)
        }

        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(14f).toInt()
            }
        }

        val iconCircleBg = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.parseColor("#E2D9C8"))
        }

        val iconSize = dpToPx(26f).toInt()
        val iconView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(iconSize, iconSize)
            background = iconCircleBg
            gravity = Gravity.CENTER
            text = "i"
            setTextColor(Color.parseColor("#111318"))
            textSize = 14f
            typeface = Typeface.create("serif", Typeface.BOLD_ITALIC)
        }

        val titleView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f
            ).apply {
                marginStart = dpToPx(12f).toInt()
            }
            text = "Best Practice Lapangan"
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 17f
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        }

        headerRow.addView(iconView)
        headerRow.addView(titleView)
        rootCard.addView(headerRow)

        rootCard.addView(createDialogDivider(marginTopDp = 0f, marginBottomDp = 14f))

        val contentScroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            isVerticalScrollBarEnabled = false
        }

        val sectionsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        sectionsContainer.addView(
            createPracticeSection(
                title = "Error < 0,5%",
                description = "Jangan diubah. Akurasi masuk target toleransi (±0,5%), biarkan sistem stabil."
            )
        )
        sectionsContainer.addView(createDialogDivider(marginTopDp = 12f, marginBottomDp = 12f))

        sectionsContainer.addView(
            createPracticeSection(
                title = "Error 0,5% – 1,5%",
                description = "Update ke New Coef, lalu wajib verifikasi dengan pengetesan berikutnya."
            )
        )
        sectionsContainer.addView(createDialogDivider(marginTopDp = 12f, marginBottomDp = 12f))

        sectionsContainer.addView(
            createPracticeSection(
                title = "Error > 1,5%",
                description = "Langsung ubah koefisien di indikator, lalu lakukan pengetesan ulang."
            )
        )

        contentScroll.addView(sectionsContainer)
        rootCard.addView(contentScroll)

        val btnBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(Color.parseColor("#CBD5E1"))
            cornerRadius = dpToPx(10f)
        }

        val btnClose = AppCompatButton(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(46f).toInt()
            ).apply {
                topMargin = dpToPx(20f).toInt()
            }
            background = btnBg
            stateListAnimator = null
            elevation = 0f
            text = "MENGERTI"
            isAllCaps = true
            setTextColor(Color.parseColor("#0D0E12"))
            textSize = 13f
            typeface = Typeface.create("monospace", Typeface.BOLD)
            letterSpacing = 0.1f
            gravity = Gravity.CENTER
            setOnClickListener {
                dialog.dismiss()
            }
        }
        rootCard.addView(btnClose)

        dialog.setContentView(rootCard)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            setDimAmount(0.75f)
            val widthPx = (resources.displayMetrics.widthPixels * 0.90f).toInt()
            setLayout(widthPx, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        dialog.show()
    }

    private fun createPracticeSection(title: String, description: String): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            val tvTitle = TextView(this@MainActivity).apply {
                text = title
                setTextColor(Color.parseColor("#F8FAFC"))
                textSize = 14f
                typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            }

            val tvDesc = TextView(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = dpToPx(4f).toInt()
                }
                text = description
                setTextColor(Color.parseColor("#94A3B8"))
                textSize = 13f
                setLineSpacing(dpToPx(2f), 1.0f)
            }

            addView(tvTitle)
            addView(tvDesc)
        }
    }

    private fun createDialogDivider(marginTopDp: Float, marginBottomDp: Float): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(1f).toInt().coerceAtLeast(1)
            ).apply {
                topMargin = dpToPx(marginTopDp).toInt()
                bottomMargin = dpToPx(marginBottomDp).toInt()
            }
            setBackgroundColor(Color.parseColor("#262A34"))
        }
    }

    private fun resetAll() {
        etTagId.text.clear()
        etTolerance.setText("0.5")
        setTodayDate()

        etOldCoef1.text.clear()
        etActual1.text.clear()
        etDisplay1.text.clear()

        etOldCoef2.text.clear()
        etActual2.text.clear()
        etDisplay2.text.clear()
        layoutTest2.visibility = View.GONE
        btnToggleTest2.text = "+ Add Test 2"
        lastAutoOldCoef2 = null

        etOldCoef3.text.clear()
        etActual3.text.clear()
        etDisplay3.text.clear()
        layoutTest3.visibility = View.GONE
        btnToggleTest3.visibility = View.GONE
        btnToggleTest3.text = "+ Add Test 3"
        lastAutoOldCoef3 = null

        layoutReportSection.visibility = View.GONE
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

    private fun formatDiffText(diff: Double): String {
        return when {
            abs(diff) < 1e-6 -> "0 kg (Pas)"
            diff < 0 -> "-${formatWeight(abs(diff))} kg (Kurang)"
            else -> "+${formatWeight(diff)} kg (Lebih)"
        }
    }

    private fun createRoundedBg(color: Int, radiusPx: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            cornerRadius = radiusPx
        }
    }

    private fun dpToPx(dp: Float): Float {
        return dp * resources.displayMetrics.density
    }
}
