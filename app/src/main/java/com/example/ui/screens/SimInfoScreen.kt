package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.TraceXRepository
import com.example.ui.theme.*

@Composable
fun SimInfoScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  val device = repo.getSelectedDevice()
  var emergencyNumber by remember { mutableStateOf("+44 7700 900123") }
  var isLockdownOnSwap by remember { mutableStateOf(true) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Column {
        Text(
          text = "SUBSCRIBER AUTHENTICATION // IMSI TRIPWIRES",
          style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "SIM Card Security",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Black,
            color = TextOnSurface
          )
        )
        Text(
          text = "Hardware subscriber verification & anti-hot-swap tripwires for ${device.name}",
          style = EditorialItalicSubtitle.copy(color = TextMuted)
        )
      }

      Button(
        onClick = {
          repo.toggleSimChange(device.id, !device.simChangeDetected)
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = if (device.simChangeDetected) AccentPureWhite else SurfaceContainerHigh,
          contentColor = if (device.simChangeDetected) CanvasBackground else TextOnSurface
        ),
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (device.simChangeDetected) AccentPureWhite else GlassBorderMedium),
        modifier = Modifier.height(34.dp)
      ) {
        Icon(imageVector = Icons.Default.SimCardAlert, contentDescription = null, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = if (device.simChangeDetected) "CLEAR HOT-SWAP FLAG" else "SIMULATE SIM SWAP",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        )
      }
    }

    // 2 Column Layout
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Left Column: SIM Identity
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        DetailCard(indexTag = "01", title = "SUBSCRIBER IDENTITY (SIM)", icon = Icons.Default.SimCard) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DossierSpecRow("Assigned Endpoint", device.name)
            DossierSpecRow("IMSI Number", device.simImsi)
            DossierSpecRow("ICCID Serial", device.simIccid)
            DossierSpecRow("Network Carrier", device.simCarrier)
            DossierSpecRow("Roaming Status", "UK & EU HIGH-PRIORITY")
            DossierSpecRow("PIN Lock Status", "ENABLED (PUK Protected)")
            DossierSpecRow("Hot-Swap State", if (device.simChangeDetected) "BREACH FLAG ENGAGED" else "VERIFIED SECURE")
          }
        }
      }

      // Right Column: Tripwire Settings & History
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        DetailCard(indexTag = "02", title = "HOT-SWAP TRIPWIRE PROTOCOLS", icon = Icons.Default.GppGood) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Immediate Terminal Lockdown",
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextOnSurface)
                )
                Text(
                  text = "Lock screen with biometric pin on unexpected SIM removal",
                  style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.5.sp)
                )
              }
              Switch(
                checked = isLockdownOnSwap,
                onCheckedChange = { isLockdownOnSwap = it },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = AccentPureWhite,
                  checkedTrackColor = SurfaceContainerHigh,
                  uncheckedThumbColor = TextMuted,
                  uncheckedTrackColor = SurfaceContainerLowest
                )
              )
            }

            HorizontalDivider(color = GlassBorder)

            Column(modifier = Modifier.fillMaxWidth()) {
              Text(
                text = "EMERGENCY SMS NOTIFICATION CONTACT",
                style = EditorialEyebrowStyle.copy(color = TextOnSurface, fontSize = 9.sp)
              )
              Spacer(modifier = Modifier.height(6.dp))
              OutlinedTextField(
                value = emergencyNumber,
                onValueChange = { emergencyNumber = it },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = AccentPureWhite,
                  unfocusedBorderColor = GlassBorderMedium,
                  focusedTextColor = TextOnSurface,
                  unfocusedTextColor = TextOnSurface
                ),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.fillMaxWidth()
              )
            }

            Button(
              onClick = { repo.showToast("SIM TRIPWIRE RULES SAVED") },
              colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground),
              shape = RoundedCornerShape(4.dp),
              modifier = Modifier.fillMaxWidth().height(34.dp)
            ) {
              Text(text = "SAVE TRIPWIRE PROTOCOLS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp, fontSize = 9.sp))
            }
          }
        }

        DetailCard(indexTag = "03", title = "SIM AUTHENTICATION AUDIT LOG", icon = Icons.Default.History) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
              "25 Feb 15:02 - Automated SIM Handshake verified (ICCID Match)",
              "25 Feb 14:48 - Geo-IP Triangulation aligned with cell tower",
              "24 Feb 09:30 - Cryptographic challenge-response OK",
              "23 Feb 18:12 - Network registration refreshed"
            ).forEach { log ->
              Surface(
                color = SurfaceContainerLowest,
                shape = RoundedCornerShape(3.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(
                  text = log,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.5.sp,
                    color = TextMuted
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
