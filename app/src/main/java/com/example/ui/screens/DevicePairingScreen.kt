package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.DeviceType
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.theme.*

@Composable
fun DevicePairingScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  var pairingCode by remember { mutableStateOf("842-109") }
  var deviceAlias by remember { mutableStateOf("Tactical Recon Unit 07") }
  var selectedType by remember { mutableStateOf(DeviceType.PHONE) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(18.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.Bottom
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(
          onClick = { repo.currentScreen = NavScreen.MY_DEVICES },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = TextOnSurface),
          border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
          shape = RoundedCornerShape(4.dp),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          modifier = Modifier.height(34.dp)
        ) {
          Icon(imageVector = Icons.Default.ArrowBack, contentDescription = null, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(text = "FLEET", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
          Text(
            text = "HARDWARE ONBOARDING // PROTOCOL 09",
            style = EditorialEyebrowStyle.copy(color = TextUltraMuted)
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Enroll New Endpoint",
            style = MaterialTheme.typography.headlineMedium.copy(
              fontWeight = FontWeight.Black,
              color = TextOnSurface
            )
          )
        }
      }

      Surface(
        color = SurfaceContainerLow,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
          PulseDot(color = AccentPureWhite, sizeDp = 6)
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "SCANNING MESH",
            style = MaterialTheme.typography.labelSmall.copy(
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp,
              color = TextOnSurface,
              fontSize = 9.5.sp
            )
          )
        }
      }
    }

    // Main Pairing Card
    Surface(
      color = CardBackground,
      shape = RoundedCornerShape(4.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 620.dp)
    ) {
      Column(
        modifier = Modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
      ) {
        // Radar scanning graphic
        Box(
          modifier = Modifier
            .size(130.dp)
            .clip(CircleShape)
            .background(SurfaceContainerLowest)
            .border(1.dp, GlassBorder, CircleShape),
          contentAlignment = Alignment.Center
        ) {
          PairingRadarAnimation(modifier = Modifier.fillMaxSize())
          Icon(
            imageVector = Icons.Default.Sensors,
            contentDescription = null,
            tint = AccentPureWhite,
            modifier = Modifier.size(32.dp)
          )
        }

        Text(
          text = "Awaiting Proximity Handshake",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextOnSurface)
        )
        Text(
          text = "Enter the 6-digit cryptographic PIN on the target hardware or scan the QR telemetry channel.",
          style = EditorialItalicSubtitle.copy(color = TextMuted, textAlign = TextAlign.Center)
        )

        // Glowing 6-Digit Code
        Surface(
          color = SurfaceContainerLowest,
          shape = RoundedCornerShape(4.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, AccentPureWhite),
          modifier = Modifier.padding(vertical = 6.dp)
        ) {
          Text(
            text = pairingCode,
            style = MonospaceCodeLarge.copy(
              color = AccentPureWhite,
              letterSpacing = 8.sp,
              textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp)
          )
        }

        // Countdown Timer Bar
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(text = "KEY VALIDITY", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = TextMuted, letterSpacing = 1.sp, fontSize = 9.sp))
            Text(text = "04:18 REMAINING", style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, color = AccentPureWhite, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, fontSize = 9.sp))
          }
          Spacer(modifier = Modifier.height(6.dp))
          LinearProgressIndicator(
            progress = { 0.86f },
            color = AccentPureWhite,
            trackColor = SurfaceContainerLowest,
            modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(1.dp))
          )
        }

        HorizontalDivider(color = GlassBorder)

        // Endpoint Alias
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "ENDPOINT ALIAS",
            style = EditorialEyebrowStyle.copy(color = TextOnSurface)
          )
          Spacer(modifier = Modifier.height(6.dp))
          OutlinedTextField(
            value = deviceAlias,
            onValueChange = { deviceAlias = it },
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

        // Device Type Selector
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "HARDWARE FORM FACTOR",
            style = EditorialEyebrowStyle.copy(color = TextOnSurface)
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            listOf(DeviceType.PHONE, DeviceType.LAPTOP, DeviceType.TABLET, DeviceType.VEHICLE, DeviceType.DRONE).forEach { type ->
              val isSelected = selectedType == type
              Surface(
                color = if (isSelected) AccentPureWhite else SurfaceContainerLow,
                shape = RoundedCornerShape(4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) AccentPureWhite else GlassBorder),
                modifier = Modifier
                  .weight(1f)
                  .clickable { selectedType = type }
              ) {
                Text(
                  text = type.name.take(4),
                  style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp,
                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                    color = if (isSelected) CanvasBackground else TextMuted,
                    textAlign = TextAlign.Center
                  ),
                  modifier = Modifier.padding(vertical = 8.dp)
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Pair & Enroll Action
        Button(
          onClick = {
            repo.pairDevice(pairingCode, deviceAlias, selectedType)
            repo.currentScreen = NavScreen.DASHBOARD
          },
          colors = ButtonDefaults.buttonColors(containerColor = AccentPureWhite, contentColor = CanvasBackground),
          shape = RoundedCornerShape(4.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
        ) {
          Icon(imageVector = Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = "PAIR & ENROLL HARDWARE", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black, letterSpacing = 1.sp))
        }
      }
    }
  }
}

@Composable
fun PairingRadarAnimation(modifier: Modifier = Modifier) {
  val infiniteTransition = rememberInfiniteTransition(label = "pairingRadar")
  val radiusAnim by infiniteTransition.animateFloat(
    initialValue = 10f,
    targetValue = 65f,
    animationSpec = infiniteRepeatable(animation = tween(2000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
    label = "radius"
  )
  val alphaAnim by infiniteTransition.animateFloat(
    initialValue = 0.6f,
    targetValue = 0.0f,
    animationSpec = infiniteRepeatable(animation = tween(2000, easing = LinearEasing), repeatMode = RepeatMode.Restart),
    label = "alpha"
  )

  Canvas(modifier = modifier) {
    val center = Offset(size.width / 2f, size.height / 2f)
    drawCircle(
      color = AccentPureWhite.copy(alpha = alphaAnim),
      radius = radiusAnim.dp.toPx(),
      center = center,
      style = Stroke(1.dp.toPx())
    )
  }
}
