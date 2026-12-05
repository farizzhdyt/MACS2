package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CommissioningCatalog
import com.example.data.model.CommissioningUnit
import com.example.export.ExportFormat
import com.example.ui.theme.FleetTheme
import com.example.ui.viewmodel.DashboardKpi
import com.example.ui.viewmodel.FilterState

@Composable
fun KpiGridSection(
  kpi: DashboardKpi,
  isWide: Boolean,
) {
  val items =
    listOf(
      KpiCardModel(
        title = "Total Unit",
        value = kpi.total.toString(),
        icon = Icons.Rounded.Agriculture,
        accent = FleetTheme.colors.tealAccent,
        accentContainer = FleetTheme.colors.infoContainer,
      ),
      KpiCardModel(
        title = "Selesai (Close)",
        value = kpi.closeCount.toString(),
        icon = Icons.Rounded.CheckCircle,
        accent = FleetTheme.colors.limeDark,
        accentContainer = FleetTheme.colors.successContainer,
      ),
      KpiCardModel(
        title = "Dalam Proses (Open)",
        value = kpi.openCount.toString(),
        icon = Icons.Rounded.Schedule,
        accent = FleetTheme.colors.warning,
        accentContainer = FleetTheme.colors.warningContainer,
      ),
      KpiCardModel(
        title = "Expired ≤ 45 Hr",
        value = kpi.expiredWarningCount.toString(),
        icon = Icons.Rounded.WarningAmber,
        accent = FleetTheme.colors.danger,
        accentContainer = FleetTheme.colors.dangerContainer,
      ),
    )

  if (isWide) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items.forEach { item ->
        KpiCard(model = item, modifier = Modifier.weight(1f))
      }
    }
  } else {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        KpiCard(model = items[0], modifier = Modifier.weight(1f))
        KpiCard(model = items[1], modifier = Modifier.weight(1f))
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        KpiCard(model = items[2], modifier = Modifier.weight(1f))
        KpiCard(model = items[3], modifier = Modifier.weight(1f))
      }
    }
  }
}

private data class KpiCardModel(
  val title: String,
  val value: String,
  val icon: ImageVector,
  val accent: Color,
  val accentContainer: Color,
)

@Composable
private fun KpiCard(
  model: KpiCardModel,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, FleetTheme.colors.cardBorder),
    shadowElevation = 1.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
          text = model.title,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = model.value,
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = model.accent,
        )
      }
      Surface(
        color = model.accentContainer,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.size(38.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = model.icon,
            contentDescription = model.title,
            tint = model.accent,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
fun FilterAndExportCard(
  filter: FilterState,
  onAddUnit: () -> Unit,
  onQueryChange: (String) -> Unit,
  onJenisSelected: (String) -> Unit,
  onA2BSelected: (String) -> Unit,
  onStatusSelected: (String) -> Unit,
  onMonthChange: (String) -> Unit,
  onClearFilters: () -> Unit,
  onExportMonthly: (ExportFormat) -> Unit,
) {
  var showJenisMenu by remember { mutableStateOf(false) }
  var showA2BMenu by remember { mutableStateOf(false) }
  var showStatusMenu by remember { mutableStateOf(false) }
  var showMonthDialog by remember { mutableStateOf(false) }

  if (showMonthDialog) {
    MonthInputDialog(
      currentMonth = filter.reportMonth,
      onDismiss = { showMonthDialog = false },
      onConfirm = {
        onMonthChange(it)
        showMonthDialog = false
      },
    )
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, FleetTheme.colors.cardBorder),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Top Ada-Uji style toolbar: Lime "+ Tambah" + Teal-underlined search bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Button(
          onClick = onAddUnit,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = FleetTheme.colors.limePrimary,
              contentColor = Color.White,
            ),
          shape = RoundedCornerShape(8.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier.height(46.dp).testTag("toolbar_add_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Tambah", fontWeight = FontWeight.Bold)
        }

        TextField(
          value = filter.query,
          onValueChange = onQueryChange,
          placeholder = {
            Text(
              "Cari Call Sign / No. Lambung / Area...",
              style = MaterialTheme.typography.bodySmall,
            )
          },
          leadingIcon = {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "Cari",
              tint = FleetTheme.colors.tealAccent,
            )
          },
          trailingIcon = {
            if (filter.query.isNotEmpty()) {
              IconButton(onClick = { onQueryChange("") }) {
                Icon(Icons.Rounded.Close, contentDescription = "Bersihkan pencarian")
              }
            }
          },
          singleLine = true,
          colors =
            TextFieldDefaults.colors(
              focusedContainerColor = Color.Transparent,
              unfocusedContainerColor = Color.Transparent,
              focusedIndicatorColor = FleetTheme.colors.tealAccent,
              unfocusedIndicatorColor = FleetTheme.colors.tealAccent.copy(alpha = 0.5f),
            ),
          modifier = Modifier.weight(1f).testTag("search_unit_input"),
        )
      }

      // Filter Chips (matching clean Ada-Uji dropdown filters)
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box {
          FilterChip(
            selected = filter.jenisUnit.isNotEmpty(),
            onClick = { showJenisMenu = true },
            label = { Text(filter.jenisUnit.ifEmpty { "Pilih Jenis Unit" }) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = FleetTheme.colors.infoContainer,
                selectedLabelColor = FleetTheme.colors.tealAccent,
              ),
          )
          DropdownMenu(expanded = showJenisMenu, onDismissRequest = { showJenisMenu = false }) {
            DropdownMenuItem(
              text = { Text("Semua Jenis Unit") },
              onClick = {
                onJenisSelected("")
                showJenisMenu = false
              },
            )
            CommissioningCatalog.jenisUnitList.forEach { jenis ->
              DropdownMenuItem(
                text = { Text(jenis) },
                onClick = {
                  onJenisSelected(jenis)
                  showJenisMenu = false
                },
              )
            }
          }
        }

        Box {
          FilterChip(
            selected = filter.statusA2B.isNotEmpty(),
            onClick = { showA2BMenu = true },
            label = { Text(filter.statusA2B.ifEmpty { "Status A2B" }) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = FleetTheme.colors.infoContainer,
                selectedLabelColor = FleetTheme.colors.tealAccent,
              ),
          )
          DropdownMenu(expanded = showA2BMenu, onDismissRequest = { showA2BMenu = false }) {
            DropdownMenuItem(
              text = { Text("Semua Status A2B") },
              onClick = {
                onA2BSelected("")
                showA2BMenu = false
              },
            )
            CommissioningCatalog.statusA2BList.forEach { st ->
              DropdownMenuItem(
                text = { Text(st) },
                onClick = {
                  onA2BSelected(st)
                  showA2BMenu = false
                },
              )
            }
          }
        }

        Box {
          FilterChip(
            selected = filter.statusCommissioning.isNotEmpty(),
            onClick = { showStatusMenu = true },
            label = {
              Text(
                when (filter.statusCommissioning) {
                  "Close" -> "SELESAI (Close)"
                  "Open" -> "DALAM PROSES (Open)"
                  else -> "Pilih Status"
                }
              )
            },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = FleetTheme.colors.successContainer,
                selectedLabelColor = FleetTheme.colors.onSuccessContainer,
              ),
          )
          DropdownMenu(expanded = showStatusMenu, onDismissRequest = { showStatusMenu = false }) {
            DropdownMenuItem(
              text = { Text("Semua Status") },
              onClick = {
                onStatusSelected("")
                showStatusMenu = false
              },
            )
            DropdownMenuItem(
              text = { Text("SELESAI (Close)") },
              onClick = {
                onStatusSelected("Close")
                showStatusMenu = false
              },
            )
            DropdownMenuItem(
              text = { Text("DALAM PROSES (Open)") },
              onClick = {
                onStatusSelected("Open")
                showStatusMenu = false
              },
            )
          }
        }

        if (
          filter.query.isNotEmpty() ||
            filter.jenisUnit.isNotEmpty() ||
            filter.statusA2B.isNotEmpty() ||
            filter.statusCommissioning.isNotEmpty()
        ) {
          FilterChip(
            selected = false,
            onClick = onClearFilters,
            label = { Text("Reset") },
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Monthly Report Export Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = { showMonthDialog = true },
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, FleetTheme.colors.tealAccent.copy(alpha = 0.5f)),
          modifier = Modifier.minimumInteractiveComponentSize(),
        ) {
          Icon(
            imageVector = Icons.Rounded.CalendarMonth,
            contentDescription = "Pilih Bulan Laporan",
            tint = FleetTheme.colors.tealAccent,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = filter.reportMonth,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = { onExportMonthly(ExportFormat.PDF) },
            shape = RoundedCornerShape(8.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = FleetTheme.colors.tealAccent,
                contentColor = Color.White,
              ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("export_monthly_pdf_button"),
          ) {
            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("PDF", style = MaterialTheme.typography.labelLarge)
          }

          Button(
            onClick = { onExportMonthly(ExportFormat.PNG) },
            shape = RoundedCornerShape(8.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = FleetTheme.colors.limePrimary,
                contentColor = Color.White,
              ),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("export_monthly_png_button"),
          ) {
            Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("PNG", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
fun CommissioningUnitCard(
  unit: CommissioningUnit,
  onEdit: () -> Unit,
  onExport: (ExportFormat) -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isClose = unit.isClose
  val badgeColor = if (isClose) FleetTheme.colors.limeDark else FleetTheme.colors.limePrimary
  val statusText = if (isClose) "SELESAI" else "DALAM PROSES"

  val expDays = unit.daysUntilExpired()
  val openPreCount = unit.temuanPreComm.count { it.status != "Close" }
  val openCommCount = unit.temuanComm.count { it.status != "Close" }

  Surface(
    modifier = modifier.testTag("unit_card_${unit.noLambung}"),
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(14.dp),
    border = BorderStroke(1.dp, FleetTheme.colors.cardBorder),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Ada-Uji inspired row header: [Eye button] + Call Sign + Status Pill
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          onClick = onEdit,
          color = FleetTheme.colors.elevatedSurface,
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, FleetTheme.colors.cardBorder),
          modifier = Modifier.size(44.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Outlined.Visibility,
              contentDescription = "Lihat & Edit ${unit.noLambung}",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = unit.noLambung,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = FleetTheme.colors.limeDark,
          )
          Text(
            text = "${unit.jenisUnit} • ${unit.kelasUnit}  |  ${unit.areaKerja}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Surface(
          color = badgeColor,
          shape = RoundedCornerShape(6.dp),
        ) {
          Text(
            text = statusText,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Compact Clean Data Grid
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MetaPair(
          label = "Tipe Pekerjaan",
          value = unit.tipePekerjaan,
          modifier = Modifier.weight(1f),
        )
        MetaPair(
          label = "Status A2B / Expired",
          value =
            when {
              unit.isUnitBaru -> "Unit Baru"
              expDays == null -> unit.tglExpired.ifBlank { "-" }
              expDays < 0 -> "Exp (${-expDays} hr lalu)"
              expDays <= 45 -> "H-$expDays (${unit.tglExpired})"
              else -> unit.tglExpired
            },
          valueColor =
            when {
              unit.isUnitBaru -> FleetTheme.colors.tealAccent
              expDays != null && expDays < 0 -> FleetTheme.colors.danger
              expDays != null && expDays <= 45 -> FleetTheme.colors.warning
              else -> MaterialTheme.colorScheme.onSurface
            },
          modifier = Modifier.weight(1f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MetaPair(
          label = "Jadwal / Tgl Comm",
          value = "${unit.jadwalComm.ifBlank { "-" }} / ${unit.tglComm.ifBlank { "-" }}",
          modifier = Modifier.weight(1f),
        )
        MetaPair(
          label = "Pendaftaran",
          value = unit.statusPendaftaran,
          modifier = Modifier.weight(1f),
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        FindingPill(
          title = "Pre: $openPreCount Open/${unit.temuanPreComm.size}",
          hasOpen = openPreCount > 0,
        )
        FindingPill(
          title = "Comm: $openCommCount Open/${unit.temuanComm.size}",
          hasOpen = openCommCount > 0,
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.PhotoLibrary,
            contentDescription = null,
            tint = FleetTheme.colors.tealAccent,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "${unit.fotosRadio.size + unit.fotosUnit.size}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      // Action Icons Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "KTT: ${unit.suratPreCommKTT}/${unit.suratRadioKTT}",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.weight(1f),
        )

        IconButton(
          onClick = onEdit,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("edit_unit_${unit.noLambung}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = "Edit ${unit.noLambung}",
            tint = FleetTheme.colors.tealAccent,
          )
        }
        IconButton(
          onClick = { onExport(ExportFormat.PDF) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("pdf_unit_${unit.noLambung}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.PictureAsPdf,
            contentDescription = "Unduh PDF ${unit.noLambung}",
            tint = FleetTheme.colors.limeDark,
          )
        }
        IconButton(
          onClick = { onExport(ExportFormat.PNG) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("png_unit_${unit.noLambung}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Image,
            contentDescription = "Unduh PNG ${unit.noLambung}",
            tint = FleetTheme.colors.tealAccent,
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("delete_unit_${unit.noLambung}"),
        ) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = "Hapus ${unit.noLambung}",
            tint = FleetTheme.colors.danger,
          )
        }
      }
    }
  }
}

@Composable
private fun MetaPair(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
  valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall,
      fontWeight = FontWeight.SemiBold,
      color = valueColor,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun FindingPill(title: String, hasOpen: Boolean) {
  val bg =
    if (hasOpen) FleetTheme.colors.warningContainer else FleetTheme.colors.successContainer
  val fg =
    if (hasOpen) FleetTheme.colors.onWarningContainer else FleetTheme.colors.onSuccessContainer
  Surface(
    color = bg,
    shape = RoundedCornerShape(6.dp),
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun MonthInputDialog(
  currentMonth: String,
  onDismiss: () -> Unit,
  onConfirm: (String) -> Unit,
) {
  var value by remember(currentMonth) { mutableStateOf(currentMonth) }
  androidx.compose.material3.AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Pilih Periode Laporan") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Masukkan bulan dengan format YYYY-MM (contoh: 2026-12):",
          style = MaterialTheme.typography.bodySmall,
        )
        androidx.compose.material3.OutlinedTextField(
          value = value,
          onValueChange = { value = it.take(7) },
          singleLine = true,
          placeholder = { Text("2026-12") },
        )
      }
    },
    confirmButton = {
      androidx.compose.material3.TextButton(
        onClick = {
          if (Regex("""^\d{4}-\d{2}$""").matches(value.trim())) {
            onConfirm(value.trim())
          }
        }
      ) { Text("Terapkan") }
    },
    dismissButton = {
      androidx.compose.material3.TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}
