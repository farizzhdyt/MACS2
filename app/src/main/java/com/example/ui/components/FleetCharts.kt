package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FleetTheme
import com.example.ui.viewmodel.JenisChartBar
import com.example.ui.viewmodel.MonthlyTrendPoint
import kotlin.math.max

@Composable
fun ClusterColumnChartCard(
  bars: List<JenisChartBar>,
  modifier: Modifier = Modifier,
) {
  val successColor = FleetTheme.colors.limePrimary
  val warningColor = FleetTheme.colors.warning
  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
  val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

  Surface(
    modifier = modifier,
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, FleetTheme.colors.cardBorder),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Status per Jenis Unit",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Perbandingan Selesai (Close) vs Proses (Open)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          color = FleetTheme.colors.successContainer,
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = "Cluster Bar",
            style = MaterialTheme.typography.labelMedium,
            color = FleetTheme.colors.onSuccessContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendDot(color = successColor, label = "Selesai (Close)")
        LegendDot(color = warningColor, label = "Proses (Open)")
      }

      val maxVal = max(1, bars.maxOfOrNull { max(it.closeCount, it.openCount) } ?: 1)

      Box(modifier = Modifier.fillMaxWidth().height(164.dp)) {
        Canvas(modifier = Modifier.fillMaxSize().padding(top = 8.dp, bottom = 24.dp)) {
          val w = size.width
          val h = size.height
          for (i in 0..3) {
            val y = h - (h * i / 3)
            drawLine(
              color = gridColor,
              start = Offset(0f, y),
              end = Offset(w, y),
              strokeWidth = 1.dp.toPx(),
            )
          }

          val groupCount = bars.size.coerceAtLeast(1)
          val groupWidth = w / groupCount
          val barWidth = (groupWidth * 0.24f).coerceIn(10.dp.toPx(), 24.dp.toPx())
          val gap = 4.dp.toPx()

          bars.forEachIndexed { index, bar ->
            val centerX = groupWidth * index + groupWidth / 2f
            val closeHeight = (bar.closeCount.toFloat() / maxVal) * (h - 8.dp.toPx())
            val openHeight = (bar.openCount.toFloat() / maxVal) * (h - 8.dp.toPx())

            if (closeHeight > 0f) {
              drawRoundRect(
                color = successColor,
                topLeft = Offset(centerX - barWidth - gap / 2f, h - closeHeight),
                size = Size(barWidth, closeHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
              )
            } else {
              drawRoundRect(
                color = successColor.copy(alpha = 0.22f),
                topLeft = Offset(centerX - barWidth - gap / 2f, h - 4.dp.toPx()),
                size = Size(barWidth, 4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
              )
            }

            if (openHeight > 0f) {
              drawRoundRect(
                color = warningColor,
                topLeft = Offset(centerX + gap / 2f, h - openHeight),
                size = Size(barWidth, openHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
              )
            } else {
              drawRoundRect(
                color = warningColor.copy(alpha = 0.22f),
                topLeft = Offset(centerX + gap / 2f, h - 4.dp.toPx()),
                size = Size(barWidth, 4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          bars.forEach { bar ->
            Column(
              modifier = Modifier.weight(1f),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = bar.jenis.take(8),
                style = MaterialTheme.typography.labelSmall,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        bars.forEach { bar ->
          Text(
            text = "${bar.closeCount}/${bar.openCount}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
fun MonthlyTrendChartCard(
  points: List<MonthlyTrendPoint>,
  modifier: Modifier = Modifier,
) {
  val totalColor = FleetTheme.colors.tealAccent
  val closeColor = FleetTheme.colors.limePrimary
  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)

  Surface(
    modifier = modifier,
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, FleetTheme.colors.cardBorder),
    shadowElevation = 1.dp,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Tren Commissioning Bulanan",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "Perkembangan unit terjadwal & selesai",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          color = FleetTheme.colors.infoContainer,
          shape = RoundedCornerShape(999.dp),
        ) {
          Text(
            text = "Trend Line",
            style = MaterialTheme.typography.labelMedium,
            color = FleetTheme.colors.tealAccent,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        LegendDot(color = totalColor, label = "Total Dijadwalkan")
        LegendDot(color = closeColor, label = "Selesai (Close)")
      }

      if (points.isEmpty()) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(164.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(FleetTheme.colors.elevatedSurface),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Tambahkan unit dengan tanggal jadwal untuk melihat tren bulanan.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 24.dp),
          )
        }
      } else {
        val visiblePoints = points.takeLast(6)
        val maxVal = max(1, visiblePoints.maxOfOrNull { it.totalScheduled } ?: 1)

        Box(modifier = Modifier.fillMaxWidth().height(164.dp)) {
          Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 18.dp)) {
            val w = size.width
            val h = size.height
            for (i in 0..3) {
              val y = h - (h * i / 3f)
              drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx(),
              )
            }

            val stepX = if (visiblePoints.size > 1) w / (visiblePoints.size - 1) else 0f
            val totalCoords =
              visiblePoints.mapIndexed { idx, p ->
                val x = if (visiblePoints.size == 1) w / 2f else idx * stepX
                val y = h - (p.totalScheduled.toFloat() / maxVal) * (h - 8.dp.toPx())
                Offset(x, y)
              }
            val closeCoords =
              visiblePoints.mapIndexed { idx, p ->
                val x = if (visiblePoints.size == 1) w / 2f else idx * stepX
                val y = h - (p.closeCount.toFloat() / maxVal) * (h - 8.dp.toPx())
                Offset(x, y)
              }

            if (totalCoords.size > 1) {
              val areaPath =
                Path().apply {
                  moveTo(totalCoords.first().x, h)
                  totalCoords.forEach { lineTo(it.x, it.y) }
                  lineTo(totalCoords.last().x, h)
                  close()
                }
              drawPath(
                path = areaPath,
                brush =
                  Brush.verticalGradient(
                    colors = listOf(totalColor.copy(alpha = 0.22f), Color.Transparent)
                  ),
              )

              val linePath =
                Path().apply {
                  moveTo(totalCoords.first().x, totalCoords.first().y)
                  totalCoords.drop(1).forEach { lineTo(it.x, it.y) }
                }
              drawPath(
                path = linePath,
                color = totalColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
              )

              val closePath =
                Path().apply {
                  moveTo(closeCoords.first().x, closeCoords.first().y)
                  closeCoords.drop(1).forEach { lineTo(it.x, it.y) }
                }
              drawPath(
                path = closePath,
                color = closeColor,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
              )
            }

            totalCoords.forEach { pt ->
              drawCircle(color = totalColor, radius = 5.dp.toPx(), center = pt)
            }
            closeCoords.forEach { pt ->
              drawCircle(color = closeColor, radius = 4.5.dp.toPx(), center = pt)
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            visiblePoints.forEach { pt ->
              Text(
                text = pt.yearMonth,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(2.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          visiblePoints.forEach { pt ->
            Text(
              text = "${pt.closeCount}/${pt.totalScheduled}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurface,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
