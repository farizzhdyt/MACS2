package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.CommissioningCatalog
import com.example.data.model.CommissioningUnit
import com.example.data.repository.CommissioningRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val message: String) : UiState<Nothing>
}

data class DashboardKpi(
  val total: Int = 0,
  val closeCount: Int = 0,
  val openCount: Int = 0,
  val expiredWarningCount: Int = 0,
)

data class JenisChartBar(
  val jenis: String,
  val closeCount: Int,
  val openCount: Int,
)

data class MonthlyTrendPoint(
  val yearMonth: String,
  val totalScheduled: Int,
  val closeCount: Int,
)

data class FilterState(
  val query: String = "",
  val jenisUnit: String = "",
  val statusA2B: String = "",
  val statusCommissioning: String = "",
  val reportMonth: String = SimpleDateFormat("yyyy-MM", Locale.US).format(Date()),
)

data class DashboardSnapshot(
  val allUnits: List<CommissioningUnit>,
  val filteredUnits: List<CommissioningUnit>,
  val kpi: DashboardKpi,
  val clusterBars: List<JenisChartBar>,
  val trendPoints: List<MonthlyTrendPoint>,
  val filter: FilterState,
)

class CommissioningViewModel(
  private val repository: CommissioningRepository,
  private val currentUserId: String,
) : ViewModel() {

  private val _filterState = MutableStateFlow(FilterState())
  val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
  val events: SharedFlow<String> = _events.asSharedFlow()

  private val unitsState: StateFlow<UiState<List<CommissioningUnit>>> =
    repository
      .observeUnits(currentUserId)
      .map<List<CommissioningUnit>, UiState<List<CommissioningUnit>>> { units ->
        UiState.Success(units.sortedBy { it.noLambung.lowercase() })
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing units", rootError)
        emit(UiState.Error(rootError.localizedMessage ?: "Gagal memuat data unit."))
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  val dashboardState: StateFlow<UiState<DashboardSnapshot>> =
    combine(unitsState, _filterState) { state, filter ->
        when (state) {
          is UiState.Loading -> UiState.Loading
          is UiState.Error -> state
          is UiState.Success -> UiState.Success(buildSnapshot(state.data, filter))
        }
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading,
      )

  fun updateQuery(query: String) {
    _filterState.value = _filterState.value.copy(query = query)
  }

  fun updateJenisFilter(jenis: String) {
    _filterState.value = _filterState.value.copy(jenisUnit = jenis)
  }

  fun updateA2BFilter(statusA2B: String) {
    _filterState.value = _filterState.value.copy(statusA2B = statusA2B)
  }

  fun updateStatusFilter(status: String) {
    _filterState.value = _filterState.value.copy(statusCommissioning = status)
  }

  fun updateReportMonth(month: String) {
    _filterState.value = _filterState.value.copy(reportMonth = month)
  }

  fun clearFilters() {
    val currentMonth = _filterState.value.reportMonth
    _filterState.value = FilterState(reportMonth = currentMonth)
  }

  fun saveUnit(unit: CommissioningUnit, onSaved: () -> Unit) {
    if (_isSaving.value) return
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.saveUnit(unit)
      _isSaving.value = false
      result
        .onSuccess {
          val msg =
            if (unit.id.isBlank()) {
              "Unit ${unit.noLambung} berhasil ditambahkan."
            } else {
              "Data unit ${unit.noLambung} diperbarui."
            }
          _events.emit(msg)
          onSaved()
        }
        .onFailure { err ->
          _events.emit(err.localizedMessage ?: "Gagal menyimpan data unit.")
        }
    }
  }

  fun deleteUnit(unit: CommissioningUnit) {
    viewModelScope.launch {
      repository
        .deleteUnit(unit.id)
        .onSuccess { _events.emit("Unit ${unit.noLambung} telah dihapus.") }
        .onFailure { err ->
          _events.emit(err.localizedMessage ?: "Gagal menghapus unit.")
        }
    }
  }

  fun emitMessage(message: String) {
    viewModelScope.launch { _events.emit(message) }
  }

  private fun buildSnapshot(
    units: List<CommissioningUnit>,
    filter: FilterState,
  ): DashboardSnapshot {
    val queryLower = filter.query.trim().lowercase()
    val filtered =
      units.filter { u ->
        val matchesQuery =
          queryLower.isEmpty() ||
            u.noLambung.lowercase().contains(queryLower) ||
            u.areaKerja.lowercase().contains(queryLower) ||
            u.tipePekerjaan.lowercase().contains(queryLower)
        val matchesJenis = filter.jenisUnit.isEmpty() || u.jenisUnit == filter.jenisUnit
        val matchesA2B = filter.statusA2B.isEmpty() || u.statusUnitA2B == filter.statusA2B
        val matchesStatus =
          filter.statusCommissioning.isEmpty() ||
            u.statusCommissioning == filter.statusCommissioning
        matchesQuery && matchesJenis && matchesA2B && matchesStatus
      }

    val closeTotal = units.count { it.isClose }
    val openTotal = units.size - closeTotal
    val expWarnTotal = units.count { it.isExpiringWarning() }

    val clusterBars =
      CommissioningCatalog.jenisUnitList.map { jenis ->
        val byJenis = units.filter { it.jenisUnit == jenis }
        JenisChartBar(
          jenis = jenis,
          closeCount = byJenis.count { it.isClose },
          openCount = byJenis.count { !it.isClose },
        )
      }

    val monthGroups =
      units
        .mapNotNull { u -> u.referenceMonth()?.let { ym -> ym to u } }
        .groupBy({ it.first }, { it.second })
        .toSortedMap()

    val trendPoints =
      if (monthGroups.isEmpty()) {
        emptyList()
      } else {
        monthGroups.map { (ym, list) ->
          MonthlyTrendPoint(
            yearMonth = ym,
            totalScheduled = list.size,
            closeCount = list.count { it.isClose },
          )
        }
      }

    return DashboardSnapshot(
      allUnits = units,
      filteredUnits = filtered,
      kpi =
        DashboardKpi(
          total = units.size,
          closeCount = closeTotal,
          openCount = openTotal,
          expiredWarningCount = expWarnTotal,
        ),
      clusterBars = clusterBars,
      trendPoints = trendPoints,
      filter = filter,
    )
  }

  private companion object {
    const val TAG = "CommissioningVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
