package com.example.data.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.data.models.*

class TraceXRepository {

  var isAuthenticated by mutableStateOf(true) // Default authenticated for fast preview, can log out/lock
  var operatorProfile by mutableStateOf(OperatorProfile())

  var currentScreen by mutableStateOf(NavScreen.DASHBOARD)
  var selectedDeviceId by mutableStateOf("DEV-01")

  // Toast/Notification banner state
  var currentToastMessage by mutableStateOf<String?>(null)

  fun showToast(message: String) {
    currentToastMessage = message
  }

  fun clearToast() {
    currentToastMessage = null
  }

  val devices = mutableStateListOf(
    Device(
      id = "DEV-01",
      assetTag = "TRCX-PH-0922A",
      name = "Alpha Sec-Phone",
      model = "iPhone 15 Pro Max (Encrypted OS)",
      osVersion = "TraceX OS 18.2.1-SEC",
      type = DeviceType.PHONE,
      status = DeviceStatus.ONLINE,
      batteryLevel = 88,
      isCharging = false,
      lastActive = "Just now",
      locationName = "London, UK (Westminster Central)",
      latitude = 51.5074,
      longitude = -0.1278,
      ipAddress = "192.168.4.102",
      macAddress = "48:2C:6A:11:BF:90",
      wifiSsid = "TRACEX-SECURE-MESH-5G",
      cellularNetwork = "Vodafone UK 5G Ultra",
      simImsi = "234-15-098234110",
      simIccid = "894411002938472619",
      simCarrier = "Vodafone Global Secure",
      simChangeDetected = false,
      isLocked = false,
      isWiped = false,
      isBiometricProtected = true,
      isGpsHighAccuracy = true,
      autoReplyEnabled = true
    ),
    Device(
      id = "DEV-02",
      assetTag = "TRCX-MAC-8992A",
      name = "Field Workstation Pro",
      model = "MacBook Pro 16\" M3 Max",
      osVersion = "macOS Sequoia 15.3 (Hardened)",
      type = DeviceType.LAPTOP,
      status = DeviceStatus.ONLINE,
      batteryLevel = 94,
      isCharging = true,
      lastActive = "2m ago",
      locationName = "Canary Wharf Tech Hub, London",
      latitude = 51.5055,
      longitude = -0.0208,
      ipAddress = "10.14.88.23",
      macAddress = "AC:DE:48:99:34:E1",
      wifiSsid = "TRACEX-HQ-FIBER",
      cellularNetwork = "EE Enterprise 5G",
      simImsi = "234-30-583920194",
      simIccid = "894430119283746510",
      simCarrier = "EE UK Cyber Guard",
      simChangeDetected = false,
      isLocked = false,
      isWiped = false,
      isBiometricProtected = true,
      isGpsHighAccuracy = true,
      autoReplyEnabled = true
    ),
    Device(
      id = "DEV-03",
      assetTag = "TRCX-TAB-4401X",
      name = "Exec Tactical Tab 01",
      model = "iPad Pro 13\" (M4 Cellular)",
      osVersion = "iPadOS 18.2 Secured",
      type = DeviceType.TABLET,
      status = DeviceStatus.CRITICAL_BREACH,
      batteryLevel = 14,
      isCharging = false,
      lastActive = "12m ago",
      locationName = "Heathrow Perimeter (Restricted Zone)",
      latitude = 51.4700,
      longitude = -0.4543,
      ipAddress = "172.16.9.44",
      macAddress = "90:B1:34:FE:82:11",
      wifiSsid = "AIRPORT-GUEST (UNTRUSTED)",
      cellularNetwork = "O2 UK Roaming",
      simImsi = "234-10-994827163",
      simIccid = "894410992837465190",
      simCarrier = "O2 High-Priority",
      simChangeDetected = true,
      isLocked = false,
      isWiped = false,
      isBiometricProtected = true,
      isGpsHighAccuracy = true,
      autoReplyEnabled = true
    ),
    Device(
      id = "DEV-04",
      assetTag = "TRCX-FLEET-TR99",
      name = "Rapid Response Unit TR-99",
      model = "Autonomous Fleet Transponder v3",
      osVersion = "Embedded RTOS v5.1",
      type = DeviceType.VEHICLE,
      status = DeviceStatus.ONLINE,
      batteryLevel = 100,
      isCharging = true,
      lastActive = "10s ago",
      locationName = "M25 Orbital Express (Speed 92 km/h)",
      latitude = 51.5200,
      longitude = -0.2100,
      ipAddress = "192.168.10.5",
      macAddress = "3C:52:82:01:A9:44",
      wifiSsid = "TRACEX-FLEET-MESH",
      cellularNetwork = "Starlink SatLink Direct",
      simImsi = "901-01-000293811",
      simIccid = "899010001928374652",
      simCarrier = "Global Iridium M2M",
      simChangeDetected = false,
      isLocked = false,
      isWiped = false,
      isBiometricProtected = false,
      isGpsHighAccuracy = true,
      autoReplyEnabled = false
    ),
    Device(
      id = "DEV-05",
      assetTag = "TRCX-DRONE-X01",
      name = "SkyEye Recon Drone 04",
      model = "DJI Matrice 350 RTK Secure",
      osVersion = "DroneGuard Firmware 9.4",
      type = DeviceType.DRONE,
      status = DeviceStatus.OFFLINE,
      batteryLevel = 3,
      isCharging = false,
      lastActive = "4h ago",
      locationName = "Docking Bay 03 (Standby Mode)",
      latitude = 51.5300,
      longitude = -0.0900,
      ipAddress = "10.0.99.12",
      macAddress = "70:EE:50:88:99:AA",
      wifiSsid = "TRACEX-BASE-STATION",
      cellularNetwork = "No Carrier Signal",
      simImsi = "234-20-112233445",
      simIccid = "894420112233445566",
      simCarrier = "Three UK Satellite",
      simChangeDetected = false,
      isLocked = true,
      isWiped = false,
      isBiometricProtected = false,
      isGpsHighAccuracy = false,
      autoReplyEnabled = false
    )
  )

  val alerts = mutableStateListOf(
    Alert(
      id = "ALT-901",
      deviceId = "DEV-03",
      deviceName = "Exec Tactical Tab 01",
      title = "CRITICAL: Geo-Fence Perimeter Breach",
      description = "Device crossed unauthorized perimeter at Heathrow Outbound Zone. SIM card swap also detected.",
      timestamp = "12m ago",
      severity = AlertSeverity.CRITICAL,
      type = AlertType.GEOFENCE_BREACH
    ),
    Alert(
      id = "ALT-902",
      deviceId = "DEV-03",
      deviceName = "Exec Tactical Tab 01",
      title = "SIM Card Hot-Swap Detected",
      description = "Original SIM ICCID 894410... replaced with untrusted foreign subscriber identity.",
      timestamp = "14m ago",
      severity = AlertSeverity.CRITICAL,
      type = AlertType.SIM_SWAP
    ),
    Alert(
      id = "ALT-903",
      deviceId = "DEV-03",
      deviceName = "Exec Tactical Tab 01",
      title = "Battery Level Critical (<15%)",
      description = "Battery dropped to 14%. Power saver throttling GPS beacon frequency to 60s.",
      timestamp = "22m ago",
      severity = AlertSeverity.WARNING,
      type = AlertType.LOW_BATTERY
    ),
    Alert(
      id = "ALT-904",
      deviceId = "DEV-01",
      deviceName = "Alpha Sec-Phone",
      title = "AES-256 Master Key Rotated",
      description = "Scheduled military-grade key rotation completed successfully without handshake degradation.",
      timestamp = "2h ago",
      severity = AlertSeverity.INFO,
      type = AlertType.ENCRYPTION_ROTATION
    )
  )

  val locationHistoryWaypoints = mutableStateListOf(
    LocationWaypoint("WP-1", "09:00 AM", 51.5074, -0.1278, "Command HQ Westminster (Departure)", 0, 3, 24, true),
    LocationWaypoint("WP-2", "09:45 AM", 51.5150, -0.1420, "Waypoint Alpha - Mayfair Checkpoint", 34, 4, 32, false),
    LocationWaypoint("WP-3", "10:30 AM", 51.5055, -0.0208, "Canary Wharf Sector 4 Data Center", 0, 2, 18, true),
    LocationWaypoint("WP-4", "12:15 PM", 51.5080, -0.0760, "Tower Bridge Transit Corridor", 48, 5, 29, false),
    LocationWaypoint("WP-5", "02:30 PM", 51.5200, -0.2100, "Notting Hill Safehouse Relay", 0, 3, 40, true),
    LocationWaypoint("WP-6", "03:45 PM", 51.4700, -0.4543, "Heathrow Perimeter Sector West", 72, 6, 82, true)
  )

  val backups = mutableStateListOf(
    BackupRecord("BKP-001", "Full Terminal Snapshot #84", "Alpha Sec-Phone", "Today, 10:30 AM", "3h ago", "1.2 GB", BackupStatus.ENCRYPTED, "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"),
    BackupRecord("BKP-002", "Dossier & Mesh Logs Archive", "Field Workstation Pro", "Yesterday, 18:00", "1d ago", "4.8 GB", BackupStatus.COMPLETED, "7f83b1657ff1fc53b92dc18148a1d65dfc2d4b1fa3d677284addd200126d9069"),
    BackupRecord("BKP-003", "Cryptographic Keystore Delta", "Exec Tactical Tab 01", "24 Feb 2026", "2d ago", "340 MB", BackupStatus.ENCRYPTED, "185f8db32271fe25f561a6fc938b2e264306ec304eda518007d1764826381969"),
    BackupRecord("BKP-004", "Fleet Telemetry Blackbox Dump", "Rapid Response Unit TR-99", "20 Feb 2026", "5d ago", "8.1 GB", BackupStatus.COMPLETED, "bc67540232490b4d45be7e57c6b9076fa9be7db8754be0037a3c3c7e7ddcb40e")
  )

  var autoReplyRule by mutableStateOf(
    AutoReplyRule(
      id = "RULE-01",
      isMasterEnabled = true,
      targetDeviceId = "DEV-01",
      targetDeviceName = "Alpha Sec-Phone",
      messageTemplate = "SECURITY ALERT: {Device_ID} breach detected at coordinates {Location}. Terminal is remote locked. Contact Command immediately.",
      triggerGeofenceBreach = true,
      triggerSimChange = true,
      triggerLowBattery = false,
      replyCount24h = 42
    )
  )

  val autoReplyLogs = mutableStateListOf(
    AutoReplyLog("LOG-101", "Exec Tactical Tab 01", "SIM CHANGE", "SMS dispatched to emergency contact +44 7700 900123: SIM hot-swap breach.", "12m ago", "DELIVERED"),
    AutoReplyLog("LOG-102", "Exec Tactical Tab 01", "GEOFENCE", "Broadcast alert: Device entered unauthorized perimeter at Heathrow Outbound.", "14m ago", "DELIVERED"),
    AutoReplyLog("LOG-103", "Alpha Sec-Phone", "LOW BATT", "Low battery telemetry beacon sent to centralized dashboard relay.", "1h ago", "DELIVERED"),
    AutoReplyLog("LOG-104", "Field Workstation Pro", "SIM CHANGE", "SIM validation check successful. Automated handshake acknowledged.", "5h ago", "DELIVERED")
  )

  // Actions
  fun getSelectedDevice(): Device {
    return devices.firstOrNull { it.id == selectedDeviceId } ?: devices[0]
  }

  fun lockDevice(id: String) {
    val index = devices.indexOfFirst { it.id == id }
    if (index >= 0) {
      devices[index] = devices[index].copy(isLocked = true, status = DeviceStatus.LOCKED)
      showToast("REMOTE LOCK ENGAGED: Terminal ${devices[index].assetTag} locked.")
    }
  }

  fun unlockDevice(id: String) {
    val index = devices.indexOfFirst { it.id == id }
    if (index >= 0) {
      devices[index] = devices[index].copy(isLocked = false, status = DeviceStatus.ONLINE)
      showToast("TERMINAL UNLOCKED: Biometric passcode cleared for ${devices[index].name}.")
    }
  }

  fun wipeDevice(id: String) {
    val index = devices.indexOfFirst { it.id == id }
    if (index >= 0) {
      devices[index] = devices[index].copy(isWiped = true, status = DeviceStatus.OFFLINE)
      showToast("CRITICAL WIPE EXECUTED: All partition blocks zeroed on ${devices[index].assetTag}.")
    }
  }

  fun ringDevice(id: String) {
    val d = devices.firstOrNull { it.id == id }
    showToast("SONIC BEACON ACTIVATED: Emitting 105dB high-frequency alarm on ${d?.name ?: "device"}.")
  }

  fun toggleSimChange(id: String, detected: Boolean) {
    val index = devices.indexOfFirst { it.id == id }
    if (index >= 0) {
      devices[index] = devices[index].copy(simChangeDetected = detected)
      showToast(if (detected) "SIM HOT-SWAP FLAG ACTIVE" else "SIM Diagnostics verified and cleared.")
    }
  }

  fun createBackup(name: String, deviceName: String) {
    val newId = "BKP-${System.currentTimeMillis().toString().takeLast(4)}"
    val newRecord = BackupRecord(
      id = newId,
      name = if (name.isBlank()) "Snapshot #$newId" else name,
      deviceName = deviceName,
      timestamp = "Just now",
      timeAgo = "1m ago",
      sizeFormatted = "2.1 GB",
      status = BackupStatus.ENCRYPTED,
      sha256Hash = "4f53cda18c2baa0c0354bb5f9a3ecbe5ed12ab4d8e11ba873c2f11161202b945"
    )
    backups.add(0, newRecord)
    showToast("SECURE BACKUP COMPLETE: $name encrypted with AES-GCM-256.")
  }

  fun deleteBackup(id: String) {
    backups.removeAll { it.id == id }
    showToast("BACKUP PURGED: Cryptographic shredding completed.")
  }

  fun restoreBackup(id: String) {
    val b = backups.firstOrNull { it.id == id }
    showToast("RESTORE INITIALIZED: Deploying snapshot ${b?.name ?: id} to endpoint.")
  }

  fun resolveAlert(id: String) {
    val index = alerts.indexOfFirst { it.id == id }
    if (index >= 0) {
      alerts[index] = alerts[index].copy(isResolved = true)
      showToast("ALERT RESOLVED: Threat entry acknowledged.")
    }
  }

  fun clearAllAlerts() {
    alerts.clear()
    showToast("SECURITY FEED CLEARED: All threat alerts acknowledged.")
  }

  fun simulateThreatAlert() {
    val newAlert = Alert(
      id = "ALT-${System.currentTimeMillis().toString().takeLast(3)}",
      deviceId = "DEV-01",
      deviceName = "Alpha Sec-Phone",
      title = "UNAUTHORIZED DEBUG PROBE DETECTED",
      description = "Hardware JTAG interface probe detected via physical Lightning/USB-C port.",
      timestamp = "Just now",
      severity = AlertSeverity.CRITICAL,
      type = AlertType.TAMPER
    )
    alerts.add(0, newAlert)
    showToast("🚨 CRITICAL THREAT DETECTED: Hardware Tamper Attempt!")
  }

  fun pairDevice(code: String, name: String, type: DeviceType) {
    val newId = "DEV-0${devices.size + 1}"
    val newDev = Device(
      id = newId,
      assetTag = "TRCX-${type.name.take(3)}-${code.replace("-", "")}",
      name = if (name.isBlank()) "Paired Node $code" else name,
      model = "Encrypted Hardware Unit ($code)",
      osVersion = "TraceX OS 19.0.0-SEC",
      type = type,
      status = DeviceStatus.ONLINE,
      batteryLevel = 100,
      isCharging = false,
      lastActive = "Just now",
      locationName = "Local Station (Grid Node 7)",
      latitude = 51.5074 + (Math.random() - 0.5) * 0.05,
      longitude = -0.1278 + (Math.random() - 0.5) * 0.05,
      ipAddress = "192.168.4.150",
      macAddress = "FA:90:33:12:88:C1",
      wifiSsid = "TRACEX-SECURE-MESH-5G",
      cellularNetwork = "5G Mesh Active",
      simImsi = "234-99-998877665",
      simIccid = "894499001122334455",
      simCarrier = "Mesh Satellite Direct",
      simChangeDetected = false,
      isLocked = false,
      isWiped = false,
      isBiometricProtected = true,
      isGpsHighAccuracy = true,
      autoReplyEnabled = true
    )
    devices.add(newDev)
    selectedDeviceId = newId
    showToast("DEVICE PAIRED: Endpoint ${newDev.name} registered to secure network.")
  }
}
