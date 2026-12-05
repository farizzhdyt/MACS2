package com.example.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.CommissioningUnit
import com.example.data.model.TemuanItem
import java.io.File
import java.io.FileOutputStream

enum class ExportFormat {
  PDF,
  PNG,
}

object ReportExporter {

  private const val PAGE_WIDTH = 1240
  private const val MARGIN = 56f

  fun exportMonthlyReport(
    context: Context,
    units: List<CommissioningUnit>,
    yearMonth: String,
    format: ExportFormat,
  ): Result<File> = runCatching {
    val rows = units.filter { it.referenceMonth() == yearMonth }
    val rowHeight = 52f
    val headerBlock = 250f
    val tableHeader = 54f
    val contentHeight =
      (headerBlock + tableHeader + (rows.size.coerceAtLeast(1) * rowHeight) + 120f)
        .toInt()
        .coerceAtLeast(1000)

    val bitmap = Bitmap.createBitmap(PAGE_WIDTH, contentHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawMonthlyCanvas(canvas, contentHeight, rows, yearMonth)

    val safeMonth = yearMonth.replace(Regex("[^0-9\\-]"), "")
    val ext = if (format == ExportFormat.PDF) "pdf" else "png"
    saveOutput(context, bitmap, "Laporan_Commissioning_${safeMonth}.$ext", format)
  }

  fun exportSingleUnitReport(
    context: Context,
    unit: CommissioningUnit,
    format: ExportFormat,
  ): Result<File> = runCatching {
    val preList = unit.temuanPreComm
    val commList = unit.temuanComm
    val preRows = preList.size.coerceAtLeast(1)
    val commRows = commList.size.coerceAtLeast(1)
    val totalHeight = (680f + (preRows + commRows) * 48f + 160f).toInt().coerceAtLeast(1250)

    val bitmap = Bitmap.createBitmap(PAGE_WIDTH, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawSingleUnitCanvas(canvas, totalHeight, unit)

    val safeHull = unit.noLambung.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
    val ext = if (format == ExportFormat.PDF) "pdf" else "png"
    saveOutput(context, bitmap, "Commissioning_${safeHull}.$ext", format)
  }

  fun shareReportFile(context: Context, file: File, format: ExportFormat) {
    val uri =
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val mime = if (format == ExportFormat.PDF) "application/pdf" else "image/png"
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, file.nameWithoutExtension)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(intent, "Bagikan Laporan Commissioning"))
  }

  private fun saveOutput(
    context: Context,
    bitmap: Bitmap,
    filename: String,
    format: ExportFormat,
  ): File {
    val dir = File(context.cacheDir, "reports").apply { mkdirs() }
    val outFile = File(dir, filename)

    if (format == ExportFormat.PNG) {
      FileOutputStream(outFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
      }
    } else {
      val pdf = PdfDocument()
      val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
      val page = pdf.startPage(pageInfo)
      page.canvas.drawBitmap(bitmap, 0f, 0f, null)
      pdf.finishPage(page)
      FileOutputStream(outFile).use { fos -> pdf.writeTo(fos) }
      pdf.close()
    }
    bitmap.recycle()
    return outFile
  }

  private fun drawMonthlyCanvas(
    canvas: Canvas,
    height: Int,
    rows: List<CommissioningUnit>,
    yearMonth: String,
  ) {
    canvas.drawColor(Color.WHITE)
    val darkNavy = Color.parseColor("#131A26")
    val gold = Color.parseColor("#C7963B")
    val slate = Color.parseColor("#475569")
    val border = Color.parseColor("#CBD5E1")
    val zebra = Color.parseColor("#F8FAFC")

    val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = darkNavy }
    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 170f, headerPaint)

    val goldLinePaint = Paint().apply { color = gold }
    canvas.drawRect(0f, 170f, PAGE_WIDTH.toFloat(), 178f, goldLinePaint)

    val titlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 32f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      }
    val subPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E2B86B")
        textSize = 20f
      }

    canvas.drawText("LAPORAN BULANAN COMMISSIONING ALAT BERAT", MARGIN, 78f, titlePaint)
    canvas.drawText(
      "Monitoring Unit Under SIS  •  Periode: $yearMonth  •  Total Unit: ${rows.size}",
      MARGIN,
      124f,
      subPaint,
    )

    val cols = floatArrayOf(MARGIN, 230f, 480f, 730f, 900f, 1050f, PAGE_WIDTH - MARGIN)
    val headers = listOf("No. Lambung", "Jenis / Kelas", "Area Kerja", "Status A2B", "Tgl Comm", "Status")
    var y = 225f

    val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = darkNavy }
    canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 50f, thPaint)

    val thTextPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 18f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      }
    headers.forEachIndexed { i, title ->
      canvas.drawText(title, cols[i] + 10f, y + 32f, thTextPaint)
    }

    y += 50f
    val cellTextPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 16f
      }
    val borderPaint =
      Paint().apply {
        color = border
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
      }

    if (rows.isEmpty()) {
      canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 60f, borderPaint)
      cellTextPaint.color = slate
      canvas.drawText("Tidak ada data unit pada periode $yearMonth.", MARGIN + 20f, y + 36f, cellTextPaint)
    } else {
      rows.forEachIndexed { idx, r ->
        if (idx % 2 == 1) {
          canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 50f, Paint().apply { color = zebra })
        }
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 50f, borderPaint)
        val statusText = if (r.isClose) "Close" else "Open"
        val values =
          listOf(
            r.noLambung.take(14),
            "${r.jenisUnit} (${r.kelasUnit})".take(22),
            r.areaKerja.take(22),
            r.statusUnitA2B,
            r.tglComm.ifBlank { r.jadwalComm.ifBlank { "-" } },
            statusText,
          )
        values.forEachIndexed { i, v ->
          cellTextPaint.typeface =
            if (i == 0 || i == 5) Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            else Typeface.DEFAULT
          cellTextPaint.color =
            when {
              i == 5 && r.isClose -> Color.parseColor("#166534")
              i == 5 && !r.isClose -> Color.parseColor("#92400E")
              else -> Color.parseColor("#0F172A")
            }
          canvas.drawText(v, cols[i] + 10f, y + 32f, cellTextPaint)
        }
        y += 50f
      }
    }

    val footerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = slate
        textSize = 15f
      }
    canvas.drawText("SIS Fleet Commissioning Monitor • Dokumen dibuat otomatis", MARGIN, height - 32f, footerPaint)
  }

  private fun drawSingleUnitCanvas(
    canvas: Canvas,
    height: Int,
    unit: CommissioningUnit,
  ) {
    canvas.drawColor(Color.WHITE)
    val darkNavy = Color.parseColor("#131A26")
    val gold = Color.parseColor("#C7963B")
    val amberHeader = Color.parseColor("#B45309")
    val border = Color.parseColor("#CBD5E1")
    val labelBg = Color.parseColor("#F8FAFC")

    canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 165f, Paint().apply { color = darkNavy })
    canvas.drawRect(0f, 165f, PAGE_WIDTH.toFloat(), 173f, Paint().apply { color = gold })

    val titlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 30f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      }
    val subPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E2B86B")
        textSize = 20f
      }
    val statusStr = if (unit.isClose) "Close (Tercapai)" else "Open (Belum Tercapai)"
    canvas.drawText("BERITA ACARA & STATUS COMMISSIONING UNIT", MARGIN, 75f, titlePaint)
    canvas.drawText("No. Lambung: ${unit.noLambung}  •  Status: $statusStr", MARGIN, 120f, subPaint)

    val infoRows =
      listOf(
        "Jenis / Kelas Unit" to "${unit.jenisUnit} - ${unit.kelasUnit}",
        "Area & Tipe Pekerjaan" to "${unit.areaKerja} (${unit.tipePekerjaan})",
        "Status Unit A2B" to
          if (unit.isUnitBaru) "Unit Baru (Tanpa Expired)"
          else "${unit.statusUnitA2B} (Exp: ${unit.tglExpired.ifBlank { "-" }})",
        "Tanggal Pre-Comm / Comm" to
          "${unit.tglPreComm.ifBlank { "-" }} / ${unit.tglComm.ifBlank { "-" }} (Jadwal: ${unit.jadwalComm.ifBlank { "-" }})",
        "Kelengkapan Surat KTT" to
          "Pre-Comm: ${unit.suratPreCommKTT}  •  Radio: ${unit.suratRadioKTT}  •  Historical: ${unit.historicalUnit}",
        "Dokumentasi & Pendaftaran" to
          "Foto Radio: ${unit.fotosRadio.size} (${unit.statusCommRadio})  •  Foto Unit: ${unit.fotosUnit.size} (${unit.statusDokUnit})  •  ${unit.statusPendaftaran}",
      )

    var y = 210f
    val borderPaint =
      Paint().apply {
        color = border
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
      }
    val keyPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E293B")
        textSize = 17f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      }
    val valPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 17f
      }

    infoRows.forEach { (k, v) ->
      canvas.drawRect(MARGIN, y, 420f, y + 46f, Paint().apply { color = labelBg })
      canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 46f, borderPaint)
      canvas.drawLine(420f, y, 420f, y + 46f, borderPaint)
      canvas.drawText(k, MARGIN + 14f, y + 29f, keyPaint)
      canvas.drawText(v.take(78), 436f, y + 29f, valPaint)
      y += 46f
    }

    y += 34f
    y = drawTemuanSection(
      canvas = canvas,
      startY = y,
      title = "Daftar Temuan Pre-Commissioning (${unit.temuanPreComm.size})",
      headerColor = amberHeader,
      list = unit.temuanPreComm,
    )

    y += 32f
    drawTemuanSection(
      canvas = canvas,
      startY = y,
      title = "Daftar Temuan Commissioning (${unit.temuanComm.size})",
      headerColor = darkNavy,
      list = unit.temuanComm,
    )

    val footerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#64748B")
        textSize = 15f
      }
    canvas.drawText("SIS Fleet Commissioning Monitor • Laporan Unit ${unit.noLambung}", MARGIN, height - 30f, footerPaint)
  }

  private fun drawTemuanSection(
    canvas: Canvas,
    startY: Float,
    title: String,
    headerColor: Int,
    list: List<TemuanItem>,
  ): Float {
    var y = startY
    val sectionTitlePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#131A26")
        textSize = 21f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      }
    canvas.drawText(title, MARGIN, y, sectionTitlePaint)
    y += 16f

    canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 44f, Paint().apply { color = headerColor })
    val thPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 17f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
      }
    canvas.drawText("No", MARGIN + 16f, y + 28f, thPaint)
    canvas.drawText("Deskripsi Temuan", MARGIN + 90f, y + 28f, thPaint)
    canvas.drawText("Status", PAGE_WIDTH - MARGIN - 130f, y + 28f, thPaint)
    y += 44f

    val borderPaint =
      Paint().apply {
        color = Color.parseColor("#CBD5E1")
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
      }
    val textPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A")
        textSize = 16f
      }

    if (list.isEmpty()) {
      canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 46f, borderPaint)
      textPaint.color = Color.parseColor("#64748B")
      canvas.drawText("Tidak ada temuan tercatat.", MARGIN + 20f, y + 29f, textPaint)
      y += 46f
    } else {
      list.forEachIndexed { idx, item ->
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + 46f, borderPaint)
        textPaint.color = Color.parseColor("#0F172A")
        canvas.drawText("${idx + 1}", MARGIN + 20f, y + 29f, textPaint)
        canvas.drawText(item.nama.take(75), MARGIN + 90f, y + 29f, textPaint)

        val isClose = item.status == "Close"
        val badgeRect = RectF(PAGE_WIDTH - MARGIN - 140f, y + 9f, PAGE_WIDTH - MARGIN - 24f, y + 37f)
        val badgeBg =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(if (isClose) "#DCFCE7" else "#FEF3C7")
          }
        val badgeText =
          Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(if (isClose) "#166534" else "#92400E")
            textSize = 15f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
          }
        canvas.drawRoundRect(badgeRect, 14f, 14f, badgeBg)
        canvas.drawText(item.status, badgeRect.centerX(), badgeRect.centerY() + 5f, badgeText)
        y += 46f
      }
    }
    return y
  }
}
