package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.data.models.NavScreen
import com.example.data.repository.TraceXRepository
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.CanvasBackground
import com.example.ui.theme.TraceXTheme
import kotlinx.coroutines.launch

@Composable
fun TraceXApp(
  modifier: Modifier = Modifier
) {
  val repo = remember { TraceXRepository() }
  val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
  val scope = rememberCoroutineScope()

  // Auto-dismiss toasts after 3.5s
  LaunchedEffect(repo.currentToastMessage) {
    if (repo.currentToastMessage != null) {
      kotlinx.coroutines.delay(3500)
      repo.clearToast()
    }
  }

  TraceXTheme {
    Surface(
      modifier = modifier.fillMaxSize(),
      color = CanvasBackground
    ) {
      if (!repo.isAuthenticated) {
        LoginScreen(repo = repo)
      } else {
        ModalNavigationDrawer(
          drawerState = drawerState,
          drawerContent = {
            SideNavigationDrawerContent(
              repo = repo,
              onCloseDrawer = { scope.launch { drawerState.close() } }
            )
          }
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
              // Top Bar
              TopNavigationBar(
                repo = repo,
                onOpenDrawer = { scope.launch { drawerState.open() } }
              )

              // Main Screen Container with Crossfade animation
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .weight(1f)
              ) {
                Crossfade(targetState = repo.currentScreen, label = "screenTransition") { screen ->
                  when (screen) {
                    NavScreen.LOGIN -> LoginScreen(repo = repo)
                    NavScreen.DASHBOARD -> DashboardScreen(repo = repo)
                    NavScreen.MY_DEVICES -> MyDevicesScreen(repo = repo)
                    NavScreen.DEVICE_DETAILS -> DeviceDetailsScreen(repo = repo)
                    NavScreen.LIVE_TRACKING -> LiveTrackingScreen(repo = repo)
                    NavScreen.LOCATION_HISTORY -> LocationHistoryScreen(repo = repo)
                    NavScreen.BACKUP_RECOVERY -> BackupRecoveryScreen(repo = repo)
                    NavScreen.AUTO_REPLY -> AutoReplyScreen(repo = repo)
                    NavScreen.ALERTS -> AlertsScreen(repo = repo)
                    NavScreen.DEVICE_PAIRING -> DevicePairingScreen(repo = repo)
                    NavScreen.NETWORK_INFO -> NetworkInfoScreen(repo = repo)
                    NavScreen.SIM_INFO -> SimInfoScreen(repo = repo)
                    NavScreen.SETTINGS -> SettingsScreen(repo = repo)
                  }
                }
              }
            }

            // Animated Toast Notification Banner
            TraceXToastBanner(
              message = repo.currentToastMessage,
              onDismiss = { repo.clearToast() },
              modifier = Modifier.align(Alignment.TopCenter)
            )
          }
        }
      }
    }
  }
}
