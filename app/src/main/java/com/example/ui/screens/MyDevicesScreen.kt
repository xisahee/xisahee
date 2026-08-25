package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.Device
import com.example.data.models.DeviceStatus
import com.example.data.models.DeviceType
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun MyDevicesScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  var selectedFilter by remember { mutableStateOf("ALL") }
  var searchQuery by remember { mutableStateOf("") }
  var isGridView by remember { mutableStateOf(true) }

  var deviceToWipe by remember { mutableStateOf<Device?>(null) }
  var wipeConfirmPasskey by remember { mutableStateOf("") }

  val filteredDevices = repo.devices.filter { dev ->
    val matchesFilter = when (selectedFilter) {
      "PHONES" -> dev.type == DeviceType.PHONE
      "LAPTOPS" -> dev.type == DeviceType.LAPTOP
      "TABLETS" -> dev.type == DeviceType.TABLET
      "VEHICLES" -> dev.type == DeviceType.VEHICLE
      "DRONES" -> dev.type == DeviceType.DRONE
      else -> true
    }
    val matchesSearch = dev.name.contains(searchQuery, ignoreCase = true) ||
      dev.assetTag.contains(searchQuery, ignoreCase = true) ||
      dev.model.contains(searchQuery, ignoreCase = true)
    matchesFilter && matchesSearch
  }

  Box(modifier = modifier.fillMaxSize().background(CanvasBackground)) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
      // Header & Quick Action Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
      ) {
        Column {
          Text(
            text = "REGISTRY ARCHIVE // NODE INDEX",
            style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Endpoint Fleet Inventory",
            style = MaterialTheme.typography.headlineLarge.copy(
              fontWeight = FontWeight.Black,
              color = TextOnSurface
            )
          )
          Text(
            text = "${repo.devices.size} total endpoints registered under encrypted hardware keys",
            style = EditorialItalicSubtitle.copy(color = TextMuted)
          )
        }

        Button(
          onClick = { repo.currentScreen = NavScreen.DEVICE_PAIRING },
          colors = ButtonDefaults.buttonColors(
            containerColor = AccentPureWhite,
            contentColor = CanvasBackground
          ),
          shape = RoundedCornerShape(4.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
          modifier = Modifier.height(36.dp)
        ) {
          Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "PAIR NEW ENDPOINT",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp)
          )
        }
      }

      // Filter Tabs & View Toggle
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Filter pills
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("ALL", "PHONES", "LAPTOPS", "TABLETS", "VEHICLES", "DRONES").forEach { filter ->
            val isSelected = selectedFilter == filter
            Surface(
              color = if (isSelected) AccentPureWhite else SurfaceContainerLow,
              shape = RoundedCornerShape(4.dp),
              border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (isSelected) AccentPureWhite else GlassBorder
              ),
              modifier = Modifier.clickable { selectedFilter = filter }
            ) {
              Text(
                text = filter,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                  letterSpacing = 1.2.sp,
                  fontSize = 9.sp,
                  color = if (isSelected) CanvasBackground else TextMuted
                ),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }
          }
        }

        // View Mode Toggle
        Surface(
          color = SurfaceContainerLow,
          shape = RoundedCornerShape(4.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
        ) {
          Row(modifier = Modifier.padding(2.dp)) {
            IconButton(
              onClick = { isGridView = true },
              modifier = Modifier.size(30.dp)
            ) {
              Icon(
                imageVector = Icons.Default.GridView,
                contentDescription = "Grid View",
                tint = if (isGridView) AccentPureWhite else TextMuted,
                modifier = Modifier.size(16.dp)
              )
            }
            IconButton(
              onClick = { isGridView = false },
              modifier = Modifier.size(30.dp)
            ) {
              Icon(
                imageVector = Icons.Default.List,
                contentDescription = "List View",
                tint = if (!isGridView) AccentPureWhite else TextMuted,
                modifier = Modifier.size(16.dp)
              )
            }
          }
        }
      }

      // Device List / Grid
      if (filteredDevices.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = Icons.Default.DevicesOther, contentDescription = null, tint = TextMuted, modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = "NO ENDPOINTS MATCHING CRITERIA",
              style = EditorialEyebrowStyle.copy(color = TextMuted)
            )
          }
        }
      } else {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 340.dp),
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          items(filteredDevices, key = { it.id }) { device ->
            DeviceCardItem(
              device = device,
              repo = repo,
              onSelect = {
                repo.selectedDeviceId = device.id
                repo.currentScreen = NavScreen.DEVICE_DETAILS
              },
              onLiveTrack = {
                repo.selectedDeviceId = device.id
                repo.currentScreen = NavScreen.LIVE_TRACKING
              },
              onWipe = { deviceToWipe = device }
            )
          }
        }
      }
    }

    // Wipe Confirmation Modal
    if (deviceToWipe != null) {
      AlertDialog(
        onDismissRequest = { deviceToWipe = null },
        containerColor = SurfaceDark,
        shape = RoundedCornerShape(4.dp),
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = RedError, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "EXECUTE ZERO-FILL WIPE",
              style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = RedError
              )
            )
          }
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "WARNING: This will initiate a NIST 800-88 cryptographic shred on ${deviceToWipe?.name} (${deviceToWipe?.assetTag}). All filesystem blocks will be permanently zeroed.",
              style = MaterialTheme.typography.bodyMedium.copy(color = TextOnSurface)
            )
            Text(
              text = "Type operator passkey to confirm:",
              style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
            OutlinedTextField(
              value = wipeConfirmPasskey,
              onValueChange = { wipeConfirmPasskey = it },
              singleLine = true,
              placeholder = { Text("CONFIRM-WIPE") },
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RedError,
                unfocusedBorderColor = OutlineVariant,
                focusedTextColor = TextOnSurface,
                unfocusedTextColor = TextOnSurface
              ),
              modifier = Modifier.fillMaxWidth()
            )
          }
        },
        confirmButton = {
          Button(
            onClick = {
              deviceToWipe?.let { repo.wipeDevice(it.id) }
              deviceToWipe = null
              wipeConfirmPasskey = ""
            },
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RedError, contentColor = CanvasBackground)
          ) {
            Text(text = "CONFIRM CRYPTOGRAPHIC WIPE", fontWeight = FontWeight.Black, letterSpacing = 1.sp)
          }
        },
        dismissButton = {
          OutlinedButton(
            onClick = { deviceToWipe = null },
            shape = RoundedCornerShape(4.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium)
          ) {
            Text(text = "Cancel", style = MaterialTheme.typography.labelSmall)
          }
        }
      )
    }
  }
}

@Composable
fun DeviceCardItem(
  device: Device,
  repo: TraceXRepository,
  onSelect: () -> Unit,
  onLiveTrack: () -> Unit,
  onWipe: () -> Unit,
  modifier: Modifier = Modifier
) {
  val icon = when (device.type) {
    DeviceType.PHONE -> Icons.Default.PhoneIphone
    DeviceType.LAPTOP -> Icons.Default.LaptopMac
    DeviceType.TABLET -> Icons.Default.TabletMac
    DeviceType.VEHICLE -> Icons.Default.DirectionsCar
    DeviceType.DRONE -> Icons.Default.Flight
    DeviceType.IOT -> Icons.Default.Sensors
  }

  Surface(
    color = CardBackground,
    shape = RoundedCornerShape(4.dp),
    border = androidx.compose.foundation.BorderStroke(
      1.dp,
      if (device.status == DeviceStatus.CRITICAL_BREACH) RedError.copy(alpha = 0.6f) else GlassBorder
    ),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Header: Icon + Name + StatusBadge
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(SurfaceContainerHigh)
              .border(1.dp, GlassBorderMedium, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = if (device.status == DeviceStatus.CRITICAL_BREACH) RedError else AccentPureWhite,
              modifier = Modifier.size(18.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = device.name,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = TextOnSurface)
            )
            Text(
              text = device.assetTag,
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                letterSpacing = 1.sp,
                color = AccentWarmTitanium
              )
            )
          }
        }
        StatusBadge(status = device.status)
      }

      // SIM Swap Warning Banner if active
      if (device.simChangeDetected) {
        Surface(
          color = RedErrorContainer.copy(alpha = 0.15f),
          shape = RoundedCornerShape(4.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, RedError.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
          ) {
            Icon(imageVector = Icons.Default.SimCardAlert, contentDescription = null, tint = RedError, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "UNAUTHORIZED SIM HOT-SWAP DETECTED",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = RedError,
                letterSpacing = 1.sp,
                fontSize = 9.sp
              )
            )
          }
        }
      }

      // Specs
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "MODEL", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.sp))
          Text(text = device.model, style = MaterialTheme.typography.labelSmall.copy(color = TextOnSurface, fontSize = 10.sp), maxLines = 1)
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "LOCATION", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.sp))
          Text(text = device.locationName, style = MaterialTheme.typography.labelSmall.copy(color = TextOnSurface, fontSize = 10.sp), maxLines = 1)
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "IP ADDRESS", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.sp))
          Text(text = device.ipAddress, style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = AccentWarmTitanium, fontSize = 10.sp))
        }
      }

      // Battery Status
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = "BATTERY", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, fontSize = 9.sp))
          Text(
            text = "${device.batteryLevel}%",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 9.sp,
              color = if (device.batteryLevel < 20) RedError else AccentPureWhite
            )
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
          progress = { device.batteryLevel / 100f },
          color = if (device.batteryLevel < 20) RedError else AccentPureWhite,
          trackColor = SurfaceContainerHigh,
          modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp))
        )
      }

      HorizontalDivider(color = GlassBorder)

      // Quick Actions Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Button(
          onClick = onLiveTrack,
          colors = ButtonDefaults.buttonColors(
            containerColor = AccentPureWhite,
            contentColor = CanvasBackground
          ),
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.weight(1f).height(32.dp),
          contentPadding = PaddingValues(0.dp)
        ) {
          Icon(imageVector = Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(13.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "TRACK", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp))
        }

        OutlinedButton(
          onClick = onSelect,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = TextOnSurface),
          border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.weight(1f).height(32.dp),
          contentPadding = PaddingValues(0.dp)
        ) {
          Text(text = "DOSSIER", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp))
        }

        // Lock Toggle Icon Button
        IconButton(
          onClick = {
            if (device.isLocked) repo.unlockDevice(device.id) else repo.lockDevice(device.id)
          },
          modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceContainerHigh)
            .border(1.dp, if (device.isLocked) OrangeWarning else GlassBorderMedium, RoundedCornerShape(4.dp))
        ) {
          Icon(
            imageVector = if (device.isLocked) Icons.Default.LockOpen else Icons.Default.Lock,
            contentDescription = "Lock Toggle",
            tint = if (device.isLocked) OrangeWarning else TextOnSurfaceVariant,
            modifier = Modifier.size(14.dp)
          )
        }

        // Ring Sonic Beacon
        IconButton(
          onClick = { repo.ringDevice(device.id) },
          modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceContainerHigh)
            .border(1.dp, GlassBorderMedium, RoundedCornerShape(4.dp))
        ) {
          Icon(
            imageVector = Icons.Default.VolumeUp,
            contentDescription = "Ring Device",
            tint = AccentPureWhite,
            modifier = Modifier.size(14.dp)
          )
        }

        // Wipe Button
        IconButton(
          onClick = onWipe,
          modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SurfaceContainerHigh)
            .border(1.dp, RedError.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
        ) {
          Icon(
            imageVector = Icons.Default.DeleteForever,
            contentDescription = "Wipe",
            tint = RedError,
            modifier = Modifier.size(14.dp)
          )
        }
      }
    }
  }
}

