package com.lianglliu.hermoodbarometer

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.tracing.trace
import com.lianglliu.hermoodbarometer.MainActivityUiState.Loading
import com.lianglliu.hermoodbarometer.core.analytics.AnalyticsHelper
import com.lianglliu.hermoodbarometer.core.analytics.LocalAnalyticsHelper
import com.lianglliu.hermoodbarometer.core.designsystem.theme.HerMoodBarometerTheme
import com.lianglliu.hermoodbarometer.core.model.data.ColorSchemeConfig
import com.lianglliu.hermoodbarometer.core.ui.LocalTimeZone
import com.lianglliu.hermoodbarometer.ui.MoodApp
import com.lianglliu.hermoodbarometer.ui.rememberAppState
import com.lianglliu.hermoodbarometer.util.InAppUpdateManager
import com.lianglliu.hermoodbarometer.util.TimeZoneMonitor
import com.lianglliu.hermoodbarometer.utils.isSystemInDarkTheme
import dagger.hilt.android.AndroidEntryPoint
import jakarta.inject.Inject
import kotlin.getValue
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/** 现代化主Activity 集成了Edge-to-Edge设计和性能优化 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject lateinit var analyticsHelper: AnalyticsHelper

    @Inject lateinit var timeZoneMonitor: TimeZoneMonitor

    @Inject lateinit var inAppUpdateManager: InAppUpdateManager

    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) {
            handleDeepLink(intent)
        }

        var themeSettings by
            mutableStateOf(
                ThemeSettings(
                    darkTheme = resources.configuration.isSystemInDarkTheme,
                    colorSchemeConfig = Loading.colorSchemeConfig,
                )
            )

        lifecycleScope.launch {
            lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                combine(isSystemInDarkTheme(), viewModel.uiState) { systemDark, uiState ->
                        ThemeSettings(
                            darkTheme = uiState.shouldUseDarkTheme(systemDark),
                            colorSchemeConfig = uiState.colorSchemeConfig,
                        )
                    }
                    .onEach { themeSettings = it }
                    .map { it.darkTheme }
                    .distinctUntilChanged()
                    .collect { darkTheme ->
                        trace("csEdgeToEdge") {
                            enableEdgeToEdge(
                                statusBarStyle =
                                    SystemBarStyle.auto(
                                        lightScrim = Color.Transparent.toArgb(),
                                        darkScrim = Color.Transparent.toArgb(),
                                    ) {
                                        darkTheme
                                    },
                                navigationBarStyle =
                                    SystemBarStyle.auto(
                                        lightScrim = Color.Transparent.toArgb(),
                                        darkScrim = Color.Transparent.toArgb(),
                                    ) {
                                        darkTheme
                                    },
                            )
                        }
                    }
            }
        }

        splashScreen.setKeepOnScreenCondition { viewModel.uiState.value.shouldKeepSplashScreen() }

        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            android.animation.ObjectAnimator.ofFloat(
                    splashScreenViewProvider.view,
                    android.view.View.ALPHA,
                    1f,
                    0f,
                )
                .apply {
                    duration = 220L
                    interpolator = android.view.animation.AccelerateDecelerateInterpolator()
                    addListener(
                        object : android.animation.AnimatorListenerAdapter() {
                            override fun onAnimationEnd(animation: android.animation.Animator) {
                                splashScreenViewProvider.remove()
                            }
                        }
                    )
                    start()
                }
        }

        setContent {
            val appState =
                rememberAppState(
                    timeZoneMonitor = timeZoneMonitor,
                    inAppUpdateManager = inAppUpdateManager,
                )

            val currentTimeZone by appState.currentTimeZone.collectAsStateWithLifecycle()

            CompositionLocalProvider(
                LocalAnalyticsHelper provides analyticsHelper,
                LocalTimeZone provides currentTimeZone,
            ) {
                HerMoodBarometerTheme(
                    darkTheme = themeSettings.darkTheme,
                    colorSchemeConfig = themeSettings.colorSchemeConfig,
                ) {
                    MoodApp(appState)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        val uri = intent.data ?: return
        if (uri.scheme != "hermoodbarometer") return
        when (uri.path) {
            "/quick-record",
            "/record" -> viewModel.showQuickRecordDialog()
        }
    }
}

data class ThemeSettings(val darkTheme: Boolean, val colorSchemeConfig: ColorSchemeConfig)
