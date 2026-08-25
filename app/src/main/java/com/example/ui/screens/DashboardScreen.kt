package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.AlertSeverity
import com.example.data.models.Device
import com.example.data.models.DeviceStatus
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  val totalCount = repo.devices.size
  val onlineCount = repo.devices.count { it.status == DeviceStatus.ONLINE }
  val offlineCount = repo.devices.count { it.status == DeviceStatus.OFFLINE || it.status == DeviceStatus.LOCKED }
  val breachCount = repo.alerts.count { !it.isResolved }

  val selectedDevice = repo.getSelectedDevice()

  var mapZoom by remember { mutableStateOf(1.0f) }
  var mapLayer by remember { mutableStateOf("RADAR VECTOR") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp)
  ) {
    // Header section with editorial title
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Column {
        Text(
          text = "GRID ARCHIVE // DISPATCH OVERVIEW",
          style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Tactical Fleet Command",
          style = MaterialTheme.typography.headlineLarge.copy(
            fontWeight = FontWeight.Black,
            color = TextOnSurface
          )
        )
        Text(
          text = "Synchronized live telemetry across secure encrypted endpoints",
          style = EditorialItalicSubtitle.copy(color = TextMuted)
        )
      }

      Surface(
        color = SurfaceContainerHigh,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          PulseDot(color = GreenSuccess, sizeDp = 6)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "REGISTRY INDEX: 4.12-K",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontSize = 9.sp,
              letterSpacing = 1.sp,
              color = AccentWarmTitanium
            )
          )
        }
      }
    }

    // Top Row: Fleet Telemetry Metric Cards (Archival cards with hairline borders)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      MetricKpiCard(
        indexTag = "01",
        title = "TOTAL NODES",
        value = String.format("%02d", totalCount),
        subtitle = "Active Grid Fleet",
        icon = Icons.Default.Devices,
        accentColor = AccentPureWhite,
        modifier = Modifier.weight(1f),
        onClick = { repo.currentScreen = NavScreen.MY_DEVICES }
      )
      MetricKpiCard(
        indexTag = "02",
        title = "SYNCHRONIZED",
        value = String.format("%02d", onlineCount),
        subtitle = "Online Channels",
        icon = Icons.Default.Sensors,
        accentColor = GreenSuccess,
        modifier = Modifier.weight(1f),
        onClick = { repo.currentScreen = NavScreen.MY_DEVICES }
      )
      MetricKpiCard(
        indexTag = "03",
        title = "OFFLINE / IDLE",
        value = String.format("%02d", offlineCount),
        subtitle = "Standby Nodes",
        icon = Icons.Default.PowerSettingsNew,
        accentColor = TextMuted,
        modifier = Modifier.weight(1f),
        onClick = { repo.currentScreen = NavScreen.MY_DEVICES }
      )
      MetricKpiCard(
        indexTag = "04",
        title = "THREAT ALERTS",
        value = String.format("%02d", breachCount),
        subtitle = if (breachCount > 0) "Perimeter alerts" else "Clean perimeter",
        icon = Icons.Default.Warning,
        accentColor = if (breachCount > 0) RedError else AccentPureWhite,
        modifier = Modifier.weight(1f),
        onClick = { repo.currentScreen = NavScreen.ALERTS }
      )
    }

    // Middle Row: Tactical Interactive Map + Selected Device Panel
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(480.dp),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Tactical Map Viewport (Takes 65% width)
      Surface(
        color = CardBackground,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
          .weight(0.65f)
          .fillMaxHeight()
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          // Tactical Map Canvas
          TacticalMapCanvas(
            devices = repo.devices,
            selectedDeviceId = repo.selectedDeviceId,
            zoomLevel = mapZoom,
            onDeviceSelected = { repo.selectedDeviceId = it.id },
            modifier = Modifier.fillMaxSize()
          )

          // Top Overlay on Map: Title and Layer selector
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              color = CanvasBackground.copy(alpha = 0.9f),
              shape = RoundedCornerShape(4.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              ) {
                PulseDot(color = AccentPureWhite, sizeDp = 6)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "TACTICAL GRID // LONDON SECTOR",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = TextOnSurface,
                    letterSpacing = 1.2.sp,
                    fontSize = 9.sp
                  )
                )
              }
            }

            // Layer toggle pill
            Surface(
              color = CanvasBackground.copy(alpha = 0.9f),
              shape = RoundedCornerShape(4.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium)
            ) {
              Row(
                modifier = Modifier.padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
              ) {
                listOf("RADAR VECTOR", "SATELLITE", "THERMAL").forEach { layer ->
                  val isSelected = mapLayer == layer
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(3.dp))
                      .background(if (isSelected) AccentPureWhite else Color.Transparent)
                      .clickable {
                        mapLayer = layer
                        repo.showToast("TACTICAL LAYER CHANGED: $layer mode engaged.")
                      }
                      .padding(horizontal = 8.dp, vertical = 4.dp)
                  ) {
                    Text(
                      text = layer,
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        letterSpacing = 1.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                        color = if (isSelected) CanvasBackground else TextMuted
                      )
                    )
                  }
                }
              }
            }
          }

          // Bottom Right: Map Controls
          Column(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            SmallMapControlButton(icon = Icons.Default.Add, onClick = { if (mapZoom < 2.5f) mapZoom += 0.25f })
            SmallMapControlButton(icon = Icons.Default.Remove, onClick = { if (mapZoom > 0.6f) mapZoom -= 0.25f })
            SmallMapControlButton(icon = Icons.Default.MyLocation, onClick = {
              mapZoom = 1.0f
              repo.showToast("MAP RECENTERED: Coordinates 51.5074° N, 0.1278° W")
            })
          }

          // Bottom Left: Coordinate readout
          Surface(
            color = CanvasBackground.copy(alpha = 0.9f),
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(14.dp)
          ) {
            Text(
              text = "LAT: 51.5074° N  LON: 0.1278° W  ALT: 24m",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
                color = TextMuted
              ),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
      }

      // Selected Device Dossier Card (Takes 35% width)
      Surface(
        color = CardBackground,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
        modifier = Modifier
          .weight(0.35f)
          .fillMaxHeight()
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Column {
            // Header
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "SELECTED ENDPOINT",
                  style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
                )
                Text(
                  text = selectedDevice.name,
                  style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextOnSurface
                  )
                )
              }
              StatusBadge(status = selectedDevice.status)
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = GlassBorder)
            Spacer(modifier = Modifier.height(14.dp))

            // Specs
            DeviceSpecRow(label = "ASSET TAG", value = selectedDevice.assetTag)
            DeviceSpecRow(label = "HARDWARE", value = selectedDevice.model)
            DeviceSpecRow(label = "LOCATION", value = selectedDevice.locationName)
            DeviceSpecRow(label = "IP ADDRESS", value = selectedDevice.ipAddress)
            DeviceSpecRow(label = "LAST PING", value = selectedDevice.lastActive)

            Spacer(modifier = Modifier.height(14.dp))

            // Battery Bar
            Column {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "BATTERY STATUS",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                    color = TextMuted
                  )
                )
                Text(
                  text = "${selectedDevice.batteryLevel}% ${if (selectedDevice.isCharging) "(CHARGING)" else ""}",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = if (selectedDevice.batteryLevel < 20) RedError else AccentPureWhite
                  )
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              LinearProgressIndicator(
                progress = { selectedDevice.batteryLevel / 100f },
                color = if (selectedDevice.batteryLevel < 20) RedError else AccentPureWhite,
                trackColor = SurfaceContainerHigh,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(4.dp)
                  .clip(RoundedCornerShape(2.dp))
              )
            }
          }

          // Action Buttons
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = { repo.currentScreen = NavScreen.LIVE_TRACKING },
              colors = ButtonDefaults.buttonColors(
                containerColor = AccentPureWhite,
                contentColor = CanvasBackground
              ),
              shape = RoundedCornerShape(4.dp),
              modifier = Modifier.fillMaxWidth().height(38.dp)
            ) {
              Icon(imageVector = Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(15.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "START LIVE TRACKING",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp)
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              OutlinedButton(
                onClick = { repo.currentScreen = NavScreen.DEVICE_DETAILS },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextOnSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.weight(1f).height(34.dp),
                contentPadding = PaddingValues(0.dp)
              ) {
                Text(
                  text = "DOSSIER",
                  style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp)
                )
              }

              OutlinedButton(
                onClick = {
                  if (selectedDevice.isLocked) {
                    repo.unlockDevice(selectedDevice.id)
                  } else {
                    repo.lockDevice(selectedDevice.id)
                  }
                },
                colors = ButtonDefaults.outlinedButtonColors(
                  contentColor = if (selectedDevice.isLocked) GreenSuccess else OrangeWarning
                ),
                border = androidx.compose.foundation.BorderStroke(
                  1.dp,
                  if (selectedDevice.isLocked) GreenSuccess.copy(alpha = 0.4f) else OrangeWarning.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.weight(1f).height(34.dp),
                contentPadding = PaddingValues(0.dp)
              ) {
                Icon(
                  imageVector = if (selectedDevice.isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
                  contentDescription = null,
                  modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = if (selectedDevice.isLocked) "UNLOCK" else "LOCK NODE",
                  style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp)
                )
              }
            }
          }
        }
      }
    }

    // Bottom Row: Threat Alerts & Active Incidents Feed
    Surface(
      color = CardBackground,
      shape = RoundedCornerShape(4.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(Color(0x1AFF5252))
                .border(1.dp, Color(0x33FF5252), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = RedError,
                modifier = Modifier.size(13.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "LIVE SECURITY INCIDENTS & PERIMETER FEED",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = TextOnSurface
              )
            )
          }

          TextButton(onClick = { repo.currentScreen = NavScreen.ALERTS }) {
            Text(
              text = "VIEW ALL INCIDENTS (${repo.alerts.size})",
              style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.2.sp,
                color = AccentPureWhite,
                fontWeight = FontWeight.Bold
              )
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          repo.alerts.take(2).forEach { alert ->
            Surface(
              color = if (alert.severity == AlertSeverity.CRITICAL) RedErrorContainer.copy(alpha = 0.15f) else SurfaceContainerLow,
              shape = RoundedCornerShape(4.dp),
              border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (alert.severity == AlertSeverity.CRITICAL) RedError.copy(alpha = 0.35f) else GlassBorder
              ),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  PulseDot(
                    color = if (alert.severity == AlertSeverity.CRITICAL) RedError else OrangeWarning,
                    sizeDp = 6
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text = alert.title,
                      style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (alert.severity == AlertSeverity.CRITICAL) RedError else TextOnSurface
                      )
                    )
                    Text(
                      text = "${alert.deviceName} • ${alert.description}",
                      style = MaterialTheme.typography.bodySmall.copy(color = TextMuted),
                      maxLines = 1
                    )
                  }
                }

                Text(
                  text = alert.timestamp,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.8.sp,
                    color = TextMuted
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

@Composable
fun MetricKpiCard(
  indexTag: String = "01",
  title: String,
  value: String,
  subtitle: String,
  icon: ImageVector,
  accentColor: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Surface(
    color = CardBackground,
    shape = RoundedCornerShape(4.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
    modifier = modifier.clickable { onClick() }
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = indexTag,
            style = ArchivalIndexStamp.copy(color = TextUltraMuted)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = title,
            style = EditorialEyebrowStyle.copy(color = TextMuted)
          )
        }
        Box(
          modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceContainerHigh)
            .border(1.dp, GlassBorder, RoundedCornerShape(4.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(14.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Text(
        text = value,
        style = MaterialTheme.typography.displayLarge.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          letterSpacing = (-0.02).sp,
          color = TextOnSurface
        )
      )

      Text(
        text = subtitle,
        style = EditorialItalicSubtitle.copy(
          fontSize = 12.sp,
          color = TextMuted
        )
      )
    }
  }
}

@Composable
fun DeviceSpecRow(label: String, value: String) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp),
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        color = TextMuted,
        letterSpacing = 1.sp,
        fontSize = 10.sp
      )
    )
    Text(
      text = value,
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        color = TextOnSurface,
        letterSpacing = 0.5.sp,
        fontSize = 10.sp
      ),
      maxLines = 1
    )
  }
}

@Composable
fun SmallMapControlButton(
  icon: ImageVector,
  onClick: () -> Unit
) {
  Surface(
    color = CanvasBackground.copy(alpha = 0.9f),
    shape = RoundedCornerShape(4.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
    modifier = Modifier
      .size(30.dp)
      .clickable { onClick() }
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = AccentPureWhite,
        modifier = Modifier.size(16.dp)
      )
    }
  }
}

@Composable
fun TacticalMapCanvas(
  devices: List<Device>,
  selectedDeviceId: String,
  zoomLevel: Float,
  onDeviceSelected: (Device) -> Unit,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "radarSpin")
  val radarAngle by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 360f,
    animationSpec = infiniteRepeatable(
      animation = tween(6000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart
    ),
    label = "radarAngle"
  )

  val pulseAlpha by infiniteTransition.animateFloat(
    initialValue = 0.2f,
    targetValue = 0.8f,
    animationSpec = infiniteRepeatable(
      animation = tween(1200, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulseAlpha"
  )

  // Map device coordinates normalized onto canvas (London Bounds: Lat 51.46 to 51.54, Lon -0.46 to 0.0)
  Box(modifier = modifier) {
    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .pointerInput(devices, zoomLevel) {
          detectTapGestures { offset ->
            val w = size.width
            val h = size.height
            // Find closest device to tap offset
            devices.forEach { dev ->
              val normX = ((dev.longitude - (-0.46)) / (0.0 - (-0.46))).toFloat() * w
              val normY = (1f - ((dev.latitude - 51.46) / (51.54 - 51.46))).toFloat() * h
              val dx = offset.x - normX
              val dy = offset.y - normY
              if (dx * dx + dy * dy < 1600f) {
                onDeviceSelected(dev)
              }
            }
          }
        }
    ) {
      val w = size.width
      val h = size.height
      val center = Offset(w / 2f, h / 2f)

      // Background grid mesh lines (fine subtle monochrome white)
      val gridSpacing = 44.dp.toPx() * zoomLevel
      var x = 0f
      while (x < w) {
        drawLine(
          color = Color(0x0DFFFFFF),
          start = Offset(x, 0f),
          end = Offset(x, h),
          strokeWidth = 1f
        )
        x += gridSpacing
      }

      var y = 0f
      while (y < h) {
        drawLine(
          color = Color(0x0DFFFFFF),
          start = Offset(0f, y),
          end = Offset(w, y),
          strokeWidth = 1f
        )
        y += gridSpacing
      }

      // Tactical Concentric Radar Rings
      drawCircle(
        color = Color(0x14FFFFFF),
        radius = 120.dp.toPx() * zoomLevel,
        center = center,
        style = Stroke(1f)
      )
      drawCircle(
        color = Color(0x0AFFFFFF),
        radius = 200.dp.toPx() * zoomLevel,
        center = center,
        style = Stroke(1f)
      )

      // River Thames simulated dark vector path
      val riverPath = Path().apply {
        moveTo(0f, h * 0.45f)
        cubicTo(w * 0.3f, h * 0.55f, w * 0.6f, h * 0.4f, w, h * 0.6f)
      }
      drawPath(
        path = riverPath,
        color = Color(0x1AFFFFFF),
        style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
      )

      // Geo-fence restricted perimeter circle around Heathrow
      val restrictedCenter = Offset(w * 0.12f, h * 0.78f)
      drawCircle(
        color = Color(0x22FF5252),
        radius = 60.dp.toPx() * zoomLevel,
        center = restrictedCenter
      )
      drawCircle(
        color = RedError.copy(alpha = pulseAlpha),
        radius = 60.dp.toPx() * zoomLevel,
        center = restrictedCenter,
        style = Stroke(width = 1f)
      )

      // Connected telemetry links between nodes
      val nodePoints = devices.map { dev ->
        val normX = ((dev.longitude - (-0.46)) / (0.0 - (-0.46))).toFloat() * w
        val normY = (1f - ((dev.latitude - 51.46) / (51.54 - 51.46))).toFloat() * h
        Offset(normX, normY)
      }

      for (i in 0 until nodePoints.size - 1) {
        drawLine(
          color = Color(0x22FFFFFF),
          start = nodePoints[i],
          end = nodePoints[i + 1],
          strokeWidth = 1f
        )
      }

      // Draw Device Marker Nodes
      devices.forEach { dev ->
        val normX = ((dev.longitude - (-0.46)) / (0.0 - (-0.46))).toFloat() * w
        val normY = (1f - ((dev.latitude - 51.46) / (51.54 - 51.46))).toFloat() * h
        val nodeCenter = Offset(normX, normY)
        val isSelected = dev.id == selectedDeviceId

        val markerColor = when (dev.status) {
          DeviceStatus.CRITICAL_BREACH -> RedError
          DeviceStatus.ONLINE -> AccentPureWhite
          DeviceStatus.LOCKED -> OrangeWarning
          DeviceStatus.WARNING -> OrangeWarning
          DeviceStatus.OFFLINE -> TextMuted
        }

        // Beacon outer pulse for selected or breach device
        if (isSelected || dev.status == DeviceStatus.CRITICAL_BREACH) {
          drawCircle(
            color = markerColor.copy(alpha = pulseAlpha * 0.3f),
            radius = (if (isSelected) 22.dp else 16.dp).toPx(),
            center = nodeCenter
          )
          drawCircle(
            color = markerColor.copy(alpha = 0.8f),
            radius = (if (isSelected) 14.dp else 10.dp).toPx(),
            center = nodeCenter,
            style = Stroke(1f)
          )
        }

        // Inner solid dot
        drawCircle(
          color = markerColor,
          radius = 4.5.dp.toPx(),
          center = nodeCenter
        )
      }
    }
  }
}

