package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.CoinSoundEngine
import com.example.billing.SupporterBillingManager
import com.example.billing.SupporterBillingUiState
import com.example.data.local.AppThemeMode
import com.example.ui.screens.CustomizeScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FlipScreen
import kotlinx.coroutines.launch

enum class AppTab(
  val labelRes: Int,
  val selectedIconRes: Int,
  val unselectedIconRes: Int,
  val testTag: String,
) {
  FLIP(
    labelRes = R.string.nav_flip,
    selectedIconRes = R.drawable.ic_toll,
    unselectedIconRes = R.drawable.ic_toll_outlined,
    testTag = "nav_tab_flip",
  ),
  DASHBOARD(
    labelRes = R.string.nav_dashboard,
    selectedIconRes = R.drawable.ic_bar_chart,
    unselectedIconRes = R.drawable.ic_bar_chart_outlined,
    testTag = "nav_tab_dashboard",
  ),
  CUSTOMIZE(
    labelRes = R.string.nav_customize,
    selectedIconRes = R.drawable.ic_palette,
    unselectedIconRes = R.drawable.ic_palette_outlined,
    testTag = "nav_tab_customize",
  ),
}

@Composable
fun FlipOfFateApp(
  viewModel: FlipOfFateViewModel,
  soundEngine: CoinSoundEngine,
  themeMode: AppThemeMode,
  billingManager: SupporterBillingManager? = null,
) {
  var currentTab by rememberSaveable { mutableStateOf(AppTab.FLIP) }
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val context = LocalContext.current

  val billingUiState =
    if (billingManager != null) {
      billingManager.uiState.collectAsStateWithLifecycle().value
    } else {
      SupporterBillingUiState()
    }

  LaunchedEffect(billingUiState.messageEvent?.id) {
    val event = billingUiState.messageEvent ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(event.message)
    billingManager?.clearMessage(event.id)
  }

  BackHandler(enabled = currentTab != AppTab.FLIP) {
    currentTab = AppTab.FLIP
  }

  val onNavigateToTab = remember<(AppTab) -> Unit> { { currentTab = it } }
  val onShowSnackbar =
    remember<(String) -> Unit>(scope, snackbarHostState) {
      { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
    }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useNavigationRail = maxWidth >= 600.dp

    if (useNavigationRail) {
      Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          val railColors =
            NavigationRailItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = MaterialTheme.colorScheme.primaryContainer,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight(),
          ) {
            AppTab.entries.forEach { tab ->
              val selected = currentTab == tab
              val label = stringResource(tab.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { currentTab = tab },
                colors = railColors,
                icon = {
                  Icon(
                    painter = painterResource(if (selected) tab.selectedIconRes else tab.unselectedIconRes),
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }

          Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
            TabContent(
              currentTab = currentTab,
              viewModel = viewModel,
              soundEngine = soundEngine,
              themeMode = themeMode,
              billingManager = billingManager,
              billingUiState = billingUiState,
              onNavigateToTab = onNavigateToTab,
              onShowSnackbar = onShowSnackbar,
              context = context,
            )
          }
        }
      }
    } else {
      Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          val barColors =
            NavigationBarItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = MaterialTheme.colorScheme.primaryContainer,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
          ) {
            AppTab.entries.forEach { tab ->
              val selected = currentTab == tab
              val label = stringResource(tab.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = tab },
                colors = barColors,
                icon = {
                  Icon(
                    painter = painterResource(if (selected) tab.selectedIconRes else tab.unselectedIconRes),
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        },
      ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          TabContent(
            currentTab = currentTab,
            viewModel = viewModel,
            soundEngine = soundEngine,
            themeMode = themeMode,
            billingManager = billingManager,
            billingUiState = billingUiState,
            onNavigateToTab = onNavigateToTab,
            onShowSnackbar = onShowSnackbar,
            context = context,
          )
        }
      }
    }
  }
}

@Composable
private fun TabContent(
  currentTab: AppTab,
  viewModel: FlipOfFateViewModel,
  soundEngine: CoinSoundEngine,
  themeMode: AppThemeMode,
  billingManager: SupporterBillingManager?,
  billingUiState: SupporterBillingUiState,
  onNavigateToTab: (AppTab) -> Unit,
  onShowSnackbar: (String) -> Unit,
  context: Context,
) {
  Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
    when (tab) {
      AppTab.FLIP -> {
        val preferences by viewModel.preferences.collectAsStateWithLifecycle()
        val flipStageState by viewModel.flipStageState.collectAsStateWithLifecycle()
        val sessionStreak by viewModel.sessionStreak.collectAsStateWithLifecycle()
        FlipScreen(
          preferences = preferences,
          flipStageState = flipStageState,
          sessionStreak = sessionStreak,
          soundEngine = soundEngine,
          onFlip = viewModel::flipCoins,
          onResetSessionStreak = viewModel::resetSessionStreak,
          onCoinCountChange = viewModel::updateCoinCount,
          onSoundVolumeChange = viewModel::updateSoundVolume,
          onToggleMute = viewModel::toggleMuted,
        )
      }
      AppTab.DASHBOARD -> {
        val dashboardState by viewModel.dashboardUiState.collectAsStateWithLifecycle()
        DashboardScreen(
          uiState = dashboardState,
          themeMode = themeMode,
          onClearAllStats = {
            viewModel.clearHistory()
            onShowSnackbar(context.getString(R.string.history_cleared_snackbar))
          },
          onNavigateToFlip = { onNavigateToTab(AppTab.FLIP) },
        )
      }
      AppTab.CUSTOMIZE -> {
        val preferences by viewModel.preferences.collectAsStateWithLifecycle()
        CustomizeScreen(
          preferences = preferences,
          billingUiState = billingUiState,
          onUpdateLabels = viewModel::updateSideLabels,
          onSaveCustomPreset = viewModel::saveCustomPreset,
          onClearCustomPreset = viewModel::clearCustomPreset,
          onUpdateThemeMode = viewModel::updateThemeMode,
          onUpdatePickOfFate = viewModel::updatePickOfFateEnabled,
          onUpdateDebugUnlockThemes = viewModel::updateDebugUnlockThemes,
          onUpdateHaptics = viewModel::updateHapticsEnabled,
          onUpdateHapticsIntensity = viewModel::updateHapticsIntensity,
          onUpdateSoundVolume = viewModel::updateSoundVolume,
          onUpdateMuted = viewModel::updateMuted,
          onSelectTipTier = { productId ->
            billingManager?.launchTipPurchase(context.findActivity(), productId)
          },
          onRestorePurchases = { billingManager?.restorePurchases() },
          onResetDefaults = viewModel::resetCustomizations,
        )
      }
    }
  }
}

private tailrec fun Context.findActivity(): Activity? =
  when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
  }
