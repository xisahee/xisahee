package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.models.AutoReplyLog
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.theme.*

@Composable
fun AutoReplyScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  var isMasterEnabled by remember { mutableStateOf(repo.autoReplyRule.isMasterEnabled) }
  var messageText by remember { mutableStateOf(repo.autoReplyRule.messageTemplate) }
  var triggerGeofence by remember { mutableStateOf(repo.autoReplyRule.triggerGeofenceBreach) }
  var triggerSim by remember { mutableStateOf(repo.autoReplyRule.triggerSimChange) }
  var triggerBattery by remember { mutableStateOf(repo.autoReplyRule.triggerLowBattery) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header & Master Switch
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Column {
        Text(
          text = "TELEMETRY AUTOMATION // DISPATCH PROTOCOLS",
          style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Automated Response",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Black,
            color = TextOnSurface
          )
        )
        Text(
          text = "Autonomous incident SMS & satellite broadcast triggers",
          style = EditorialItalicSubtitle.copy(color = TextMuted)
        )
      }

      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = if (isMasterEnabled) "DISPATCHER ACTIVE" else "DISPATCHER PAUSED",
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = if (isMasterEnabled) AccentPureWhite else TextMuted
          )
        )
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
          checked = isMasterEnabled,
          onCheckedChange = {
            isMasterEnabled = it
            repo.showToast(if (it) "AUTO REPLY RULE ACTIVATED" else "AUTO REPLY DISPATCHER PAUSED")
          },
          colors = SwitchDefaults.colors(
            checkedThumbColor = AccentPureWhite,
            checkedTrackColor = SurfaceContainerHigh,
            uncheckedThumbColor = TextMuted,
            uncheckedTrackColor = SurfaceContainerLowest
          )
        )
      }
    }

    // Main 2-Column Config Layout
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Left Column: Template Editor & Dynamic Tokens
      Surface(
        color = CardBackground,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
        modifier = Modifier.weight(1f)
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "01", style = ArchivalIndexStamp.copy(color = TextUltraMuted))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "OUTBOUND MESSAGE TEMPLATE",
              style = EditorialEyebrowStyle.copy(color = TextOnSurface)
            )
          }

          HorizontalDivider(color = GlassBorder)

          // Preset Chips
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("BREACH ALERT", "LOST DEVICE", "EMERGENCY RELAY").forEach { preset ->
              Surface(
                color = SurfaceContainerLow,
                shape = RoundedCornerShape(4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.clickable {
                  messageText = when (preset) {
                    "BREACH ALERT" -> "ALERT: {Device_ID} breach at coordinates {Location}. Terminal locked. Contact HQ."
                    "LOST DEVICE" -> "DEVICE SECURED: {Device_ID} is in lost mode. Return to command center."
                    else -> "EMERGENCY BROADCAST: {Device_ID} beacon fired at {Time}. Position {Location}."
                  }
                }
              ) {
                Text(
                  text = preset,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    letterSpacing = 0.8.sp,
                    color = AccentPureWhite
                  ),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }

          // Template Textarea
          OutlinedTextField(
            value = messageText,
            onValueChange = { messageText = it },
            minLines = 4,
            maxLines = 6,
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = AccentPureWhite,
              unfocusedBorderColor = GlassBorderMedium,
              focusedTextColor = TextOnSurface,
              unfocusedTextColor = TextOnSurface
            ),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.fillMaxWidth()
          )

          // Token Insert Chips
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "INSERT DYNAMIC TELEMETRY TAGS:",
              style = EditorialEyebrowStyle.copy(color = TextMuted, fontSize = 9.sp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf("{Device_ID}", "{Location}", "{Time}", "{Battery_Level}").forEach { tag ->
                Surface(
                  color = SurfaceContainerHigh,
                  shape = RoundedCornerShape(3.dp),
                  border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
                  modifier = Modifier.clickable {
                    messageText = "$messageText $tag"
                  }
                ) {
                  Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontFamily = FontFamily.Monospace,
                      fontSize = 9.5.sp,
                      color = TextOnSurface,
                      fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                  )
                }
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "${messageText.length} / 160 SMS Characters",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.5.sp)
            )

            Button(
              onClick = { repo.showToast("AUTO REPLY TEMPLATE SAVED & ARMED") },
              colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground),
              shape = RoundedCornerShape(4.dp),
              modifier = Modifier.height(32.dp),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
            ) {
              Text(text = "SAVE TEMPLATE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp, fontSize = 9.sp))
            }
          }
        }
      }

      // Right Column: Trigger Rules Checklist
      Surface(
        color = CardBackground,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
        modifier = Modifier.weight(1f)
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "02", style = ArchivalIndexStamp.copy(color = TextUltraMuted))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "AUTONOMOUS TRIGGER CONDITIONS",
              style = EditorialEyebrowStyle.copy(color = TextOnSurface)
            )
          }

          HorizontalDivider(color = GlassBorder)

          // Trigger 1: Geofence Breach
          TriggerToggleRow(
            title = "Geofence Perimeter Breach",
            subtitle = "Fire broadcast when node leaves authorized safe sector",
            isChecked = triggerGeofence,
            onCheckedChange = { triggerGeofence = it }
          )

          // Trigger 2: SIM Swap
          TriggerToggleRow(
            title = "SIM Card Hot-Swap Detected",
            subtitle = "Fire emergency SMS to backup contact upon ICCID mismatch",
            isChecked = triggerSim,
            onCheckedChange = { triggerSim = it }
          )

          // Trigger 3: Low Battery
          TriggerToggleRow(
            title = "Critical Low Battery (<15%)",
            subtitle = "Transmit final precision coordinates prior to shutdown",
            isChecked = triggerBattery,
            onCheckedChange = { triggerBattery = it }
          )

          HorizontalDivider(color = GlassBorder)

          // Quick 24h Telemetry Stats
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "24H DISPATCH COUNTER",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, letterSpacing = 0.8.sp, fontSize = 9.sp)
            )
            Text(
              text = "42 Replies Sent (100% Success)",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = GreenSuccess, fontSize = 9.5.sp)
            )
          }
        }
      }
    }

    // Historical Auto Reply Log Feed
    Surface(
      color = CardBackground,
      shape = RoundedCornerShape(4.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "03", style = ArchivalIndexStamp.copy(color = TextUltraMuted))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "RECENT OUTBOUND DISPATCH LEDGER",
              style = EditorialEyebrowStyle.copy(color = TextOnSurface)
            )
          }
          Text(
            text = "4 Log Entries",
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.5.sp)
          )
        }

        HorizontalDivider(color = GlassBorder)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          repo.autoReplyLogs.forEach { log ->
            Surface(
              color = SurfaceContainerLow,
              shape = RoundedCornerShape(4.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                  Surface(
                    color = when (log.triggerType) {
                      "SIM CHANGE" -> RedErrorContainer.copy(alpha = 0.4f)
                      "GEOFENCE" -> OrangeWarningContainer.copy(alpha = 0.4f)
                      else -> SurfaceContainerHigh
                    },
                    shape = RoundedCornerShape(3.dp),
                    border = androidx.compose.foundation.BorderStroke(
                      1.dp,
                      when (log.triggerType) {
                        "SIM CHANGE" -> RedError
                        "GEOFENCE" -> OrangeWarning
                        else -> GlassBorderMedium
                      }
                    )
                  ) {
                    Text(
                      text = log.triggerType,
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = when (log.triggerType) {
                          "SIM CHANGE" -> RedError
                          "GEOFENCE" -> OrangeWarning
                          else -> TextOnSurface
                        }
                      ),
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(10.dp))
                  Column {
                    Text(
                      text = log.deviceName,
                      style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextOnSurface)
                    )
                    Text(
                      text = log.messageContent,
                      style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.5.sp),
                      maxLines = 1
                    )
                  }
                }

                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = log.timestamp,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextUltraMuted, fontSize = 9.5.sp)
                  )
                  Text(
                    text = log.status,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = GreenSuccess, fontSize = 9.5.sp)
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

@Composable
fun TriggerToggleRow(
  title: String,
  subtitle: String,
  isChecked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextOnSurface)
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.5.sp)
      )
    }
    Switch(
      checked = isChecked,
      onCheckedChange = onCheckedChange,
      colors = SwitchDefaults.colors(
        checkedThumbColor = AccentPureWhite,
        checkedTrackColor = SurfaceContainerHigh,
        uncheckedThumbColor = TextMuted,
        uncheckedTrackColor = SurfaceContainerLowest
      )
    )
  }
}
