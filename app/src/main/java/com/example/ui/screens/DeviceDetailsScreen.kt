package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.DeviceStatus
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun DeviceDetailsScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  val device = repo.getSelectedDevice()

  var isSimDetectionActive by remember { mutableStateOf(device.simChangeDetected) }
  var isAutoReplyActive by remember { mutableStateOf(device.autoReplyEnabled) }
  var isGpsHighAccuracy by remember { mutableStateOf(device.isGpsHighAccuracy) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp)
  ) {
    // Header & Breadcrumb
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(
          onClick = { repo.currentScreen = NavScreen.MY_DEVICES },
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
            text = "DOSSIER ARCHIVE // ${device.assetTag}",
            style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
          )
          Spacer(modifier = Modifier.height(2.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = device.name,
              style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, color = TextOnSurface)
            )
            Spacer(modifier = Modifier.width(10.dp))
            PulseDot(color = if (device.status == DeviceStatus.CRITICAL_BREACH) RedError else AccentPureWhite, sizeDp = 6)
          }
        }
      }

      // Actions Row
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(
          onClick = { repo.currentScreen = NavScreen.LIVE_TRACKING },
          colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground),
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.height(34.dp)
        ) {
          Icon(imageVector = Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(text = "LIVE TRACK", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp))
        }

        OutlinedButton(
          onClick = {
            if (device.isLocked) repo.unlockDevice(device.id) else repo.lockDevice(device.id)
          },
          colors = ButtonDefaults.outlinedButtonColors(
            contentColor = if (device.isLocked) GreenSuccess else OrangeWarning
          ),
          border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (device.isLocked) GreenSuccess.copy(alpha = 0.4f) else OrangeWarning.copy(alpha = 0.4f)
          ),
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.height(34.dp)
        ) {
          Icon(
            imageVector = if (device.isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
            contentDescription = null,
            modifier = Modifier.size(13.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (device.isLocked) "UNLOCK" else "LOCK NODE",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp)
          )
        }
      }
    }

    // Grid of dossier telemetry panels (2 Columns)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Left Column: Status & Network Info
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Card 1: Device Status & Identity
        DetailCard(indexTag = "01", title = "HARDWARE & SECURITY STATUS", icon = Icons.Default.Security) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DossierSpecRow("Status Flag", device.status.name, isBadge = true, status = device.status)
            DossierSpecRow("Hardware Model", device.model)
            DossierSpecRow("Operating System", device.osVersion)
            DossierSpecRow("Last Synced Ping", device.lastActive)
            DossierSpecRow("Battery Level", "${device.batteryLevel}% ${if (device.isCharging) "(Charging)" else ""}")
            DossierSpecRow("Biometric Enclave", if (device.isBiometricProtected) "HARDWARE LOCKED (FIDO2)" else "DISABLED")
            DossierSpecRow("Remote Lock State", if (device.isLocked) "LOCKED BY COMMAND" else "UNLOCKED")
          }
        }

        // Card 2: Network & Mesh Info
        DetailCard(indexTag = "02", title = "NETWORK & MESH TOPOLOGY", icon = Icons.Default.Wifi) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DossierSpecRow("Local IPv4", device.ipAddress)
            DossierSpecRow("Hardware MAC", device.macAddress)
            DossierSpecRow("Connected Mesh SSID", device.wifiSsid)
            DossierSpecRow("Cellular Carrier", device.cellularNetwork)
            DossierSpecRow("Signal Quality", "98% (-54 dBm, 5G NR)")
            DossierSpecRow("Handshake Latency", "12 ms (TLS 1.3)")
          }
        }
      }

      // Right Column: SIM Diagnostics & Live GPS Canvas
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Card 3: SIM Diagnostics & Hot-Swap Toggle
        DetailCard(indexTag = "03", title = "SIM CARD SECURITY & IMSI", icon = Icons.Default.SimCard) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DossierSpecRow("Subscriber IMSI", device.simImsi)
            DossierSpecRow("Chip ICCID", device.simIccid)
            DossierSpecRow("Registered Carrier", device.simCarrier)
            DossierSpecRow("PIN Lock Status", "ACTIVE // 8-DIGIT PUK")

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = GlassBorder)
            Spacer(modifier = Modifier.height(6.dp))

            // Toggle SIM Change Detection Test
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "SIM Hot-Swap Detection Alert",
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextOnSurface)
                )
                Text(
                  text = "Trigger immediate lockdown & SMS relay if SIM altered",
                  style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 11.sp)
                )
              }
              Switch(
                checked = isSimDetectionActive,
                onCheckedChange = {
                  isSimDetectionActive = it
                  repo.toggleSimChange(device.id, it)
                },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = CanvasBackground,
                  checkedTrackColor = AccentPureWhite
                )
              )
            }
          }
        }

        // Card 4: Location Canvas & Precision Radar
        DetailCard(indexTag = "04", title = "TACTICAL GPS COORDINATES", icon = Icons.Default.LocationOn) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SurfaceContainerLowest)
                .border(1.dp, GlassBorder, RoundedCornerShape(4.dp))
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val center = Offset(w / 2f, h / 2f)

                // Concentric circles
                drawCircle(color = Color(0x1AFFFFFF), radius = 30.dp.toPx(), center = center, style = Stroke(1f))
                drawCircle(color = Color(0x0EFFFFFF), radius = 60.dp.toPx(), center = center, style = Stroke(1f))

                // Crosshairs
                drawLine(color = Color(0x22FFFFFF), start = Offset(center.x, 0f), end = Offset(center.x, h), strokeWidth = 1f)
                drawLine(color = Color(0x22FFFFFF), start = Offset(0f, center.y), end = Offset(w, center.y), strokeWidth = 1f)

                // Accuracy circle
                drawCircle(color = Color(0x18FFFFFF), radius = 24.dp.toPx(), center = center)
                drawCircle(color = AccentPureWhite, radius = 4.dp.toPx(), center = center)
              }

              Text(
                text = "${device.latitude}° N, ${device.longitude}° W",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  color = AccentWarmTitanium,
                  letterSpacing = 1.sp,
                  fontWeight = FontWeight.Bold,
                  fontSize = 9.sp
                ),
                modifier = Modifier.padding(8.dp).align(Alignment.BottomStart)
              )
            }

            DossierSpecRow("Sector Name", device.locationName)
            DossierSpecRow("GPS Precision", "± 3 meters (High Accuracy RTK)")
          }
        }
      }
    }
  }
}

@Composable
fun DetailCard(
  indexTag: String = "01",
  title: String,
  icon: ImageVector,
  content: @Composable () -> Unit
) {
  Surface(
    color = CardBackground,
    shape = RoundedCornerShape(4.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(26.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceContainerHigh)
            .border(1.dp, GlassBorder, RoundedCornerShape(4.dp)),
          contentAlignment = Alignment.Center
        ) {
          Icon(imageVector = icon, contentDescription = null, tint = AccentPureWhite, modifier = Modifier.size(13.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = indexTag,
            style = ArchivalIndexStamp.copy(color = TextUltraMuted)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = title,
            style = EditorialEyebrowStyle.copy(color = TextOnSurface)
          )
        }
      }

      HorizontalDivider(color = GlassBorder)

      content()
    }
  }
}

@Composable
fun DossierSpecRow(
  label: String,
  value: String,
  isBadge: Boolean = false,
  status: DeviceStatus = DeviceStatus.ONLINE
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        color = TextMuted,
        letterSpacing = 0.8.sp,
        fontSize = 10.sp
      )
    )
    if (isBadge) {
      StatusBadge(status = status)
    } else {
      Text(
        text = value,
        style = MaterialTheme.typography.bodySmall.copy(
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Medium,
          color = TextOnSurface,
          letterSpacing = 0.4.sp,
          fontSize = 10.sp
        )
      )
    }
  }
}
