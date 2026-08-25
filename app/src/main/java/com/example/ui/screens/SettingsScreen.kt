package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  var alias by remember { mutableStateOf(repo.operatorProfile.alias) }
  var email by remember { mutableStateOf(repo.operatorProfile.email) }
  var is2Fa by remember { mutableStateOf(repo.operatorProfile.is2FaEnabled) }
  var isTelemetry by remember { mutableStateOf(repo.operatorProfile.telemetryEnabled) }
  var retentionDays by remember { mutableStateOf(repo.operatorProfile.dataRetentionDays) }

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
          text = "OPERATOR ENVIRONMENT // SYSTEM PREFERENCES",
          style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Terminal Configuration",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Black,
            color = TextOnSurface
          )
        )
        Text(
          text = "Operator credentials, encryption parameters, and mesh policies",
          style = EditorialItalicSubtitle.copy(color = TextMuted)
        )
      }

      Button(
        onClick = {
          repo.operatorProfile = repo.operatorProfile.copy(
            alias = alias,
            email = email,
            is2FaEnabled = is2Fa,
            telemetryEnabled = isTelemetry,
            dataRetentionDays = retentionDays
          )
          repo.showToast("SETTINGS SAVED & CRYPTOGRAPHICALLY COMMITTED")
        },
        colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.height(34.dp)
      ) {
        Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "SAVE CONFIGURATION", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp))
      }
    }

    // 2 Column Layout
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Left Column: Operator Profile & Key Management
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        DetailCard(indexTag = "01", title = "OPERATOR CREDENTIALS", icon = Icons.Default.Badge) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(SurfaceContainerHigh)
                  .border(1.dp, GlassBorderMedium, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center
              ) {
                Text(text = "OP", color = TextOnSurface, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(text = repo.operatorProfile.operatorId, style = MaterialTheme.typography.titleSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = TextOnSurface))
                Text(text = repo.operatorProfile.clearanceLevel, style = MaterialTheme.typography.labelSmall.copy(color = GreenSuccess, fontWeight = FontWeight.Bold, fontSize = 10.sp))
              }
            }

            HorizontalDivider(color = GlassBorder)

            OutlinedTextField(
              value = alias,
              onValueChange = { alias = it },
              label = { Text("Operator Alias", style = MaterialTheme.typography.labelSmall) },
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

            OutlinedTextField(
              value = email,
              onValueChange = { email = it },
              label = { Text("Secure Relay Email", style = MaterialTheme.typography.labelSmall) },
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
        }

        DetailCard(indexTag = "02", title = "HARDWARE KEYSTORE & ENCRYPTION", icon = Icons.Default.VpnKey) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DossierSpecRow("Cipher Standard", "AES-256-GCM / SHA-512")
            DossierSpecRow("FIDO2 / WebAuthn", if (is2Fa) "ACTIVE // ENFORCED" else "OPTIONAL")
            DossierSpecRow("Keystore Rotation", "Every 30 Days (Automated)")

            Spacer(modifier = Modifier.height(4.dp))
            Button(
              onClick = { repo.showToast("AES-256 MASTER KEYS ROTATED SUCCESSFULLY") },
              colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh, contentColor = TextOnSurface),
              border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
              shape = RoundedCornerShape(4.dp),
              modifier = Modifier.fillMaxWidth().height(34.dp)
            ) {
              Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(13.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = "FORCE KEYSTORE ROTATION NOW", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp, fontSize = 9.sp))
            }
          }
        }
      }

      // Right Column: Privacy & Terminal Options
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        DetailCard(indexTag = "03", title = "PRIVACY & RETENTION POLICY", icon = Icons.Default.PrivacyTip) {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(text = "Encrypted Telemetry Streaming", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextOnSurface))
                Text(text = "Stream real-time GPS & battery status to centralized dashboard", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.5.sp))
              }
              Switch(
                checked = isTelemetry,
                onCheckedChange = { isTelemetry = it },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = AccentPureWhite,
                  checkedTrackColor = SurfaceContainerHigh,
                  uncheckedThumbColor = TextMuted,
                  uncheckedTrackColor = SurfaceContainerLowest
                )
              )
            }

            HorizontalDivider(color = GlassBorder)

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(text = "Two-Factor Hardware Authentication", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextOnSurface))
                Text(text = "Require YubiKey or biometric FIDO2 on command unlock", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.5.sp))
              }
              Switch(
                checked = is2Fa,
                onCheckedChange = { is2Fa = it },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = AccentPureWhite,
                  checkedTrackColor = SurfaceContainerHigh,
                  uncheckedThumbColor = TextMuted,
                  uncheckedTrackColor = SurfaceContainerLowest
                )
              )
            }

            HorizontalDivider(color = GlassBorder)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = "DATA RETENTION WINDOW: $retentionDays DAYS",
                style = EditorialEyebrowStyle.copy(color = TextOnSurface, fontSize = 9.sp)
              )
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(30, 60, 90, 180).forEach { days ->
                  val isSelected = retentionDays == days
                  Surface(
                    color = if (isSelected) AccentPureWhite else SurfaceContainerLow,
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) AccentPureWhite else GlassBorder),
                    modifier = Modifier
                      .weight(1f)
                      .clickable { retentionDays = days }
                  ) {
                    Text(
                      text = "$days D",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal,
                        color = if (isSelected) CanvasBackground else TextMuted
                      ),
                      modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                  }
                }
              }
            }
          }
        }

        DetailCard(indexTag = "04", title = "SYSTEM DIAGNOSTICS & VERSION", icon = Icons.Default.Info) {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DossierSpecRow("Core Build", "TraceX SecOps v4.12.09-archival")
            DossierSpecRow("Kernel Integrity", "100% (Verified)")
            DossierSpecRow("Active Grid Nodes", "${repo.devices.size} Nodes")
            DossierSpecRow("Security Level", "MIL-SPEC ZERO TRUST")

            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
              onClick = {
                repo.isAuthenticated = false
                repo.currentScreen = NavScreen.LOGIN
                repo.showToast("SESSION TERMINATED: Operator logged out.")
              },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = RedError),
              border = androidx.compose.foundation.BorderStroke(1.dp, RedError.copy(alpha = 0.5f)),
              shape = RoundedCornerShape(4.dp),
              modifier = Modifier.fillMaxWidth().height(34.dp)
            ) {
              Icon(imageVector = Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(13.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(text = "TERMINATE SESSION & LOGOUT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 0.8.sp, fontSize = 9.sp))
            }
          }
        }
      }
    }
  }
}
