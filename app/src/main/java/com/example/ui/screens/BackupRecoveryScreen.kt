package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import com.example.data.models.BackupRecord
import com.example.data.models.BackupStatus
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.theme.*

@Composable
fun BackupRecoveryScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  var isPasskeyVisible by remember { mutableStateOf(false) }
  var recoveryPasskey by remember { mutableStateOf("TX-89A2-BC45-DF71-E099") }

  var showCreateModal by remember { mutableStateOf(false) }
  var newBackupName by remember { mutableStateOf("") }
  var backupTargetDevice by remember { mutableStateOf("Alpha Sec-Phone") }

  var showRestoreConfirmModal by remember { mutableStateOf<BackupRecord?>(null) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header & Create Backup Button
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Column {
        Text(
          text = "ENCRYPTED VAULT // ARCHIVAL IMAGES",
          style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = "Backup & Recovery",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Black,
            color = TextOnSurface
          )
        )
        Text(
          text = "Zero-trust encrypted snapshots & bare-metal endpoint recovery",
          style = EditorialItalicSubtitle.copy(color = TextMuted)
        )
      }

      Button(
        onClick = { showCreateModal = true },
        colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.height(34.dp)
      ) {
        Icon(imageVector = Icons.Default.AddModerator, contentDescription = null, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = "CREATE LOCAL SNAPSHOT", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp))
      }
    }

    // Top Cards: Master Recovery Passkey & Storage Capacity
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Recovery Passkey Card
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
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(text = "01", style = ArchivalIndexStamp.copy(color = TextUltraMuted))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "MASTER RECOVERY PASSKEY",
                style = EditorialEyebrowStyle.copy(color = TextOnSurface)
              )
            }
            IconButton(
              onClick = { isPasskeyVisible = !isPasskeyVisible },
              modifier = Modifier.size(24.dp)
            ) {
              Icon(
                imageVector = if (isPasskeyVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                contentDescription = "Toggle Visibility",
                tint = TextMuted,
                modifier = Modifier.size(15.dp)
              )
            }
          }

          // Passkey Display Box
          Surface(
            color = SurfaceContainerLowest,
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = if (isPasskeyVisible) recoveryPasskey else "••••-••••-••••-••••-••••",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.Bold,
                  color = AccentPureWhite,
                  letterSpacing = 2.sp
                )
              )
              IconButton(
                onClick = { repo.showToast("PASSKEY COPIED TO SECURE CLIPBOARD") },
                modifier = Modifier.size(22.dp)
              ) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", tint = AccentPureWhite, modifier = Modifier.size(13.dp))
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = { repo.showToast("DOWNLOADED: master-recovery-key.pem") },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = TextOnSurface),
              border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
              shape = RoundedCornerShape(4.dp),
              modifier = Modifier.weight(1f).height(30.dp),
              contentPadding = PaddingValues(0.dp)
            ) {
              Text(text = "DOWNLOAD .PEM", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontSize = 9.sp))
            }
            OutlinedButton(
              onClick = {
                val rand = (1000..9999).random()
                recoveryPasskey = "TX-99A1-CC88-EE$rand-K001"
                repo.showToast("NEW RECOVERY PASSKEY GENERATED")
              },
              colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted),
              border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
              shape = RoundedCornerShape(4.dp),
              modifier = Modifier.weight(1f).height(30.dp),
              contentPadding = PaddingValues(0.dp)
            ) {
              Text(text = "REGENERATE KEY", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontSize = 9.sp))
            }
          }
        }
      }

      // Storage Utilization Card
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
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(text = "02", style = ArchivalIndexStamp.copy(color = TextUltraMuted))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "VAULT CAPACITY UTILIZATION",
                style = EditorialEyebrowStyle.copy(color = TextOnSurface)
              )
            }
            Text(
              text = "14.4 GB / 20.0 GB",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                color = AccentWarmTitanium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                fontSize = 10.sp
              )
            )
          }

          LinearProgressIndicator(
            progress = { 0.72f },
            color = AccentPureWhite,
            trackColor = SurfaceContainerLowest,
            modifier = Modifier
              .fillMaxWidth()
              .height(4.dp)
              .clip(RoundedCornerShape(1.dp))
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "Hardware Encryption: AES-256-GCM",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, letterSpacing = 0.8.sp, fontSize = 9.sp)
            )
            Text(
              text = "4 Total Snapshots",
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, letterSpacing = 0.8.sp, fontSize = 9.sp)
            )
          }
        }
      }
    }

    // Backup History List
    Surface(
      color = CardBackground,
      shape = RoundedCornerShape(4.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(18.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(text = "03", style = ArchivalIndexStamp.copy(color = TextUltraMuted))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "SNAPSHOT ARCHIVES & CRYPTOGRAPHIC LEDGER",
            style = EditorialEyebrowStyle.copy(color = TextOnSurface)
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = GlassBorder)
        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          items(repo.backups, key = { it.id }) { bkp ->
            Surface(
              color = SurfaceContainerLow,
              shape = RoundedCornerShape(4.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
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
                  Box(
                    modifier = Modifier
                      .size(34.dp)
                      .clip(RoundedCornerShape(4.dp))
                      .background(SurfaceContainerLowest)
                      .border(1.dp, GlassBorder, RoundedCornerShape(4.dp)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(imageVector = Icons.Default.Inventory2, contentDescription = null, tint = AccentPureWhite, modifier = Modifier.size(16.dp))
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text(
                        text = bkp.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextOnSurface)
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Surface(
                        color = SurfaceContainerHigh,
                        shape = RoundedCornerShape(3.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium)
                      ) {
                        Text(
                          text = "AES-256",
                          style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentPureWhite
                          ),
                          modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                      }
                    }
                    Text(
                      text = "${bkp.deviceName} • ${bkp.timestamp} (${bkp.timeAgo}) • Size: ${bkp.sizeFormatted}",
                      style = MaterialTheme.typography.bodySmall.copy(color = TextMuted, fontSize = 10.5.sp)
                    )
                    Text(
                      text = "SHA: ${bkp.sha256Hash.take(16)}...",
                      style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextUltraMuted, fontSize = 9.5.sp)
                    )
                  }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Button(
                    onClick = { showRestoreConfirmModal = bkp },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.height(28.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                  ) {
                    Icon(imageVector = Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "RESTORE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp, fontSize = 9.sp))
                  }

                  IconButton(
                    onClick = { repo.deleteBackup(bkp.id) },
                    modifier = Modifier.size(28.dp)
                  ) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete", tint = RedError, modifier = Modifier.size(15.dp))
                  }
                }
              }
            }
          }
        }
      }
    }

    // Modal: Create New Backup
    if (showCreateModal) {
      AlertDialog(
        onDismissRequest = { showCreateModal = false },
        containerColor = CanvasBackground,
        shape = RoundedCornerShape(4.dp),
        title = {
          Text(
            text = "CREATE LOCAL SNAPSHOT",
            style = EditorialEyebrowStyle.copy(color = TextOnSurface)
          )
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = "Enter snapshot label and select target node for hardware dump:", style = MaterialTheme.typography.bodySmall.copy(color = TextMuted))
            OutlinedTextField(
              value = newBackupName,
              onValueChange = { newBackupName = it },
              placeholder = { Text("Snapshot Alpha-01") },
              label = { Text("Backup Label") },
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
        },
        confirmButton = {
          Button(
            onClick = {
              repo.createBackup(newBackupName, backupTargetDevice)
              showCreateModal = false
              newBackupName = ""
            },
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground)
          ) {
            Text(text = "START ENCRYPTION", fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          OutlinedButton(
            onClick = { showCreateModal = false },
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
          ) {
            Text(text = "Cancel", color = TextMuted)
          }
        }
      )
    }

    // Modal: Restore Confirmation
    if (showRestoreConfirmModal != null) {
      val bkp = showRestoreConfirmModal!!
      AlertDialog(
        onDismissRequest = { showRestoreConfirmModal = null },
        containerColor = CanvasBackground,
        shape = RoundedCornerShape(4.dp),
        title = {
          Text(
            text = "RESTORE SNAPSHOT ${bkp.id}",
            style = EditorialEyebrowStyle.copy(color = TextOnSurface)
          )
        },
        text = {
          Text(
            text = "Are you sure you want to deploy snapshot '${bkp.name}' to ${bkp.deviceName}? This will overwrite transient state and verify keystore signatures.",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextOnSurface)
          )
        },
        confirmButton = {
          Button(
            onClick = {
              repo.restoreBackup(bkp.id)
              showRestoreConfirmModal = null
            },
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground)
          ) {
            Text(text = "CONFIRM RESTORE", fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          OutlinedButton(
            onClick = { showRestoreConfirmModal = null },
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
          ) {
            Text(text = "Cancel", color = TextMuted)
          }
        }
      )
    }
  }
}
