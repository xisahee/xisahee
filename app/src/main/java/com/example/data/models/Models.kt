package com.example.data.models

enum class DeviceType {
  PHONE, LAPTOP, TABLET, VEHICLE, DRONE, IOT
}

enum class DeviceStatus {
  ONLINE, OFFLINE, WARNING, CRITICAL_BREACH, LOCKED
}

enum class AlertSeverity {
  CRITICAL, WARNING, INFO
}

enum class AlertType {
  GEOFENCE_BREACH, SIM_SWAP, LOW_BATTERY, UNKNOWN_IP, TAMPER, ENCRYPTION_ROTATION
}

enum class BackupStatus {
  COMPLETED, ENCRYPTED, IN_PROGRESS, FAILED
}

data class Device(
  val id: String,
  val assetTag: String,
  val name: String,
  val model: String,
  val osVersion: String,
  val type: DeviceType,
  val status: DeviceStatus,
  val batteryLevel: Int,
  val isCharging: Boolean = false,
  val lastActive: String,
  val locationName: String,
  val latitude: Double,
  val longitude: Double,
  val ipAddress: String,
  val macAddress: String,
  val wifiSsid: String,
  val cellularNetwork: String,
  val simImsi: String,
  val simIccid: String,
  val simCarrier: String,
  val simChangeDetected: Boolean = false,
  val isLocked: Boolean = false,
  val isWiped: Boolean = false,
  val isBiometricProtected: Boolean = true,
  val isGpsHighAccuracy: Boolean = true,
  val autoReplyEnabled: Boolean = true
)

data class Alert(
  val id: String,
  val deviceId: String,
  val deviceName: String,
  val title: String,
  val description: String,
  val timestamp: String,
  val severity: AlertSeverity,
  val type: AlertType,
  val isResolved: Boolean = false
)

data class LocationWaypoint(
  val id: String,
  val timeFormatted: String,
  val latitude: Double,
  val longitude: Double,
  val locationName: String,
  val speedKmh: Int,
  val accuracyMeters: Int,
  val elevationMeters: Int,
  val isKeyStop: Boolean = false
)

data class BackupRecord(
  val id: String,
  val name: String,
  val deviceName: String,
  val timestamp: String,
  val timeAgo: String,
  val sizeFormatted: String,
  val status: BackupStatus,
  val sha256Hash: String
)

data class AutoReplyRule(
  val id: String,
  val isMasterEnabled: Boolean,
  val targetDeviceId: String,
  val targetDeviceName: String,
  val messageTemplate: String,
  val triggerGeofenceBreach: Boolean,
  val triggerSimChange: Boolean,
  val triggerLowBattery: Boolean,
  val replyCount24h: Int
)

data class AutoReplyLog(
  val id: String,
  val deviceName: String,
  val triggerType: String,
  val messageContent: String,
  val timestamp: String,
  val status: String
)

data class OperatorProfile(
  val operatorId: String = "OP-7734-ALPHA",
  val alias: String = "Commander Sterling",
  val clearanceLevel: String = "LEVEL 5 - TOP SECRET",
  val email: String = "operator-alpha@tracex.mil",
  val activeSessionCount: Int = 4,
  val terminalVersion: String = "v4.12.09-stable",
  val is2FaEnabled: Boolean = true,
  val telemetryEnabled: Boolean = true,
  val dataRetentionDays: Int = 90,
  val accentColorHex: Long = 0xFF00E5FF
)

enum class NavScreen(val title: String) {
  LOGIN("Operator Auth"),
  DASHBOARD("Command Center"),
  MY_DEVICES("Endpoint Fleet"),
  DEVICE_DETAILS("Device Dossier"),
  LIVE_TRACKING("Live Tracking"),
  LOCATION_HISTORY("Location History"),
  BACKUP_RECOVERY("Vault & Backups"),
  AUTO_REPLY("Auto Reply Rule"),
  ALERTS("Threat Alerts"),
  SETTINGS("Terminal Settings"),
  DEVICE_PAIRING("Pair Endpoint"),
  NETWORK_INFO("Mesh Network"),
  SIM_INFO("SIM Diagnostics")
}
