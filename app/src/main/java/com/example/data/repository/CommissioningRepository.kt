package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.R
import com.example.data.firestore.OperationType
import com.example.data.firestore.handleFirestoreError
import com.example.data.model.CommissioningUnit
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val Context.themeDataStore by preferencesDataStore(name = "sis_fleet_prefs")

class ThemePreferencesRepository(private val context: Context) {
  private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")

  val isDarkTheme: Flow<Boolean> =
    context.themeDataStore.data.map { prefs -> prefs[darkModeKey] ?: true }

  suspend fun setDarkTheme(enabled: Boolean) {
    context.themeDataStore.edit { prefs -> prefs[darkModeKey] = enabled }
  }
}

class CommissioningRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = com.google.firebase.Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    ),
    com.google.firebase.Firebase.auth,
  )

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("Silakan masuk dengan Google terlebih dahulu.")

  fun observeUnits(userId: String): Flow<List<CommissioningUnit>> = flow {
    val uid = requireUserId()
    check(uid == userId) { "Sesi pengguna berubah." }
    val path = "users/$uid/units"
    emitAll(
      db.collection("users")
        .document(uid)
        .collection("units")
        .snapshots()
        .map { snapshot ->
          snapshot.toObjects(
            CommissioningUnit::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun saveUnit(unit: CommissioningUnit): Result<Unit> {
    val isNew = unit.id.isBlank()
    val op = if (isNew) OperationType.CREATE else OperationType.UPDATE
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/units"
    return try {
      val uid = requireUserId()
      validateUnitForRules(unit)
      val colRef = db.collection("users").document(uid).collection("units")
      if (isNew) {
        val docRef = colRef.document()
        docPath = docRef.path
        docRef.set(unit.toCreateMap(uid)).await()
      } else {
        val docRef = colRef.document(unit.id)
        docPath = docRef.path
        docRef.update(unit.toUpdateMap()).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, op, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteUnit(unitId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/units/$unitId"
    return try {
      val uid = requireUserId()
      require(unitId.isNotBlank()) { "ID Unit tidak boleh kosong." }
      val docRef = db.collection("users").document(uid).collection("units").document(unitId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  private fun validateUnitForRules(unit: CommissioningUnit) {
    require(unit.noLambung.trim().isNotEmpty()) { "No. Lambung unit wajib diisi." }
    require(unit.tipePekerjaan.trim().isNotEmpty()) { "Tipe pekerjaan unit wajib diisi." }
    require(unit.areaKerja.trim().isNotEmpty()) { "Area kerja unit wajib diisi." }
    if (unit.statusUnitA2B == "Unit Lama") {
      require(unit.tglExpired.trim().length >= 8) {
        "Tanggal Expired wajib diisi untuk Unit Lama."
      }
    }
  }
}
