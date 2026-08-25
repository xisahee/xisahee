package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.LocationWaypoint
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.theme.*

@Composable
fun LocationHistoryScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  val device = repo.getSelectedDevice()
  var selectedDateRange by remember { mutableStateOf("TODAY, 25 FEB") }
  var selectedWaypointIndex by remember { mutableStateOf(0) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header & Export Actions
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Column {
        Text(
          text = "CHRONOLOGICAL LOGS // GEO-TRAIL",
          style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Route History",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Black,
            color = TextOnSurface
          )
        )
        Text(
          text = "Breadcrumb telemetry archive for ${device.name} (${device.assetTag})",
          style = EditorialItalicSubtitle.copy(color = TextMuted)
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Date selector
        Surface(
          color = SurfaceContainerLow,
          shape = RoundedCornerShape(4.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = AccentPureWhite, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = selectedDateRange,
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = TextOnSurface,
                fontSize = 10.sp
              )
            )
          }
        }

        // Export GPX / GeoJSON Button
        Button(
          onClick = { repo.showToast("EXPORT COMPLETE: Generated GeoJSON & GPX route telemetry log.") },
          colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground),
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.height(34.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
        ) {
          Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "EXPORT GPX", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp))
        }
      }
    }

    // Metric Summary Cards Row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      MetricKpiCard(
        indexTag = "01",
        title = "TOTAL DISTANCE",
        value = "15.2 km",
        subtitle = "6 recorded segments",
        icon = Icons.Default.Route,
        accentColor = AccentPureWhite,
        modifier = Modifier.weight(1f),
        onClick = {}
      )
      MetricKpiCard(
        indexTag = "02",
        title = "TOP SPEED",
        value = "72 km/h",
        subtitle = "M25 Corridor",
        icon = Icons.Default.Speed,
        accentColor = GreenSuccess,
        modifier = Modifier.weight(1f),
        onClick = {}
      )
      MetricKpiCard(
        indexTag = "03",
        title = "MISSION DURATION",
        value = "3h 45m",
        subtitle = "Active tracking",
        icon = Icons.Default.Timer,
        accentColor = AccentWarmTitanium,
        modifier = Modifier.weight(1f),
        onClick = {}
      )
      MetricKpiCard(
        indexTag = "04",
        title = "KEY STOPS",
        value = "4 Stops",
        subtitle = "Verified waypoints",
        icon = Icons.Default.PinDrop,
        accentColor = OrangeWarning,
        modifier = Modifier.weight(1f),
        onClick = {}
      )
    }

    // Split View: Route Canvas on Left, Chronological Waypoint Feed on Right
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Route Canvas
      Surface(
        color = CardBackground,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
          .weight(0.6f)
          .fillMaxHeight()
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          HistoryRouteCanvas(
            waypoints = repo.locationHistoryWaypoints,
            selectedIndex = selectedWaypointIndex,
            onSelectWaypoint = { selectedWaypointIndex = it },
            modifier = Modifier.fillMaxSize()
          )

          // Overlay Title
          Surface(
            color = CanvasBackground.copy(alpha = 0.92f),
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
            modifier = Modifier.padding(12.dp).align(Alignment.TopStart)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              PulseDot(color = AccentPureWhite, sizeDp = 6)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "HISTORICAL MISSION FLIGHTPATH",
                style = EditorialEyebrowStyle.copy(
                  color = TextOnSurface,
                  fontSize = 9.sp
                )
              )
            }
          }
        }
      }

      // Chronological Waypoint List
      Surface(
        color = CardBackground,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
          .weight(0.4f)
          .fillMaxHeight()
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
        ) {
          Text(
            text = "CHRONOLOGICAL WAYPOINTS",
            style = EditorialEyebrowStyle.copy(color = TextOnSurface)
          )
          Spacer(modifier = Modifier.height(10.dp))
          HorizontalDivider(color = GlassBorder)
          Spacer(modifier = Modifier.height(10.dp))

          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
          ) {
            itemsIndexed(repo.locationHistoryWaypoints) { index, wp ->
              val isSelected = index == selectedWaypointIndex
              Surface(
                color = if (isSelected) SurfaceContainerHigh else SurfaceContainerLow,
                shape = RoundedCornerShape(4.dp),
                border = androidx.compose.foundation.BorderStroke(
                  1.dp,
                  if (isSelected) AccentPureWhite else GlassBorder
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { selectedWaypointIndex = index }
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(24.dp)
                      .clip(RoundedCornerShape(3.dp))
                      .background(if (isSelected) AccentPureWhite else SurfaceContainerHighest)
                      .border(1.dp, GlassBorder, RoundedCornerShape(3.dp)),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "${index + 1}",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = if (isSelected) CanvasBackground else TextOnSurface
                      )
                    )
                  }
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                      Text(
                        text = wp.locationName,
                        style = MaterialTheme.typography.bodySmall.copy(
                          fontWeight = FontWeight.Bold,
                          color = TextOnSurface
                        )
                      )
                      Text(
                        text = wp.timeFormatted,
                        style = MaterialTheme.typography.labelSmall.copy(
                          fontFamily = FontFamily.Monospace,
                          color = TextMuted,
                          fontSize = 10.sp
                        )
                      )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "Speed: ${wp.speedKmh} km/h • Accuracy: ±${wp.accuracyMeters}m • Alt: ${wp.elevationMeters}m",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        color = TextOnSurfaceVariant,
                        fontSize = 9.5.sp
                      )
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun HistoryRouteCanvas(
  waypoints: List<LocationWaypoint>,
  selectedIndex: Int,
  onSelectWaypoint: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Grid
    val grid = 44.dp.toPx()
    var x = 0f
    while (x < w) {
      drawLine(color = Color(0x0EFFFFFF), start = Offset(x, 0f), end = Offset(x, h), strokeWidth = 1f)
      x += grid
    }
    var y = 0f
    while (y < h) {
      drawLine(color = Color(0x0EFFFFFF), start = Offset(0f, y), end = Offset(w, y), strokeWidth = 1f)
      y += grid
    }

    if (waypoints.isEmpty()) return@Canvas

    // Convert waypoints to canvas coordinates
    val points = waypoints.mapIndexed { idx, wp ->
      val px = w * 0.12f + (w * 0.76f) * (idx.toFloat() / (waypoints.size - 1).coerceAtLeast(1))
      val py = h * 0.7f - (h * 0.45f) * ((idx % 3) / 2f)
      Offset(px, py)
    }

    // Draw route path
    val route = Path().apply {
      moveTo(points[0].x, points[0].y)
      for (i in 1 until points.size) {
        lineTo(points[i].x, points[i].y)
      }
    }
    drawPath(
      path = route,
      color = AccentPureWhite.copy(alpha = 0.8f),
      style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
    )

    // Draw waypoint circles
    points.forEachIndexed { idx, pt ->
      val isSelected = idx == selectedIndex
      if (isSelected) {
        drawCircle(color = AccentPureWhite.copy(alpha = 0.2f), radius = 16.dp.toPx(), center = pt)
        drawCircle(color = AccentPureWhite, radius = 7.dp.toPx(), center = pt)
        drawCircle(color = CanvasBackground, radius = 3.dp.toPx(), center = pt)
      } else {
        drawCircle(color = CanvasBackground, radius = 6.dp.toPx(), center = pt)
        drawCircle(color = AccentPureWhite.copy(alpha = 0.6f), radius = 6.dp.toPx(), center = pt, style = Stroke(1.5f))
        drawCircle(color = AccentPureWhite, radius = 2.5.dp.toPx(), center = pt)
      }
    }
  }
}
