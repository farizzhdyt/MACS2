package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@Keep
@IgnoreExtraProperties
data class TemuanItem(
  val nama: String = "",
  val status: String = "Open",
) {
  fun toMap(): Map<String, String> = mapOf("nama" to nama.trim(), "status" to status)
}

@Keep
@IgnoreExtraProperties
data class CommissioningUnit(
  @DocumentId val id: String = "",
  val userId: String = "",
  val noLambung: String = "",
  val jenisUnit: String = "Excavator",
  val kelasUnit: String = "SK 330",
  val tipePekerjaan: String = "",
  val areaKerja: String = "",
  val statusUnitA2B: String = "Unit Lama",
  val tglExpired: String = "",
  val suratPreCommKTT: String = "Open",
  val suratRadioKTT: String = "Open",
  val historicalUnit: String = "Open",
  val statusCommRadio: String = "Open",
  val statusDokUnit: String = "Open",
  val fotosRadio: List<String> = emptyList(),
  val fotosUnit: List<String> = emptyList(),
  val tglPreComm: String = "",
  val tglComm: String = "",
  val jadwalComm: String = "",
  val statusPendaftaran: String = "Belum Didaftarkan",
  val statusCommissioning: String = "Open",
  val temuanPreComm: List<TemuanItem> = emptyList(),
  val temuanComm: List<TemuanItem> = emptyList(),
  @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
  @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null,
) {
  val isUnitBaru: Boolean
    get() = statusUnitA2B == "Unit Baru"

  val isClose: Boolean
    get() = statusCommissioning == "Close"

  fun effectiveExpiredDate(): String = if (isUnitBaru) "" else tglExpired.trim()

  fun daysUntilExpired(todayMillis: Long = System.currentTimeMillis()): Int? {
    if (isUnitBaru || tglExpired.isBlank()) return null
    return try {
      val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
      val expDate = sdf.parse(tglExpired.trim()) ?: return null
      val todayStr = sdf.format(Date(todayMillis))
      val todayDate = sdf.parse(todayStr) ?: return null
      val diffMs = expDate.time - todayDate.time
      TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
    } catch (_: Exception) {
      null
    }
  }

  fun isExpiringWarning(todayMillis: Long = System.currentTimeMillis()): Boolean {
    val days = daysUntilExpired(todayMillis) ?: return false
    return days <= 45
  }

  fun referenceMonth(): String? {
    val ref = tglComm.ifBlank { jadwalComm.ifBlank { tglPreComm } }
    return if (ref.length >= 7) ref.substring(0, 7) else null
  }

  fun toCreateMap(ownerUid: String): Map<String, Any> {
    val normalizedExpired = if (statusUnitA2B == "Unit Baru") "" else tglExpired.trim()
    return mapOf(
      "userId" to ownerUid,
      "noLambung" to noLambung.trim().take(40),
      "jenisUnit" to jenisUnit,
      "kelasUnit" to kelasUnit.trim().take(60),
      "tipePekerjaan" to tipePekerjaan.trim().take(120),
      "areaKerja" to areaKerja.trim().take(120),
      "statusUnitA2B" to statusUnitA2B,
      "tglExpired" to normalizedExpired.take(20),
      "suratPreCommKTT" to suratPreCommKTT,
      "suratRadioKTT" to suratRadioKTT,
      "historicalUnit" to historicalUnit,
      "statusCommRadio" to statusCommRadio,
      "statusDokUnit" to statusDokUnit,
      "fotosRadio" to fotosRadio.take(30),
      "fotosUnit" to fotosUnit.take(30),
      "tglPreComm" to tglPreComm.trim().take(20),
      "tglComm" to tglComm.trim().take(20),
      "jadwalComm" to jadwalComm.trim().take(20),
      "statusPendaftaran" to statusPendaftaran,
      "statusCommissioning" to statusCommissioning,
      "temuanPreComm" to temuanPreComm.filter { it.nama.isNotBlank() }.take(50).map { it.toMap() },
      "temuanComm" to temuanComm.filter { it.nama.isNotBlank() }.take(50).map { it.toMap() },
      "createdAt" to FieldValue.serverTimestamp(),
      "updatedAt" to FieldValue.serverTimestamp(),
    )
  }

  fun toUpdateMap(): Map<String, Any> {
    val normalizedExpired = if (statusUnitA2B == "Unit Baru") "" else tglExpired.trim()
    return mapOf(
      "noLambung" to noLambung.trim().take(40),
      "jenisUnit" to jenisUnit,
      "kelasUnit" to kelasUnit.trim().take(60),
      "tipePekerjaan" to tipePekerjaan.trim().take(120),
      "areaKerja" to areaKerja.trim().take(120),
      "statusUnitA2B" to statusUnitA2B,
      "tglExpired" to normalizedExpired.take(20),
      "suratPreCommKTT" to suratPreCommKTT,
      "suratRadioKTT" to suratRadioKTT,
      "historicalUnit" to historicalUnit,
      "statusCommRadio" to statusCommRadio,
      "statusDokUnit" to statusDokUnit,
      "fotosRadio" to fotosRadio.take(30),
      "fotosUnit" to fotosUnit.take(30),
      "tglPreComm" to tglPreComm.trim().take(20),
      "tglComm" to tglComm.trim().take(20),
      "jadwalComm" to jadwalComm.trim().take(20),
      "statusPendaftaran" to statusPendaftaran,
      "statusCommissioning" to statusCommissioning,
      "temuanPreComm" to temuanPreComm.filter { it.nama.isNotBlank() }.take(50).map { it.toMap() },
      "temuanComm" to temuanComm.filter { it.nama.isNotBlank() }.take(50).map { it.toMap() },
      "updatedAt" to FieldValue.serverTimestamp(),
    )
  }
}

object CommissioningCatalog {
  val jenisUnitList = listOf("Excavator", "Bulldozer", "Compac", "Dumptruck")
  val kelasUnitList =
    listOf(
      "SK 330",
      "PC 210 LA",
      "PC 200 LA",
      "PC 200",
      "525D",
      "526D",
      "D85 ESS",
      "SY 365 Pro",
      "FM260JD",
      "FM280JD",
    )
  val statusA2BList = listOf("Unit Lama", "Unit Baru")
  val openCloseList = listOf("Open", "Close")
  val statusPendaftaranList = listOf("Belum Didaftarkan", "Sudah Didaftarkan")
}
