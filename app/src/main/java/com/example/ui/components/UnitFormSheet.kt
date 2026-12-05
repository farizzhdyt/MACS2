package com.example.ui.components

import android.app.DatePickerDialog
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.CommissioningCatalog
import com.example.data.model.CommissioningUnit
import com.example.data.model.TemuanItem
import com.example.ui.theme.FleetTheme
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitFormSheet(
  initialUnit: CommissioningUnit?,
  isSaving: Boolean,
  onDismiss: () -> Unit,
  onSave: (CommissioningUnit) -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var noLambung by remember(initialUnit) { mutableStateOf(initialUnit?.noLambung ?: "") }
  var jenisUnit by remember(initialUnit) {
    mutableStateOf(initialUnit?.jenisUnit ?: CommissioningCatalog.jenisUnitList.first())
  }
  var kelasUnit by remember(initialUnit) {
    mutableStateOf(initialUnit?.kelasUnit ?: CommissioningCatalog.kelasUnitList.first())
  }
  var tipePekerjaan by remember(initialUnit) { mutableStateOf(initialUnit?.tipePekerjaan ?: "") }
  var areaKerja by remember(initialUnit) { mutableStateOf(initialUnit?.areaKerja ?: "") }
  var statusUnitA2B by remember(initialUnit) {
    mutableStateOf(initialUnit?.statusUnitA2B ?: "Unit Lama")
  }
  var tglExpired by remember(initialUnit) { mutableStateOf(initialUnit?.tglExpired ?: "") }

  var suratPreCommKTT by remember(initialUnit) {
    mutableStateOf(initialUnit?.suratPreCommKTT ?: "Open")
  }
  var suratRadioKTT by remember(initialUnit) {
    mutableStateOf(initialUnit?.suratRadioKTT ?: "Open")
  }
  var historicalUnit by remember(initialUnit) {
    mutableStateOf(initialUnit?.historicalUnit ?: "Open")
  }
  var statusCommRadio by remember(initialUnit) {
    mutableStateOf(initialUnit?.statusCommRadio ?: "Open")
  }
  var statusDokUnit by remember(initialUnit) {
    mutableStateOf(initialUnit?.statusDokUnit ?: "Open")
  }

  val fotosRadio =
    remember(initialUnit) {
      mutableStateListOf<String>().apply { addAll(initialUnit?.fotosRadio ?: emptyList()) }
    }
  val fotosUnit =
    remember(initialUnit) {
      mutableStateListOf<String>().apply { addAll(initialUnit?.fotosUnit ?: emptyList()) }
    }

  var tglPreComm by remember(initialUnit) { mutableStateOf(initialUnit?.tglPreComm ?: "") }
  var tglComm by remember(initialUnit) { mutableStateOf(initialUnit?.tglComm ?: "") }
  var jadwalComm by remember(initialUnit) { mutableStateOf(initialUnit?.jadwalComm ?: "") }
  var statusPendaftaran by remember(initialUnit) {
    mutableStateOf(initialUnit?.statusPendaftaran ?: "Belum Didaftarkan")
  }
  var statusCommissioning by remember(initialUnit) {
    mutableStateOf(initialUnit?.statusCommissioning ?: "Open")
  }

  val temuanPreComm =
    remember(initialUnit) {
      mutableStateListOf<TemuanItem>().apply { addAll(initialUnit?.temuanPreComm ?: emptyList()) }
    }
  val temuanComm =
    remember(initialUnit) {
      mutableStateListOf<TemuanItem>().apply { addAll(initialUnit?.temuanComm ?: emptyList()) }
    }

  var validationError by remember { mutableStateOf<String?>(null) }

  val radioPhotoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(30)) { uris ->
      uris.forEach { uri ->
        try {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        } catch (_: Exception) {}
        val s = uri.toString()
        if (fotosRadio.size < 30 && s !in fotosRadio) fotosRadio.add(s)
      }
    }

  val unitPhotoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(30)) { uris ->
      uris.forEach { uri ->
        try {
          context.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION,
          )
        } catch (_: Exception) {}
        val s = uri.toString()
        if (fotosUnit.size < 30 && s !in fotosUnit) fotosUnit.add(s)
      }
    }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text =
            if (initialUnit == null) "Tambah Data Commissioning"
            else "Edit Unit: ${initialUnit.noLambung}",
          style = MaterialTheme.typography.titleLarge,
        )
        IconButton(onClick = onDismiss) {
          Icon(Icons.Rounded.Close, contentDescription = "Tutup form")
        }
      }

      if (validationError != null) {
        Surface(
          color = FleetTheme.colors.dangerContainer,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, FleetTheme.colors.danger.copy(alpha = 0.45f)),
        ) {
          Text(
            text = validationError.orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            color = FleetTheme.colors.onDangerContainer,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
          )
        }
      }

      // 1. Identitas & Area Operasional
      SectionHeader("1. Identitas, Status A2B & Area Operasional")
      FleetTextField(
        label = "No. Lambung Unit *",
        value = noLambung,
        onValueChange = { noLambung = it },
        placeholder = "Contoh: EX-012",
        modifier = Modifier.testTag("form_no_lambung"),
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DropdownSelectorField(
          label = "Jenis Unit *",
          selected = jenisUnit,
          options = CommissioningCatalog.jenisUnitList,
          onSelect = { jenisUnit = it },
          modifier = Modifier.weight(1f),
        )
        DropdownSelectorField(
          label = "Kelas Unit *",
          selected = kelasUnit,
          options = CommissioningCatalog.kelasUnitList,
          onSelect = { kelasUnit = it },
          modifier = Modifier.weight(1f),
        )
      }
      FleetTextField(
        label = "Tipe Pekerjaan Unit *",
        value = tipePekerjaan,
        onValueChange = { tipePekerjaan = it },
        placeholder = "Contoh: Loading OB / Grading",
        modifier = Modifier.testTag("form_tipe_pekerjaan"),
      )
      FleetTextField(
        label = "Area Kerja Unit *",
        value = areaKerja,
        onValueChange = { areaKerja = it },
        placeholder = "Contoh: Pit Utara Blok B",
        modifier = Modifier.testTag("form_area_kerja"),
      )
      DropdownSelectorField(
        label = "Status Unit A2B *",
        selected = statusUnitA2B,
        options = CommissioningCatalog.statusA2BList,
        onSelect = {
          statusUnitA2B = it
          if (it == "Unit Baru") tglExpired = ""
        },
      )

      if (statusUnitA2B == "Unit Baru") {
        Surface(
          color = FleetTheme.colors.successContainer,
          shape = RoundedCornerShape(12.dp),
        ) {
          Text(
            text = "Unit Baru aktif: Tanggal Expired tidak diperlukan dan dikosongkan otomatis.",
            style = MaterialTheme.typography.bodySmall,
            color = FleetTheme.colors.onSuccessContainer,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
          )
        }
      } else {
        DatePickerField(
          label = "Tanggal Expired Unit * (Notif H-45 Hr)",
          value = tglExpired,
          onDateSelected = { tglExpired = it },
          onClear = { tglExpired = "" },
        )
      }

      // 2. Kelengkapan Surat KTT & Multi-Foto
      SectionHeader("2. Kelengkapan Surat KTT & Dokumentasi Foto")
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DropdownSelectorField(
          label = "Surat Pre-Comm KTT",
          selected = suratPreCommKTT,
          options = CommissioningCatalog.openCloseList,
          onSelect = { suratPreCommKTT = it },
          modifier = Modifier.weight(1f),
        )
        DropdownSelectorField(
          label = "Surat Radio KTT",
          selected = suratRadioKTT,
          options = CommissioningCatalog.openCloseList,
          onSelect = { suratRadioKTT = it },
          modifier = Modifier.weight(1f),
        )
      }
      DropdownSelectorField(
        label = "Historical Unit",
        selected = historicalUnit,
        options = CommissioningCatalog.openCloseList,
        onSelect = { historicalUnit = it },
      )

      PhotoPickerSection(
        title = "Bukti Commissioning Radio",
        statusValue = statusCommRadio,
        onStatusChange = { statusCommRadio = it },
        photos = fotosRadio,
        onPickPhotos = {
          radioPhotoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          )
        },
        onRemovePhoto = { idx -> fotosRadio.removeAt(idx) },
      )

      PhotoPickerSection(
        title = "Foto Dokumentasi Unit (> 6 Foto)",
        statusValue = statusDokUnit,
        onStatusChange = { statusDokUnit = it },
        photos = fotosUnit,
        onPickPhotos = {
          unitPhotoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
          )
        },
        onRemovePhoto = { idx -> fotosUnit.removeAt(idx) },
      )

      // 3. Jadwal & Status Commissioning
      SectionHeader("3. Jadwal & Status Commissioning")
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DatePickerField(
          label = "Tgl Pre-Comm",
          value = tglPreComm,
          onDateSelected = { tglPreComm = it },
          onClear = { tglPreComm = "" },
          modifier = Modifier.weight(1f),
        )
        DatePickerField(
          label = "Tgl Commissioning",
          value = tglComm,
          onDateSelected = { tglComm = it },
          onClear = { tglComm = "" },
          modifier = Modifier.weight(1f),
        )
      }
      DatePickerField(
        label = "Jadwal Commissioning",
        value = jadwalComm,
        onDateSelected = { jadwalComm = it },
        onClear = { jadwalComm = "" },
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        DropdownSelectorField(
          label = "Status Pendaftaran",
          selected = statusPendaftaran,
          options = CommissioningCatalog.statusPendaftaranList,
          onSelect = { statusPendaftaran = it },
          modifier = Modifier.weight(1f),
        )
        DropdownSelectorField(
          label = "Status Akhir",
          selected = statusCommissioning,
          options = CommissioningCatalog.openCloseList,
          onSelect = { statusCommissioning = it },
          modifier = Modifier.weight(1f),
        )
      }

      // 4. Temuan Pre-Commissioning
      TemuanEditorSection(
        title = "4. Temuan Pre-Commissioning",
        accent = FleetTheme.colors.warning,
        containerColor = FleetTheme.colors.warningContainer.copy(alpha = 0.45f),
        items = temuanPreComm,
        onAdd = { temuanPreComm.add(TemuanItem(nama = "", status = "Open")) },
        onUpdate = { idx, updated -> temuanPreComm[idx] = updated },
        onRemove = { idx -> temuanPreComm.removeAt(idx) },
      )

      // 5. Temuan Commissioning
      TemuanEditorSection(
        title = "5. Temuan Commissioning",
        accent = FleetTheme.colors.goldAccent,
        containerColor = FleetTheme.colors.infoContainer.copy(alpha = 0.45f),
        items = temuanComm,
        onAdd = { temuanComm.add(TemuanItem(nama = "", status = "Open")) },
        onUpdate = { idx, updated -> temuanComm[idx] = updated },
        onRemove = { idx -> temuanComm.removeAt(idx) },
      )

      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f).height(50.dp),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("Batal")
        }
        Button(
          onClick = {
            when {
              noLambung.isBlank() -> validationError = "No. Lambung Unit wajib diisi."
              tipePekerjaan.isBlank() -> validationError = "Tipe Pekerjaan wajib diisi."
              areaKerja.isBlank() -> validationError = "Area Kerja wajib diisi."
              statusUnitA2B == "Unit Lama" && tglExpired.length < 8 ->
                validationError = "Tanggal Expired wajib diisi untuk Unit Lama."
              else -> {
                validationError = null
                onSave(
                  CommissioningUnit(
                    id = initialUnit?.id ?: "",
                    userId = initialUnit?.userId ?: "",
                    noLambung = noLambung.trim(),
                    jenisUnit = jenisUnit,
                    kelasUnit = kelasUnit,
                    tipePekerjaan = tipePekerjaan.trim(),
                    areaKerja = areaKerja.trim(),
                    statusUnitA2B = statusUnitA2B,
                    tglExpired = if (statusUnitA2B == "Unit Baru") "" else tglExpired.trim(),
                    suratPreCommKTT = suratPreCommKTT,
                    suratRadioKTT = suratRadioKTT,
                    historicalUnit = historicalUnit,
                    statusCommRadio = statusCommRadio,
                    statusDokUnit = statusDokUnit,
                    fotosRadio = fotosRadio.toList(),
                    fotosUnit = fotosUnit.toList(),
                    tglPreComm = tglPreComm.trim(),
                    tglComm = tglComm.trim(),
                    jadwalComm = jadwalComm.trim(),
                    statusPendaftaran = statusPendaftaran,
                    statusCommissioning = statusCommissioning,
                    temuanPreComm = temuanPreComm.filter { it.nama.isNotBlank() },
                    temuanComm = temuanComm.filter { it.nama.isNotBlank() },
                    createdAt = initialUnit?.createdAt,
                    updatedAt = initialUnit?.updatedAt,
                  )
                )
              }
            }
          },
          enabled = !isSaving,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1.4f).height(50.dp).testTag("save_unit_button"),
        ) {
          if (isSaving) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              color = MaterialTheme.colorScheme.onPrimary,
              strokeWidth = 2.dp,
            )
            Spacer(modifier = Modifier.width(8.dp))
          }
          Text("Simpan ke Cloud", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun SectionHeader(title: String) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = title.uppercase(),
      style = MaterialTheme.typography.labelMedium,
      color = FleetTheme.colors.goldAccent,
      fontWeight = FontWeight.Bold,
    )
    HorizontalDivider(color = FleetTheme.colors.goldAccent.copy(alpha = 0.25f))
  }
}

@Composable
private fun FleetTextField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  placeholder: String,
  modifier: Modifier = Modifier,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    placeholder = { Text(placeholder) },
    singleLine = true,
    shape = RoundedCornerShape(12.dp),
    colors =
      OutlinedTextFieldDefaults.colors(
        focusedBorderColor = FleetTheme.colors.goldAccent,
        unfocusedBorderColor = FleetTheme.colors.cardBorder,
        focusedContainerColor = FleetTheme.colors.elevatedSurface,
        unfocusedContainerColor = FleetTheme.colors.elevatedSurface,
      ),
    modifier = modifier.fillMaxWidth(),
  )
}

@Composable
private fun DropdownSelectorField(
  label: String,
  selected: String,
  options: List<String>,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  Box(modifier = modifier) {
    OutlinedTextField(
      value = selected,
      onValueChange = {},
      readOnly = true,
      label = { Text(label, maxLines = 1) },
      trailingIcon = {
        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
      },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedBorderColor = FleetTheme.colors.goldAccent,
          unfocusedBorderColor = FleetTheme.colors.cardBorder,
          focusedContainerColor = FleetTheme.colors.elevatedSurface,
          unfocusedContainerColor = FleetTheme.colors.elevatedSurface,
        ),
      modifier = Modifier.fillMaxWidth(),
    )
    Box(
      modifier =
        Modifier.matchParentSize()
          .clickable { expanded = true }
    )
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      options.forEach { option ->
        DropdownMenuItem(
          text = { Text(option) },
          onClick = {
            onSelect(option)
            expanded = false
          },
        )
      }
    }
  }
}

@Composable
private fun DatePickerField(
  label: String,
  value: String,
  onDateSelected: (String) -> Unit,
  onClear: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val openPicker = {
    val cal = Calendar.getInstance()
    DatePickerDialog(
      context,
      { _, y, m, d ->
        onDateSelected(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d))
      },
      cal.get(Calendar.YEAR),
      cal.get(Calendar.MONTH),
      cal.get(Calendar.DAY_OF_MONTH),
    ).show()
  }

  Box(modifier = modifier) {
    OutlinedTextField(
      value = value,
      onValueChange = {},
      readOnly = true,
      label = { Text(label, maxLines = 1) },
      placeholder = { Text("YYYY-MM-DD") },
      trailingIcon = {
        if (value.isNotEmpty()) {
          IconButton(onClick = onClear) {
            Icon(Icons.Rounded.Close, contentDescription = "Hapus tanggal")
          }
        } else {
          Icon(
            Icons.Rounded.CalendarToday,
            contentDescription = "Pilih tanggal",
            tint = FleetTheme.colors.goldAccent,
          )
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedBorderColor = FleetTheme.colors.goldAccent,
          unfocusedBorderColor = FleetTheme.colors.cardBorder,
          focusedContainerColor = FleetTheme.colors.elevatedSurface,
          unfocusedContainerColor = FleetTheme.colors.elevatedSurface,
        ),
      modifier = Modifier.fillMaxWidth(),
    )
    Box(
      modifier =
        Modifier.matchParentSize()
          .padding(end = 48.dp)
          .clickable { openPicker() }
    )
  }
}

@Composable
private fun PhotoPickerSection(
  title: String,
  statusValue: String,
  onStatusChange: (String) -> Unit,
  photos: List<String>,
  onPickPhotos: () -> Unit,
  onRemovePhoto: (Int) -> Unit,
) {
  Surface(
    color = FleetTheme.colors.elevatedSurface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, FleetTheme.colors.cardBorder),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
        DropdownSelectorField(
          label = "Status",
          selected = statusValue,
          options = CommissioningCatalog.openCloseList,
          onSelect = onStatusChange,
          modifier = Modifier.width(120.dp),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = onPickPhotos,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            Icons.Rounded.AddPhotoAlternate,
            contentDescription = null,
            tint = FleetTheme.colors.tealAccent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Pilih Multi-Foto")
        }
        Text(
          text = "${photos.size} foto dipilih",
          style = MaterialTheme.typography.labelSmall,
          color = FleetTheme.colors.tealAccent,
        )
      }

      if (photos.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          photos.chunked(3).forEachIndexed { rowIdx, rowPhotos ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              rowPhotos.forEachIndexed { colIdx, uri ->
                val actualIdx = rowIdx * 3 + colIdx
                Box(
                  modifier =
                    Modifier.weight(1f)
                      .aspectRatio(1f)
                      .clip(RoundedCornerShape(10.dp))
                      .background(MaterialTheme.colorScheme.surface)
                ) {
                  AsyncImage(
                    model = uri,
                    contentDescription = "Foto dokumentasi ${actualIdx + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                  )
                  Surface(
                    onClick = { onRemovePhoto(actualIdx) },
                    color = FleetTheme.colors.danger,
                    shape = CircleShape,
                    modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(24.dp),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Hapus foto",
                        tint = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.size(14.dp),
                      )
                    }
                  }
                }
              }
              repeat(3 - rowPhotos.size) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TemuanEditorSection(
  title: String,
  accent: androidx.compose.ui.graphics.Color,
  containerColor: androidx.compose.ui.graphics.Color,
  items: List<TemuanItem>,
  onAdd: () -> Unit,
  onUpdate: (Int, TemuanItem) -> Unit,
  onRemove: (Int) -> Unit,
) {
  Surface(
    color = containerColor,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = accent,
          modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onAdd) {
          Icon(Icons.Rounded.Add, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Tambah", color = accent)
        }
      }

      if (items.isEmpty()) {
        Text(
          text = "Belum ada temuan ditambahkan.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        items.forEachIndexed { idx, item ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = item.nama,
              onValueChange = { onUpdate(idx, item.copy(nama = it)) },
              placeholder = { Text("Deskripsi temuan...") },
              singleLine = true,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f),
            )
            DropdownSelectorField(
              label = "Status",
              selected = item.status,
              options = CommissioningCatalog.openCloseList,
              onSelect = { onUpdate(idx, item.copy(status = it)) },
              modifier = Modifier.width(104.dp),
            )
            IconButton(
              onClick = { onRemove(idx) },
              modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
              Icon(
                Icons.Rounded.DeleteOutline,
                contentDescription = "Hapus temuan",
                tint = FleetTheme.colors.danger,
              )
            }
          }
        }
      }
    }
  }
}
