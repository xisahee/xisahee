package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun LiveTrackingScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  val device = repo.getSelectedDevice()

  var isAutoPlaying by remember { mutableStateOf(false) }
  var timelineProgress by remember { mutableStateOf(0.85f) }
  var selectedTimeRange by remember { mutableStateOf("1 HOUR") }

  // Auto playback loop
  LaunchedEffect(isAutoPlaying) {
    if (isAutoPlaying) {
      while (true) {
        kotlinx.coroutines.delay(100)
        timelineProgress = if (timelineProgress >= 1.0f) 0.0f else timelineProgress + 0.015f
      }
    }
  }

  // Calculate dynamic telemetry based on timeline scrubber progress
  val speedKmh = (24 + (timelineProgress * 58).toInt())
  val elevationM = (120 + (timelineProgress * 45).toInt())
  val curLat = device.latitude + (timelineProgress - 0.5) * 0.02
  val curLon = device.longitude + (timelineProgress - 0.5) * 0.03

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Top Bar with Device Switcher & Status
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(
          onClick = { repo.currentScreen = NavScreen.DASHBOARD },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = TextOnSurface),
          border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
          shape = RoundedCornerShape(4.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          modifier = Modifier.height(34.dp)
        ) {
          Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "BACK", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
          Text(
            text = "LIVE TACTICAL BEACON // SECTOR TRACK",
            style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
          )
          Spacer(modifier = Modifier.height(2.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = device.name,
              style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Black,
                color = TextOnSurface
              )
            )
            Spacer(modifier = Modifier.width(10.dp))
            PulseDot(color = AccentPureWhite, sizeDp = 6)
          }
          Text(
            text = "Hardware Asset: ${device.assetTag} • Real-time GPS stream active",
            style = EditorialItalicSubtitle.copy(color = TextMuted)
          )
        }
      }

      // Device switch picker chips
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repo.devices.take(4).forEach { dev ->
          val isSelected = dev.id == repo.selectedDeviceId
          Surface(
            color = if (isSelected) AccentPureWhite else SurfaceContainerLow,
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) AccentPureWhite else GlassBorder),
            modifier = Modifier.clickable {
              repo.selectedDeviceId = dev.id
              repo.showToast("SWITCHED TARGET: Now tracking ${dev.name}")
            }
          ) {
            Text(
              text = dev.name.take(12),
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                letterSpacing = 1.sp,
                fontSize = 9.sp,
                color = if (isSelected) CanvasBackground else TextMuted
              ),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
            )
          }
        }
      }
    }

    // Main Live Tracking Map Area with Floating HUD
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
        .clip(RoundedCornerShape(4.dp))
        .background(SurfaceDark)
        .border(1.dp, GlassBorder, RoundedCornerShape(4.dp))
    ) {
      // Live Tracking Map Canvas with Animated Breadcrumb
      LiveTrackingCanvas(
        timelineProgress = timelineProgress,
        device = device,
        modifier = Modifier.fillMaxSize()
      )

      // Top-Left Floating HUD Overlay
      Surface(
        color = CanvasBackground.copy(alpha = 0.92f),
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
        modifier = Modifier
          .padding(14.dp)
          .widthIn(max = 320.dp)
          .align(Alignment.TopStart)
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              PulseDot(color = AccentPureWhite, sizeDp = 6)
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "TARGET TELEMETRY",
                style = EditorialEyebrowStyle.copy(color = TextOnSurface)
              )
            }
            StatusBadge(status = device.status)
          }

          HorizontalDivider(color = GlassBorder)

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            TelemetryItem("SPEED", "$speedKmh km/h", AccentPureWhite)
            TelemetryItem("ELEVATION", "$elevationM m", TextOnSurface)
            TelemetryItem("ACCURACY", "± 3m", GreenSuccess)
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            TelemetryItem("SIGNAL", "98% (-52dBm)", GreenSuccess)
            TelemetryItem("BATTERY", "${device.batteryLevel}%", if (device.batteryLevel < 20) RedError else AccentPureWhite)
            TelemetryItem("HEADING", "142° SE", TextOnSurface)
          }

          HorizontalDivider(color = GlassBorder)

          Text(
            text = "LAT: ${"%.4f".format(curLat)}° N  LON: ${"%.4f".format(curLon)}° W",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              color = AccentWarmTitanium,
              letterSpacing = 1.sp,
              fontSize = 9.sp
            )
          )
        }
      }

      // Top-Right Quick Target Lock Action
      Surface(
        color = CanvasBackground.copy(alpha = 0.92f),
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
        modifier = Modifier
          .padding(14.dp)
          .align(Alignment.TopEnd)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          Icon(imageVector = Icons.Default.GpsFixed, contentDescription = null, tint = AccentPureWhite, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "TARGET LOCKED // AUTO-CENTER",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              color = TextOnSurface,
              fontSize = 9.sp
            )
          )
        }
      }
    }

    // Bottom Activity Timeline & Interactive Scrubber Panel
    Surface(
      color = CardBackground,
      shape = RoundedCornerShape(4.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { isAutoPlaying = !isAutoPlaying },
              modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(AccentPureWhite)
            ) {
              Icon(
                imageVector = if (isAutoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play/Pause",
                tint = CanvasBackground,
                modifier = Modifier.size(18.dp)
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "INTERACTIVE TIMELINE SCRUBBER",
                style = EditorialEyebrowStyle.copy(color = TextOnSurface)
              )
              Text(
                text = if (isAutoPlaying) "Replaying mission telemetry in real-time" else "Drag slider to inspect historical breadcrumb route",
                style = EditorialItalicSubtitle.copy(color = TextMuted, fontSize = 11.sp)
              )
            }
          }

          // Time range selector
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("1 HOUR", "6 HOURS", "24 HOURS").forEach { range ->
              val isSelected = selectedTimeRange == range
              Surface(
                color = if (isSelected) AccentPureWhite else SurfaceContainerLow,
                shape = RoundedCornerShape(4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) AccentPureWhite else GlassBorder),
                modifier = Modifier.clickable { selectedTimeRange = range }
              ) {
                Text(
                  text = range,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                    color = if (isSelected) CanvasBackground else TextMuted
                  ),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        }

        // Slider scrubber
        Slider(
          value = timelineProgress,
          onValueChange = {
            timelineProgress = it
            isAutoPlaying = false
          },
          colors = SliderDefaults.colors(
            thumbColor = AccentPureWhite,
            activeTrackColor = AccentPureWhite,
            inactiveTrackColor = SurfaceContainerHigh
          ),
          modifier = Modifier.fillMaxWidth()
        )

        // Time ticks
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "14:00", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.sp))
          Text(text = "14:15", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.sp))
          Text(text = "14:30", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.sp))
          Text(text = "14:45", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.sp))
          Text(text = "15:00 (NOW)", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = AccentPureWhite, fontSize = 9.sp))
        }
      }
    }
  }
}

@Composable
fun TelemetryItem(title: String, value: String, valueColor: Color) {
  Column {
    Text(
      text = title,
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        color = TextMuted,
        letterSpacing = 1.sp,
        fontSize = 8.5.sp
      )
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodySmall.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        letterSpacing = 0.5.sp,
        fontSize = 11.sp
      )
    )
  }
}

@Composable
fun LiveTrackingCanvas(
  timelineProgress: Float,
  device: com.example.data.models.Device,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "pulseTrack")
  val radarPulse by infiniteTransition.animateFloat(
    initialValue = 0.3f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(animation = tween(1000, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
    label = "pulse"
  )

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height

    // Draw dark vector grid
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

    // Historical breadcrumb path points
    val pathPoints = listOf(
      Offset(w * 0.15f, h * 0.75f),
      Offset(w * 0.28f, h * 0.65f),
      Offset(w * 0.42f, h * 0.52f),
      Offset(w * 0.58f, h * 0.58f),
      Offset(w * 0.72f, h * 0.38f),
      Offset(w * 0.85f, h * 0.25f)
    )

    // Draw complete breadcrumb dashed path
    val routePath = Path().apply {
      moveTo(pathPoints[0].x, pathPoints[0].y)
      for (i in 1 until pathPoints.size) {
        lineTo(pathPoints[i].x, pathPoints[i].y)
      }
    }
    drawPath(
      path = routePath,
      color = Color(0x2AFFFFFF),
      style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
    )

    // Current position along path according to timelineProgress
    val totalSegments = pathPoints.size - 1
    val currentSegmentIndex = (timelineProgress * totalSegments).toInt().coerceIn(0, totalSegments - 1)
    val segmentProgress = (timelineProgress * totalSegments) - currentSegmentIndex
    val p1 = pathPoints[currentSegmentIndex]
    val p2 = pathPoints[currentSegmentIndex + 1]
    val curPos = Offset(
      p1.x + (p2.x - p1.x) * segmentProgress,
      p1.y + (p2.y - p1.y) * segmentProgress
    )

    // Active illuminated breadcrumb up to current position
    val activePath = Path().apply {
      moveTo(pathPoints[0].x, pathPoints[0].y)
      for (i in 1..currentSegmentIndex) {
        lineTo(pathPoints[i].x, pathPoints[i].y)
      }
      lineTo(curPos.x, curPos.y)
    }
    drawPath(
      path = activePath,
      color = AccentPureWhite,
      style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
    )

    // Waypoint dots
    pathPoints.forEachIndexed { idx, pt ->
      val isVisited = idx <= currentSegmentIndex
      drawCircle(
        color = if (isVisited) AccentPureWhite else Color(0x44FFFFFF),
        radius = 3.5.dp.toPx(),
        center = pt
      )
    }

    // Outer radar rings around current target position
    drawCircle(
      color = AccentPureWhite.copy(alpha = 0.15f * radarPulse),
      radius = 35.dp.toPx(),
      center = curPos
    )
    drawCircle(
      color = AccentPureWhite.copy(alpha = 0.6f),
      radius = 18.dp.toPx(),
      center = curPos,
      style = Stroke(1f)
    )
    drawCircle(
      color = AccentPureWhite,
      radius = 5.dp.toPx(),
      center = curPos
    )
  }
}
