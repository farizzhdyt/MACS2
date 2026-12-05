package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.CommissioningUnit
import com.example.export.ExportFormat
import com.example.export.ReportExporter
import com.example.ui.components.ClusterColumnChartCard
import com.example.ui.components.CommissioningUnitCard
import com.example.ui.components.FilterAndExportCard
import com.example.ui.components.KpiGridSection
import com.example.ui.components.MonthlyTrendChartCard
import com.example.ui.components.UnitFormSheet
import com.example.ui.theme.FleetTheme
import com.example.ui.viewmodel.CommissioningViewModel
import com.example.ui.viewmodel.DashboardSnapshot
import com.example.ui.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
  viewModel: CommissioningViewModel,
  userName: String,
  userPhotoUrl: String?,
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  onSignOut: () -> Unit,
) {
  val context = LocalContext.current
  val uiState by viewModel.dashboardState.collectAsStateWithLifecycle()
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  var selectedSection by remember { mutableIntStateOf(0) } // 0 = Daftar Unit, 1 = Analitik
  var showFormSheet by remember { mutableStateOf(false) }
  var editingUnit by remember { mutableStateOf<CommissioningUnit?>(null) }
  var pendingDeleteUnit by remember { mutableStateOf<CommissioningUnit?>(null) }

  LaunchedEffect(viewModel) {
    viewModel.events.collect { msg -> snackbarHostState.showSnackbar(msg) }
  }

  if (showFormSheet) {
    UnitFormSheet(
      initialUnit = editingUnit,
      isSaving = isSaving,
      onDismiss = {
        showFormSheet = false
        editingUnit = null
      },
      onSave = { unit ->
        viewModel.saveUnit(unit) {
          showFormSheet = false
          editingUnit = null
        }
      },
    )
  }

  pendingDeleteUnit?.let { target ->
    AlertDialog(
      onDismissRequest = { pendingDeleteUnit = null },
      title = { Text("Hapus Data Unit?") },
      text = {
        Text(
          "Hapus permanen unit ${target.noLambung} (${target.jenisUnit}) beserta seluruh catatan temuannya?"
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            viewModel.deleteUnit(target)
            pendingDeleteUnit = null
          }
        ) {
          Text("Hapus", color = FleetTheme.colors.danger)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingDeleteUnit = null }) { Text("Batal") }
      },
    )
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    topBar = {
      TopAppBar(
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
        navigationIcon = {
          IconButton(
            onClick = { selectedSection = 0 },
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Icon(
              imageVector = Icons.Outlined.Home,
              contentDescription = "Beranda",
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        },
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              color = FleetTheme.colors.limePrimary,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.size(30.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.PrecisionManufacturing,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
            Text(
              text = "Monitoring Commissioning Under SIS",
              style = MaterialTheme.typography.titleMedium,
              fontSize = 14.sp,
              lineHeight = 17.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        },
        actions = {
          IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("theme_toggle_button"),
          ) {
            Icon(
              imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
              contentDescription = "Ubah tema tampilan",
              tint = FleetTheme.colors.tealAccent,
            )
          }
          IconButton(
            onClick = onSignOut,
            modifier = Modifier.minimumInteractiveComponentSize().testTag("sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = "Keluar akun",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
      )
    },
    floatingActionButton = {
      ExtendedFloatingActionButton(
        onClick = {
          editingUnit = null
          showFormSheet = true
        },
        containerColor = FleetTheme.colors.limePrimary,
        contentColor = Color.White,
        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
        text = { Text("Tambah Unit", fontWeight = FontWeight.Bold) },
        modifier = Modifier.testTag("add_unit_fab"),
      )
    },
  ) { innerPadding ->
    BoxWithConstraints(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      val isWide = maxWidth >= 680.dp

      when (val state = uiState) {
        is UiState.Loading -> {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              CircularProgressIndicator(color = FleetTheme.colors.limePrimary)
              Text(
                text = "Menyinkronkan data unit...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        is UiState.Error -> {
          Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
          ) {
            Surface(
              color = FleetTheme.colors.dangerContainer,
              shape = RoundedCornerShape(16.dp),
              border = BorderStroke(1.dp, FleetTheme.colors.danger.copy(alpha = 0.45f)),
            ) {
              Text(
                text = state.message,
                style = MaterialTheme.typography.bodyMedium,
                color = FleetTheme.colors.onDangerContainer,
                modifier = Modifier.padding(20.dp),
              )
            }
          }
        }
        is UiState.Success -> {
          DashboardContent(
            snapshot = state.data,
            userName = userName,
            userPhotoUrl = userPhotoUrl,
            selectedSection = selectedSection,
            onSelectSection = { selectedSection = it },
            isWide = isWide,
            viewModel = viewModel,
            onAddUnit = {
              editingUnit = null
              showFormSheet = true
            },
            onEditUnit = { unit ->
              editingUnit = unit
              showFormSheet = true
            },
            onDeleteUnit = { unit -> pendingDeleteUnit = unit },
            onExportMonthly = { format ->
              ReportExporter.exportMonthlyReport(
                context = context,
                units = state.data.allUnits,
                yearMonth = state.data.filter.reportMonth,
                format = format,
              )
                .onSuccess { file ->
                  ReportExporter.shareReportFile(context, file, format)
                  viewModel.emitMessage("Laporan bulanan ${file.name} siap dibagikan.")
                }
                .onFailure { err ->
                  viewModel.emitMessage(err.localizedMessage ?: "Gagal mengekspor laporan.")
                }
            },
            onExportSingle = { unit, format ->
              ReportExporter.exportSingleUnitReport(
                context = context,
                unit = unit,
                format = format,
              )
                .onSuccess { file ->
                  ReportExporter.shareReportFile(context, file, format)
                  viewModel.emitMessage("Laporan unit ${unit.noLambung} siap dibagikan.")
                }
                .onFailure { err ->
                  viewModel.emitMessage(err.localizedMessage ?: "Gagal mengekspor unit.")
                }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun DashboardContent(
  snapshot: DashboardSnapshot,
  userName: String,
  userPhotoUrl: String?,
  selectedSection: Int,
  onSelectSection: (Int) -> Unit,
  isWide: Boolean,
  viewModel: CommissioningViewModel,
  onAddUnit: () -> Unit,
  onEditUnit: (CommissioningUnit) -> Unit,
  onDeleteUnit: (CommissioningUnit) -> Unit,
  onExportMonthly: (ExportFormat) -> Unit,
  onExportSingle: (CommissioningUnit, ExportFormat) -> Unit,
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize().widthIn(max = 1040.dp),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // 1. Adago Portal Header Card ("Semangat Pagi" + User Profile + Quick Menu)
    item {
      AdagoPortalBannerCard(
        userName = userName,
        userPhotoUrl = userPhotoUrl,
        totalUnits = snapshot.kpi.total,
        selectedSection = selectedSection,
        onSelectSection = onSelectSection,
        onExportMonthlyPdf = { onExportMonthly(ExportFormat.PDF) },
      )
    }

    // 2. Ada-Uji Section Title + Two-Tone Accent Line & Dot + Lime-Green Bar
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "Commissioning Unit",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
          )
          // Two-tone green underline + dot (from image_f0ca308d.png)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Box(
              modifier =
                Modifier.width(34.dp)
                  .height(3.dp)
                  .clip(RoundedCornerShape(99.dp))
                  .background(FleetTheme.colors.limePrimary)
            )
            Box(
              modifier =
                Modifier.size(4.dp)
                  .clip(CircleShape)
                  .background(FleetTheme.colors.tealAccent)
            )
          }
        }

        // Signature Full-Width Lime-Green Action/Tab Bar (from image_f0ca308d.png)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          LimeTabButton(
            label = "Monitoring & Pengajuan Unit",
            selected = selectedSection == 0,
            onClick = { onSelectSection(0) },
            modifier = Modifier.weight(1.4f),
          )
          LimeTabButton(
            label = "Analitik Grafik",
            selected = selectedSection == 1,
            onClick = { onSelectSection(1) },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // 3. KPI Summary Tiles
    item {
      KpiGridSection(kpi = snapshot.kpi, isWide = isWide)
    }

    // 4. Section Content
    if (selectedSection == 1) {
      item {
        if (isWide) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            ClusterColumnChartCard(bars = snapshot.clusterBars, modifier = Modifier.weight(1f))
            MonthlyTrendChartCard(points = snapshot.trendPoints, modifier = Modifier.weight(1f))
          }
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            ClusterColumnChartCard(bars = snapshot.clusterBars, modifier = Modifier.fillMaxWidth())
            MonthlyTrendChartCard(points = snapshot.trendPoints, modifier = Modifier.fillMaxWidth())
          }
        }
      }
    }

    // Always show Filter & Unit list on primary view, and also keep charts accessible seamlessly
    if (selectedSection == 0) {
      item {
        FilterAndExportCard(
          filter = snapshot.filter,
          onAddUnit = onAddUnit,
          onQueryChange = viewModel::updateQuery,
          onJenisSelected = viewModel::updateJenisFilter,
          onA2BSelected = viewModel::updateA2BFilter,
          onStatusSelected = viewModel::updateStatusFilter,
          onMonthChange = viewModel::updateReportMonth,
          onClearFilters = viewModel::clearFilters,
          onExportMonthly = onExportMonthly,
        )
      }

      if (snapshot.filteredUnits.isEmpty()) {
        item {
          EmptyFleetStateCard(
            hasAnyUnits = snapshot.allUnits.isNotEmpty(),
            onAddUnit = onAddUnit,
            onResetFilters = viewModel::clearFilters,
          )
        }
      } else if (isWide) {
        items(snapshot.filteredUnits.chunked(2)) { pair ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            CommissioningUnitCard(
              unit = pair[0],
              onEdit = { onEditUnit(pair[0]) },
              onExport = { fmt -> onExportSingle(pair[0], fmt) },
              onDelete = { onDeleteUnit(pair[0]) },
              modifier = Modifier.weight(1f),
            )
            if (pair.size > 1) {
              CommissioningUnitCard(
                unit = pair[1],
                onEdit = { onEditUnit(pair[1]) },
                onExport = { fmt -> onExportSingle(pair[1], fmt) },
                onDelete = { onDeleteUnit(pair[1]) },
                modifier = Modifier.weight(1f),
              )
            } else {
              Spacer(modifier = Modifier.weight(1f))
            }
          }
        }
      } else {
        items(snapshot.filteredUnits, key = { it.id }) { unit ->
          CommissioningUnitCard(
            unit = unit,
            onEdit = { onEditUnit(unit) },
            onExport = { fmt -> onExportSingle(unit, fmt) },
            onDelete = { onDeleteUnit(unit) },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
private fun AdagoPortalBannerCard(
  userName: String,
  userPhotoUrl: String?,
  totalUnits: Int,
  selectedSection: Int,
  onSelectSection: (Int) -> Unit,
  onExportMonthlyPdf: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    shadowElevation = 3.dp,
    border = BorderStroke(1.dp, FleetTheme.colors.portalTopDark.copy(alpha = 0.35f)),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Dark Teal Header Strip (from image_ac50525b.png)
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(FleetTheme.colors.portalTopDark)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Semangat Pagi",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = Color.White,
        )
        Text(
          text = "Under SIS • Cloud Synced",
          style = MaterialTheme.typography.labelMedium,
          color = Color.White.copy(alpha = 0.9f),
        )
      }

      // Emerald Teal Body (from image_ac50525b.png)
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .background(
              Brush.linearGradient(
                colors =
                  listOf(
                    FleetTheme.colors.portalGradientStart,
                    FleetTheme.colors.portalGradientEnd,
                  )
              )
            )
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          // User Avatar
          Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.2f),
            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
            modifier = Modifier.size(48.dp),
          ) {
            if (!userPhotoUrl.isNullOrBlank()) {
              AsyncImage(
                model = userPhotoUrl,
                contentDescription = "Foto Profil $userName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().clip(CircleShape),
              )
            } else {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = userName.take(1).uppercase(),
                  style = MaterialTheme.typography.titleLarge,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Text(
                text = userName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Terverifikasi",
                tint = FleetTheme.colors.limePrimary,
                modifier = Modifier.size(16.dp),
              )
            }
            Text(
              text = "MONITORING COMMISSIONING • $totalUnits UNIT",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.85f),
            )
          }
        }

        // Quick Shortcut Tiles ("Akses Umum" style from image_ac50525b.png)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PortalQuickTile(
            icon = Icons.Rounded.FactCheck,
            label = "COMMISSIONING",
            active = selectedSection == 0,
            onClick = { onSelectSection(0) },
            modifier = Modifier.weight(1f),
          )
          PortalQuickTile(
            icon = Icons.Rounded.Analytics,
            label = "ANALITIK",
            active = selectedSection == 1,
            onClick = { onSelectSection(1) },
            modifier = Modifier.weight(1f),
          )
          PortalQuickTile(
            icon = Icons.Rounded.Assessment,
            label = "UNDUH PDF",
            active = false,
            onClick = onExportMonthlyPdf,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

@Composable
private fun PortalQuickTile(
  icon: ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .clip(RoundedCornerShape(12.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Surface(
      color = if (active) FleetTheme.colors.limePrimary else Color.White.copy(alpha = 0.2f),
      shape = RoundedCornerShape(14.dp),
      border =
        BorderStroke(
          1.dp,
          if (active) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.25f),
        ),
      modifier = Modifier.size(46.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
      }
    }
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontSize = 10.sp,
      fontWeight = FontWeight.SemiBold,
      color = Color.White,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun LimeTabButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    shape = RoundedCornerShape(8.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor =
          if (selected) FleetTheme.colors.limePrimary
          else MaterialTheme.colorScheme.surface,
        contentColor =
          if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
      ),
    border =
      if (selected) null
      else BorderStroke(1.dp, FleetTheme.colors.cardBorder),
    modifier = modifier.height(44.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun EmptyFleetStateCard(
  hasAnyUnits: Boolean,
  onAddUnit: () -> Unit,
  onResetFilters: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, FleetTheme.colors.cardBorder),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier = Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(12.dp))
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_fleet_hero),
          contentDescription = "Ilustrasi armada alat berat",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Transparent, MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                )
              )
        )
      }
      Text(
        text =
          if (hasAnyUnits) "Tidak Ada Unit yang Cocok"
          else "Belum Ada Data Unit Commissioning",
        style = MaterialTheme.typography.titleMedium,
      )
      Text(
        text =
          if (hasAnyUnits) "Coba ubah kata kunci pencarian atau reset filter aktif."
          else "Klik tombol + Tambah untuk mencatat unit alat berat, kelengkapan KTT, dan temuan.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Button(
        onClick = if (hasAnyUnits) onResetFilters else onAddUnit,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = FleetTheme.colors.limePrimary,
            contentColor = Color.White,
          ),
        shape = RoundedCornerShape(10.dp),
      ) {
        Text(
          text = if (hasAnyUnits) "Reset Filter" else "+ Tambah Unit Pertama",
          fontWeight = FontWeight.Bold,
        )
      }
    }
  }
}
