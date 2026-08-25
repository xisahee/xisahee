package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.theme.*

@Composable
fun NetworkInfoScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  val device = repo.getSelectedDevice()
  var isRunningPing by remember { mutableStateOf(false) }
  var pingResult by remember { mutableStateOf("12 ms (TLS 1.3 Handshake)") }

  LaunchedEffect(isRunningPing) {
    if (isRunningPing) {
      kotlinx.coroutines.delay(1200)
      val ms = (8..18).random()
      pingResult = "$ms ms (Zero Jitter // TLS 1.3)"
      isRunningPing = false
      repo.showToast("NETWORK DIAGNOSTIC COMPLETE: Latency $ms ms")
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header & Run Diagnostics Button
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Column {
        Text(
          text = "TELEMETRY SPECTRUM // PROTOCOL DIAGNOSTICS",
          style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Network & Telemetry",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Black,
            color = TextOnSurface
          )
        )
        Text(
          text = "Encrypted routing channels & cell tower triangulation for ${device.name}",
          style = EditorialItalicSubtitle.copy(color = TextMuted)
        )
      }

      Button(
        onClick = { isRunningPing = true },
        colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.height(34.dp),
        enabled = !isRunningPing
      ) {
        Icon(imageVector = Icons.Default.Speed, contentDescription = null, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (isRunningPing) "TESTING..." else "RUN DIAGNOSTICS",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        )
      }
    }

    // 2 Column Layout
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Left Column: Interface Info
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        DetailCard(indexTag = "01", title = "CURRENT INTERFACE PARAMETERS", icon = Icons.Default.Wifi) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DossierSpecRow("Active Node", device.name)
            DossierSpecRow("Local IPv4", device.ipAddress)
            DossierSpecRow("Hardware MAC", device.macAddress)
            DossierSpecRow("Wi-Fi SSID", device.wifiSsid)
            DossierSpecRow("Wi-Fi Security", "WPA3-Enterprise 192-bit")
            DossierSpecRow("DNS Resolver", "1.1.1.1 (DNS over HTTPS)")
            DossierSpecRow("Ping Latency", pingResult)
          }
        }

        DetailCard(indexTag = "02", title = "CELLULAR 5G NR LINK", icon = Icons.Default.CellTower) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DossierSpecRow("Cellular Carrier", device.cellularNetwork)
            DossierSpecRow("Signal Quality", "-54 dBm (Excellent)")
            DossierSpecRow("Cell Tower ID", "CELL-UK-LON-4409")
            DossierSpecRow("Bandwidth Down/Up", "480 Mbps / 95 Mbps")
            DossierSpecRow("VPN Tunnel", "WireGuard AES-GCM (Enforced)")
          }
        }
      }

      // Right Column: Mesh Topology Graphic & Live Packet Feed
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        DetailCard(indexTag = "03", title = "MESH TOPOLOGY GRAPH", icon = Icons.Default.Hub) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(180.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(SurfaceContainerLowest)
              .border(1.dp, GlassBorder, RoundedCornerShape(4.dp))
          ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
              val w = size.width
              val h = size.height
              val center = Offset(w / 2f, h / 2f)

              val nodePositions = listOf(
                Offset(w * 0.2f, h * 0.3f),
                Offset(w * 0.8f, h * 0.3f),
                Offset(w * 0.25f, h * 0.75f),
                Offset(w * 0.75f, h * 0.75f)
              )

              // Connect to center gateway
              nodePositions.forEach { node ->
                drawLine(color = Color(0x33FFFFFF), start = center, end = node, strokeWidth = 1.5f)
                drawCircle(color = AccentPureWhite, radius = 4.dp.toPx(), center = node)
              }

              // Center gateway
              drawCircle(color = AccentPureWhite.copy(alpha = 0.15f), radius = 22.dp.toPx(), center = center)
              drawCircle(color = AccentPureWhite, radius = 8.dp.toPx(), center = center)
              drawCircle(color = CanvasBackground, radius = 3.dp.toPx(), center = center)
            }

            Text(
              text = "TRACEX CENTRAL MESH GATEWAY",
              style = EditorialEyebrowStyle.copy(
                color = TextOnSurface,
                fontSize = 8.5.sp
              ),
              modifier = Modifier.padding(8.dp).align(Alignment.BottomCenter)
            )
          }
        }

        DetailCard(indexTag = "04", title = "LIVE PACKET TELEMETRY STREAM", icon = Icons.Default.Stream) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
              "[TCP:443] 192.168.4.102 -> 10.0.0.1 (Encrypted TLS 1.3, 1420 bytes)",
              "[UDP:51820] WireGuard Keepalive Handshake OK (32 bytes)",
              "[GPS:NMEA] \$GPGGA,150212.00,5130.444,N,00007.668,W,1,08,1.0 (Valid)",
              "[HEARTBEAT] AES-256 MAC Verification Passed"
            ).forEach { packet ->
              Surface(
                color = SurfaceContainerLowest,
                shape = RoundedCornerShape(3.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(
                  text = packet,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.5.sp,
                    color = AccentWarmTitanium
                  ),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}
