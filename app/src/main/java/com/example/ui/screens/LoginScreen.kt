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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.PulseDot
import com.example.ui.theme.*

@Composable
fun LoginScreen(
  repo: TraceXRepository,
  modifier: Modifier = Modifier
) {
  var operatorId by remember { mutableStateOf("OP-7734-ALPHA") }
  var accessKey by remember { mutableStateOf("••••••••••••") }
  var isPasswordVisible by remember { mutableStateOf(false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(CanvasBackground)
      .padding(20.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 420.dp)
        .verticalScroll(rememberScrollState())
    ) {
      // Status header indicator
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
          .clip(RoundedCornerShape(4.dp))
          .background(SurfaceContainerLow)
          .border(1.dp, GlassBorder, RoundedCornerShape(4.dp))
          .padding(horizontal = 12.dp, vertical = 6.dp)
      ) {
        PulseDot(color = GreenSuccess, sizeDp = 6)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "TERMINAL ONLINE // PROTOCOL SEC-441",
          style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = TextMuted,
            fontSize = 9.sp
          )
        )
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Main Login Card
      Surface(
        color = CardBackground,
        shape = RoundedCornerShape(4.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorder),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(24.dp)
        ) {
          // Icon badge
          Box(
            modifier = Modifier
              .size(52.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(SurfaceContainerHigh)
              .border(1.dp, GlassBorderMedium, RoundedCornerShape(4.dp)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Security,
              contentDescription = null,
              tint = AccentPureWhite,
              modifier = Modifier.size(28.dp)
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = "TraceX Terminal",
            style = MaterialTheme.typography.headlineMedium.copy(
              fontWeight = FontWeight.Black,
              color = TextOnSurface,
              letterSpacing = 1.sp
            )
          )

          Text(
            text = "Command Center & Fleet Telemetry System",
            style = EditorialItalicSubtitle.copy(
              color = TextMuted,
              textAlign = TextAlign.Center,
              fontSize = 12.sp
            )
          )

          Spacer(modifier = Modifier.height(20.dp))
          HorizontalDivider(color = GlassBorder)
          Spacer(modifier = Modifier.height(20.dp))

          // Operator ID Input
          Column(modifier = Modifier.fillMaxWidth()) {
            Text(
              text = "OPERATOR IDENTIFIER",
              style = EditorialEyebrowStyle.copy(
                color = TextOnSurface,
                fontSize = 9.sp
              )
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
              value = operatorId,
              onValueChange = { operatorId = it },
              singleLine = true,
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Badge,
                  contentDescription = null,
                  tint = TextMuted,
                  modifier = Modifier.size(16.dp)
                )
              },
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceContainerLow,
                unfocusedContainerColor = SurfaceContainerLow,
                focusedBorderColor = AccentPureWhite,
                unfocusedBorderColor = GlassBorderMedium,
                focusedTextColor = TextOnSurface,
                unfocusedTextColor = TextOnSurface
              ),
              shape = RoundedCornerShape(4.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Security Passkey Input
          Column(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "ACCESS PASSKEY",
                style = EditorialEyebrowStyle.copy(
                  color = TextOnSurface,
                  fontSize = 9.sp
                )
              )
              Text(
                text = "Clearance L5",
                style = MaterialTheme.typography.labelSmall.copy(
                  fontFamily = FontFamily.Monospace,
                  color = TextUltraMuted,
                  fontSize = 9.5.sp
                )
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
              value = accessKey,
              onValueChange = { accessKey = it },
              singleLine = true,
              visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
              leadingIcon = {
                Icon(
                  imageVector = Icons.Default.Key,
                  contentDescription = null,
                  tint = TextMuted,
                  modifier = Modifier.size(16.dp)
                )
              },
              trailingIcon = {
                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                  Icon(
                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = "Toggle Passkey",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                  )
                }
              },
              colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SurfaceContainerLow,
                unfocusedContainerColor = SurfaceContainerLow,
                focusedBorderColor = AccentPureWhite,
                unfocusedBorderColor = GlassBorderMedium,
                focusedTextColor = TextOnSurface,
                unfocusedTextColor = TextOnSurface
              ),
              shape = RoundedCornerShape(4.dp),
              modifier = Modifier.fillMaxWidth()
            )
          }

          Spacer(modifier = Modifier.height(20.dp))

          // Initialize Connection Button
          Button(
            onClick = {
              repo.isAuthenticated = true
              repo.currentScreen = NavScreen.DASHBOARD
              repo.showToast("AUTHENTICATION SUCCESSFUL: Session established with TraceX Grid.")
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = AccentPureWhite,
              contentColor = CanvasBackground
            ),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(44.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "INITIALIZE CONNECTION",
                style = MaterialTheme.typography.labelMedium.copy(
                  fontWeight = FontWeight.Black,
                  letterSpacing = 1.2.sp
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Biometrics / Quick Demo Bypass
          OutlinedButton(
            onClick = {
              repo.isAuthenticated = true
              repo.currentScreen = NavScreen.DASHBOARD
              repo.showToast("BIOMETRIC PASSKEY VERIFIED: Logged in via Hardware Key.")
            },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted),
            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderMedium),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.fillMaxWidth().height(38.dp)
          ) {
            Icon(imageVector = Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "AUTHENTICATE WITH FIDO2 PASSKEY",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp, fontSize = 9.sp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Bottom Security Protocol Labels
      Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        Icon(imageVector = Icons.Default.VpnKey, contentDescription = null, tint = TextUltraMuted, modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "AES-256 GCM // ZERO TRUST ARCHITECTURE",
          style = EditorialEyebrowStyle.copy(
            fontSize = 8.5.sp,
            color = TextUltraMuted
          )
        )
      }
    }
  }
}
