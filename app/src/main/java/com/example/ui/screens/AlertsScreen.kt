package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.Alert
import com.example.data.models.AlertSeverity
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.theme.*

@Composable
fun AlertsScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  var selectedCategory by remember { mutableStateOf("ALL") }

  val filteredAlerts = repo.alerts.filter { alert ->
    when (selectedCategory) {
      "CRITICAL" -> alert.severity == AlertSeverity.CRITICAL
      "WARNINGS" -> alert.severity == AlertSeverity.WARNING
      "INFO" -> alert.severity == AlertSeverity.INFO
      else -> true
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header & Actions
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Column {
        Text(
          text = "SECURITY TELEMETRY // INCIDENTS",
          style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Perimeter Threats",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Black,
            color = TextOnSurface
          )
        )
        Text(
          text = "Real-time tamper probes, SIM swaps, and geo-fence perimeter breaches",
          style = EditorialItalicSubtitle.copy(color = TextMuted)
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Simulate breach button
        Button(
          onClick = { repo.simulateThreatAlert() },
          colors = ButtonDefaults.buttonColors(containerColor = RedErrorContainer, contentColor = Color.White),
          border = androidx.compose.foundation.BorderStroke(1.dp, RedError.copy(alpha = 0.5f)),
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.height(34.dp)
        ) {
          Icon(imageVector = Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "SIMULATE BREACH", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp))
        }

        // Clear all
        OutlinedButton(
          onClick = { repo.clearAllAlerts() },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = TextOnSurface),
          border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.height(34.dp)
        ) {
          Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(13.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "CLEAR FEED", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp))
        }
      }
    }

    // Category Tabs
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      listOf("ALL", "CRITICAL", "WARNINGS", "INFO").forEach { category ->
        val isSelected = selectedCategory == category
        val count = when (category) {
          "CRITICAL" -> repo.alerts.count { it.severity == AlertSeverity.CRITICAL }
          "WARNINGS" -> repo.alerts.count { it.severity == AlertSeverity.WARNING }
          "INFO" -> repo.alerts.count { it.severity == AlertSeverity.INFO }
          else -> repo.alerts.size
        }

        Surface(
          color = if (isSelected) AccentPureWhite else SurfaceContainerLow,
          shape = RoundedCornerShape(4.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) AccentPureWhite else GlassBorder),
          modifier = Modifier.clickable { selectedCategory = category }
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
          ) {
            Text(
              text = "$category ($count)",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                letterSpacing = 1.sp,
                fontSize = 9.5.sp,
                color = if (isSelected) CanvasBackground else TextMuted
              )
            )
          }
        }
      }
    }

    // Alerts Feed List
    if (filteredAlerts.isEmpty()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = AccentWarmTitanium, modifier = Modifier.size(44.dp))
          Spacer(modifier = Modifier.height(12.dp))
          Text(text = "All perimeter defenses secure. No active threat flags.", style = EditorialItalicSubtitle.copy(color = TextMuted))
        }
      }
    } else {
      LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
      ) {
        items(filteredAlerts, key = { it.id }) { alert ->
          val isCritical = alert.severity == AlertSeverity.CRITICAL
          val isWarning = alert.severity == AlertSeverity.WARNING

          Surface(
            color = if (isCritical) RedErrorContainer.copy(alpha = 0.18f) else CardBackground,
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(
              1.dp,
              if (isCritical) RedError.copy(alpha = 0.5f) else if (isWarning) OrangeWarning.copy(alpha = 0.35f) else GlassBorder
            ),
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
                  PulseDot(
                    color = if (isCritical) RedError else if (isWarning) OrangeWarning else AccentPureWhite,
                    sizeDp = 6
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                      fontWeight = FontWeight.Bold,
                      color = if (isCritical) RedError else TextOnSurface
                    )
                  )
                }

                Text(
                  text = alert.timestamp,
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 10.sp)
                )
              }

              Text(
                text = "${alert.deviceName} // ${alert.description}",
                style = MaterialTheme.typography.bodySmall.copy(
                  fontFamily = FontFamily.Monospace,
                  color = TextOnSurfaceVariant,
                  fontSize = 11.sp
                )
              )

              HorizontalDivider(color = GlassBorder)

              // Actions
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "INCIDENT ID // ${alert.id}",
                  style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextUltraMuted, letterSpacing = 1.sp, fontSize = 9.sp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Button(
                    onClick = {
                      repo.selectedDeviceId = alert.deviceId
                      repo.currentScreen = NavScreen.DEVICE_DETAILS
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh, contentColor = TextOnSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                  ) {
                    Text(text = "INSPECT", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontSize = 9.sp))
                  }

                  if (isCritical) {
                    Button(
                      onClick = { repo.lockDevice(alert.deviceId) },
                      colors = ButtonDefaults.buttonColors(containerColor = RedErrorContainer, contentColor = Color.White),
                      shape = RoundedCornerShape(4.dp),
                      modifier = Modifier.height(28.dp),
                      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) {
                      Text(text = "LOCK NODE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp, fontSize = 9.sp))
                    }
                  }

                  OutlinedButton(
                    onClick = { repo.resolveAlert(alert.id) },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted),
                    border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                  ) {
                    Text(text = "ACKNOWLEDGE", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontSize = 9.sp))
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
