package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.DeviceStatus
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.theme.*

@Composable
fun StatusBadge(
  status: DeviceStatus,
  modifier: Modifier = Modifier
) {
  val (color, bgColor, text) = when (status) {
    DeviceStatus.ONLINE -> Triple(GreenSuccess, Color(0x1A00E676), "ONLINE")
    DeviceStatus.OFFLINE -> Triple(TextMuted, Color(0x1AFFFFFF), "OFFLINE")
    DeviceStatus.CRITICAL_BREACH -> Triple(RedError, Color(0x26FF5252), "BREACH")
    DeviceStatus.WARNING -> Triple(OrangeWarning, Color(0x26FFAB40), "WARNING")
    DeviceStatus.LOCKED -> Triple(OrangeWarning, Color(0x26FFAB40), "LOCKED")
  }

  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val alpha by infiniteTransition.animateFloat(
    initialValue = 0.4f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(900, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulseAlpha"
  )

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier
      .clip(RoundedCornerShape(4.dp))
      .background(bgColor)
      .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
      .padding(horizontal = 8.dp, vertical = 3.dp)
  ) {
    Box(
      modifier = Modifier
        .size(6.dp)
        .clip(CircleShape)
        .background(if (status == DeviceStatus.CRITICAL_BREACH) color.copy(alpha = alpha) else color)
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = text,
      color = color,
      style = MaterialTheme.typography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
        fontSize = 9.sp
      )
    )
  }
}

@Composable
fun PulseDot(
  color: Color = AccentPureWhite,
  sizeDp: Int = 8,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "pulseDot")
  val scale by infiniteTransition.animateFloat(
    initialValue = 0.8f,
    targetValue = 1.4f,
    animationSpec = infiniteRepeatable(
      animation = tween(1100, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "scale"
  )

  Box(contentAlignment = Alignment.Center, modifier = modifier.size((sizeDp * 1.6).dp)) {
    Box(
      modifier = Modifier
        .size((sizeDp * scale).dp)
        .clip(CircleShape)
        .background(color.copy(alpha = 0.2f))
    )
    Box(
      modifier = Modifier
        .size(sizeDp.dp)
        .clip(CircleShape)
        .background(color)
    )
  }
}

@Composable
fun TopNavigationBar(
  repo: TraceXRepository,
  onOpenDrawer: () -> Unit,
  modifier: Modifier = Modifier
) {
  val unreadAlerts = repo.alerts.count { !it.isResolved }

  Surface(
    color = CanvasBackground,
    modifier = modifier
      .fillMaxWidth()
      .height(64.dp)
      .border(1.dp, GlassBorder)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp)
    ) {
      // Left: Drawer Toggle & Brand Title
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onOpenDrawer,
          modifier = Modifier
            .size(38.dp)
            .border(1.dp, GlassBorder, RoundedCornerShape(6.dp))
        ) {
          Icon(
            imageVector = Icons.Default.Menu,
            contentDescription = "Menu",
            tint = AccentPureWhite,
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(SurfaceContainerHigh)
              .border(1.dp, GlassBorderMedium, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Shield,
              contentDescription = null,
              tint = AccentPureWhite,
              modifier = Modifier.size(18.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "TRACEX",
                style = MaterialTheme.typography.titleMedium.copy(
                  fontWeight = FontWeight.Black,
                  letterSpacing = 2.5.sp,
                  color = TextOnSurface
                )
              )
              Spacer(modifier = Modifier.width(8.dp))
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(3.dp))
                  .background(Color(0x1AFFFFFF))
                  .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(3.dp))
                  .padding(horizontal = 5.dp, vertical = 2.dp)
              ) {
                Text(
                  text = "EDITION IV",
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    color = AccentWarmTitanium
                  )
                )
              }
            }
            Text(
              text = "TERMINAL // ${repo.currentScreen.title.uppercase()}",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                letterSpacing = 1.2.sp,
                color = TextMuted
              )
            )
          }
        }
      }

      // Middle: Search Field with Architectural Precision
      Box(
        modifier = Modifier
          .widthIn(max = 320.dp)
          .height(36.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(SurfaceContainerLow)
          .border(1.dp, GlassBorder, RoundedCornerShape(6.dp))
          .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(
            imageVector = Icons.Default.Search,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(15.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "SEARCH REGISTRY / NODES...",
            style = MaterialTheme.typography.bodySmall.copy(
              fontFamily = FontFamily.Monospace,
              fontSize = 11.sp,
              letterSpacing = 1.sp,
              color = TextMuted
            )
          )
        }
      }

      // Right: Actions & Archival Operator Tag
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        // High Contrast Minimalist Pair Button
        Button(
          onClick = { repo.currentScreen = NavScreen.DEVICE_PAIRING },
          colors = ButtonDefaults.buttonColors(
            containerColor = AccentPureWhite,
            contentColor = CanvasBackground
          ),
          shape = RoundedCornerShape(4.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
          modifier = Modifier.height(32.dp)
        ) {
          Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = "PAIR NODE",
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = FontWeight.Black,
              letterSpacing = 1.sp
            )
          )
        }

        // Alerts Action Icon with Archival Border
        IconButton(
          onClick = { repo.currentScreen = NavScreen.ALERTS },
          modifier = Modifier
            .size(34.dp)
            .border(1.dp, GlassBorder, RoundedCornerShape(6.dp))
        ) {
          Box(contentAlignment = Alignment.TopEnd) {
            Icon(
              imageVector = Icons.Default.Notifications,
              contentDescription = "Alerts",
              tint = if (unreadAlerts > 0) RedError else TextOnSurfaceVariant,
              modifier = Modifier.size(18.dp)
            )
            if (unreadAlerts > 0) {
              Box(
                modifier = Modifier
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(RedError)
                  .border(1.dp, CanvasBackground, CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = unreadAlerts.toString(),
                  color = CanvasBackground,
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp, fontWeight = FontWeight.Black)
                )
              }
            }
          }
        }

        // Operator Profile Pill
        Surface(
          color = SurfaceContainerHigh,
          shape = RoundedCornerShape(4.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
          modifier = Modifier
            .clickable { repo.currentScreen = NavScreen.SETTINGS }
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Box(
              modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(AccentPureWhite),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "α",
                color = CanvasBackground,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp)
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "OP-ALPHA",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = TextOnSurface
              )
            )
          }
        }
      }
    }
  }
}

@Composable
fun SideNavigationDrawerContent(
  repo: TraceXRepository,
  onCloseDrawer: () -> Unit,
  modifier: Modifier = Modifier
) {
  val navItems = listOf(
    Triple(NavScreen.DASHBOARD, Icons.Default.Dashboard, "DASHBOARD"),
    Triple(NavScreen.MY_DEVICES, Icons.Default.Devices, "ALL DEVICES"),
    Triple(NavScreen.LIVE_TRACKING, Icons.Default.GpsFixed, "LIVE TRACKING"),
    Triple(NavScreen.LOCATION_HISTORY, Icons.Default.Timeline, "GEO HISTORY"),
    Triple(NavScreen.BACKUP_RECOVERY, Icons.Default.Storage, "VAULT BACKUP"),
    Triple(NavScreen.AUTO_REPLY, Icons.Default.QuestionAnswer, "AUTO RESPONDER"),
    Triple(NavScreen.ALERTS, Icons.Default.Warning, "THREAT ALERTS"),
    Triple(NavScreen.DEVICE_PAIRING, Icons.Default.QrCodeScanner, "PAIRING PROTOCOL"),
    Triple(NavScreen.NETWORK_INFO, Icons.Default.Wifi, "NETWORK TELEMETRY"),
    Triple(NavScreen.SIM_INFO, Icons.Default.SimCard, "CELLULAR / SIM"),
    Triple(NavScreen.SETTINGS, Icons.Default.Settings, "TERMINAL CONFIG")
  )

  Surface(
    color = SurfaceDark,
    modifier = modifier
      .width(280.dp)
      .fillMaxHeight()
      .border(1.dp, GlassBorder)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(20.dp),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      Column {
        // Brand Header
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(SurfaceContainerHigh)
                .border(1.dp, GlassBorderMedium, RoundedCornerShape(6.dp)),
              contentAlignment = Alignment.Center
            ) {
              Icon(imageVector = Icons.Default.Shield, contentDescription = null, tint = AccentPureWhite, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "TRACEX // SEC",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black, letterSpacing = 2.sp, color = TextOnSurface)
              )
              Text(
                text = "SYSTEM READY // V4.12",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 9.sp, letterSpacing = 1.sp, color = TextMuted)
              )
            }
          }
          IconButton(
            onClick = onCloseDrawer,
            modifier = Modifier.size(28.dp).border(1.dp, GlassBorder, RoundedCornerShape(4.dp))
          ) {
            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextMuted, modifier = Modifier.size(14.dp))
          }
        }

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider(color = GlassBorder)
        Spacer(modifier = Modifier.height(16.dp))

        // Section Eyebrow
        Text(
          text = "NAVIGATION DIRECTORY",
          style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Navigation Items
        navItems.forEach { (screen, icon, label) ->
          val isSelected = repo.currentScreen == screen
          val unreadCount = if (screen == NavScreen.ALERTS) repo.alerts.count { !it.isResolved } else 0

          Surface(
            color = if (isSelected) AccentPureWhite else Color.Transparent,
            shape = RoundedCornerShape(4.dp),
            border = if (!isSelected) androidx.compose.foundation.BorderStroke(1.dp, Color.Transparent) else null,
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 2.dp)
              .clickable {
                repo.currentScreen = screen
                onCloseDrawer()
              }
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = icon,
                  contentDescription = label,
                  tint = if (isSelected) CanvasBackground else TextOnSurfaceVariant,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                    letterSpacing = 1.2.sp,
                    color = if (isSelected) CanvasBackground else TextOnSurface
                  )
                )
              }
              if (unreadCount > 0) {
                Box(
                  modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isSelected) CanvasBackground else RedError)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                  Text(
                    text = unreadCount.toString(),
                    color = if (isSelected) AccentPureWhite else CanvasBackground,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black)
                  )
                }
              }
            }
          }
        }
      }

      // Bottom Operator Lock Terminal
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(6.dp))
          .background(SurfaceContainerLow)
          .border(1.dp, GlassBorder, RoundedCornerShape(6.dp))
          .padding(12.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          PulseDot(color = GreenSuccess, sizeDp = 6)
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(
              text = "OPERATOR : OP-ALPHA",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = TextOnSurface
              )
            )
            Text(
              text = "CLEARANCE // LEVEL 5",
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 1.sp,
                color = TextMuted
              )
            )
          }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
          onClick = {
            repo.isAuthenticated = false
            repo.currentScreen = NavScreen.LOGIN
            repo.showToast("TERMINAL LOCKED: Authentication required.")
            onCloseDrawer()
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = SurfaceContainerHigh,
            contentColor = RedError
          ),
          border = androidx.compose.foundation.BorderStroke(1.dp, RedError.copy(alpha = 0.4f)),
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier.fillMaxWidth().height(32.dp),
          contentPadding = PaddingValues(0.dp)
        ) {
          Icon(imageVector = Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(13.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "LOCK TERMINAL",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.2.sp
            )
          )
        }
      }
    }
  }
}

@Composable
fun TraceXToastBanner(
  message: String?,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier
) {
  AnimatedVisibility(
    visible = message != null,
    enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
    exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
    modifier = modifier
  ) {
    if (message != null) {
      Surface(
        color = SurfaceContainerHigh,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
        shadowElevation = 8.dp,
        modifier = Modifier
          .padding(16.dp)
          .fillMaxWidth()
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = null,
              tint = AccentPureWhite,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = message,
              style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp,
                color = TextOnSurface
              )
            )
          }
          IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Dismiss",
              tint = TextMuted,
              modifier = Modifier.size(14.dp)
            )
          }
        }
      }
    }
  }
}

