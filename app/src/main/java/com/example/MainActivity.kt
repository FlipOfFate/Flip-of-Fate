package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.CoinSoundEngine
import com.example.billing.SupporterBillingManager
import com.example.data.local.AppThemeMode
import com.example.data.local.CoinPreferencesRepository
import com.example.data.local.FlipOfFateDatabase
import com.example.data.local.FlipRepository
import com.example.ui.FlipOfFateApp
import com.example.ui.FlipOfFateViewModel
import com.example.ui.FlipOfFateViewModelFactory
import com.example.ui.theme.FlipOfFateTheme
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
  private var soundEngine: CoinSoundEngine? = null
  private var billingManager: SupporterBillingManager? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = FlipOfFateDatabase.getInstance(applicationContext)
    val flipRepository = FlipRepository(database.flipDao())
    val preferencesRepository = CoinPreferencesRepository(applicationContext)
    val viewModelFactory = FlipOfFateViewModelFactory(preferencesRepository, flipRepository)
    val engine = CoinSoundEngine(applicationContext)
    soundEngine = engine
    val billing = SupporterBillingManager(applicationContext, preferencesRepository)
    billingManager = billing

    setContent {
      val viewModel: FlipOfFateViewModel = viewModel(factory = viewModelFactory)
      val themeModeFlow =
        remember(viewModel) {
          viewModel.preferences.map { it.themeMode }.distinctUntilChanged()
        }
      val themeMode by themeModeFlow.collectAsStateWithLifecycle(initialValue = AppThemeMode.NIGHT)
      val view = LocalView.current
      if (!view.isInEditMode) {
        SideEffect {
          val window = (view.context as? android.app.Activity)?.window
          if (window != null) {
            val isDay = themeMode == AppThemeMode.DAY
            WindowCompat.getInsetsController(window, view).apply {
              isAppearanceLightStatusBars = isDay
              isAppearanceLightNavigationBars = isDay
            }
          }
        }
      }

      FlipOfFateTheme(themeMode = themeMode) {
        FlipOfFateApp(
          viewModel = viewModel,
          soundEngine = engine,
          themeMode = themeMode,
          billingManager = billing,
        )
      }
    }
  }

  override fun onResume() {
    super.onResume()
    billingManager?.refreshPurchasesOnResume()
  }

  override fun onDestroy() {
    super.onDestroy()
    soundEngine?.release()
    soundEngine = null
    billingManager?.destroy()
    billingManager = null
  }
}
