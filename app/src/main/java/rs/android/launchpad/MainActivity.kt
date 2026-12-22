package rs.android.launchpad

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint
import rs.android.launchpad.models.ClickAction
import rs.android.launchpad.models.RemoteFeature
import rs.android.launchpad.ui.routes.AppRoutes
import rs.android.launchpad.ui.screen.HomeScreen
import rs.android.launchpad.ui.screen.SettingsScreen
import rs.android.launchpad.ui.theme.MVPTheme
import rs.android.launchpad.ui.vm.HomeViewModel
import rs.android.launchpad.ui.vm.PaywallViewModel
import rs.android.launchpad.util.constants.AppConstants
import rs.android.launchpad.util.helper.WebIntentHelper
import rs.android.launchpad.util.vendor.RatingUtils
import rs.android.launchpad.ui.screen.PaywallScreen
import rs.android.launchpad.ui.screen.PermissionScreen
import rs.android.launchpad.ui.vm.MainViewModel
import rs.android.launchpad.ui.vm.PermissionViewModel
import rs.android.launchpad.ui.vm.SettingsViewModel
import kotlin.getValue

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()
    private val permissionViewModel: PermissionViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        permissionViewModel.refreshPermissionState(this)

        setContent {
            val isDarkTheme =
                mainViewModel.isDarkTheme.collectAsState().value ?: isSystemInDarkTheme()

            MVPTheme(
                darkTheme = isDarkTheme
            ) {
                val window = this@MainActivity.window

                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView)
                        .isAppearanceLightStatusBars = isDarkTheme.not()
                }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    val startDestination =
                        if (permissionViewModel.hasRequiredPermission.collectAsState().value) {
                            AppRoutes.HOME_SCREEN
                        } else {
                            AppRoutes.PERMISSION_SCREEN
                        }
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                    ) {
                        composable(route = AppRoutes.HOME_SCREEN) {
                            val homeViewModel: HomeViewModel = hiltViewModel()
                            HomeScreen(
                                message = homeViewModel.message.collectAsState().value,
                                onTappedMessage = {
                                    if (homeViewModel.isFeatureEnabled.value) {
                                        safeNavigateTo(navController, AppRoutes.SETTINGS_SCREEN)
                                    } else {
                                        Toast.makeText(
                                            this@MainActivity,
                                            "Feature not enabled",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                bottomCtaTitle = homeViewModel.bottomRemoteFeature.collectAsState().value?.title
                                    ?: "",
                                onBottomCtaTapped = {
                                    homeViewModel.bottomRemoteFeature.value?.let {
                                        handleRemoteFeature(
                                            navController,
                                            it
                                        )
                                    }

                                },
                                onPaywallTapped = {
                                    safeNavigateTo(navController, AppRoutes.PAYWALL_SCREEN)
                                },
                                onRateAppTapped = {
                                    RatingUtils.requestInAppRating(
                                        this@MainActivity,
                                        fallbackToPlayStore = true
                                    )
                                })
                        }

                        composable(AppRoutes.SETTINGS_SCREEN) {
                            val settingsViewModel: SettingsViewModel = hiltViewModel()
                            SettingsScreen(
                                onGetPremiumButtonTapped = {
                                    safeNavigateTo(navController, AppRoutes.PAYWALL_SCREEN)
                                },
                                isUserPro = settingsViewModel.isUserPro.collectAsState().value,
                                appTheme = settingsViewModel.appTheme.collectAsState().value,
                                onThemeOptionTapped = settingsViewModel::onThemeOptionTapped,
                                onRateAppTapped = {
                                    openPublisherInPlayStore()
                                }

                            )

                            LaunchedEffect(settingsViewModel.navigateToPaywallScreen.collectAsState().value) {
                                if (settingsViewModel.navigateToPaywallScreen.value) {
                                    safeNavigateTo(navController, AppRoutes.PAYWALL_SCREEN)
                                    settingsViewModel.onNavigateToPaywallScreenHandled()
                                }
                            }
                        }

                        composable(route = AppRoutes.PAYWALL_SCREEN) {
                            val paywallViewModel: PaywallViewModel = hiltViewModel()
                            PaywallScreen(
                                products = paywallViewModel.products.collectAsState().value,
                                isEarlyBirdPricing = paywallViewModel.isEarlyBirdPricing.collectAsState().value,
                                onToggleEarlyBirdPricing = paywallViewModel::onToggleEarlyBirdPricing,
                                onContinueButtonTapped = {
                                    paywallViewModel.onPurchaseButtonTapped(
                                        this@MainActivity,
                                        it
                                    )
                                },
                                onNavigateBackRequested = {
                                    popBacksStackSafely(navController)
                                },
                                onRestorePurchaseTapped = paywallViewModel::onRestorePurchaseTapped,
                                onPrivacyAndTermsTapped = {
                                    openPrivacyPolicyPage()
                                },
                                onRefreshPurchaseOptionsTapped = paywallViewModel::onRefreshPurchaseOptionsTapped,
                                systemAppsSize = paywallViewModel.systemAppsSize.collectAsState().value,
                            )
                        }


                        composable(route = AppRoutes.PERMISSION_SCREEN) {
                            PermissionScreen(
                                onGrantPermissionTapped = permissionViewModel::onGrantPermissionTapped
                            )

                            LaunchedEffect(permissionViewModel.hasRequiredPermission.collectAsState().value) {
                                if (permissionViewModel.hasRequiredPermission.value) {
                                    safeNavigateTo(
                                        navController,
                                        AppRoutes.HOME_SCREEN
                                    )
                                }
                            }
                        }

                    }
                }
            }
        }
    }

    private fun openPrivacyPolicyPage() {
        WebIntentHelper.openWebPage(
            this,
            AppConstants.PRIVACY_POLICY_URL
        )
    }


    /**
     * This prevents same destination from being navigated multiple times
     */
    fun safeNavigateTo(
        navController: NavController,
        route: String,
        popUpTo: String? = null,
        isInclusive: Boolean? = null,
        isSingleTop: Boolean? = null
    ) {
        try {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != route) {
                navController.navigate(route) {
                    launchSingleTop = true
                    if (popUpTo != null) {
                        popUpTo(popUpTo) {
                            if (isInclusive != null) {
                                inclusive = isInclusive
                            }
                        }

                    }
                    if (isSingleTop != null) {
                        launchSingleTop = isSingleTop
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun popBacksStackSafely(navController: NavController) {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }


    fun handleRemoteFeature(navController: NavController, feature: RemoteFeature) {
        when (feature.clickAction) {
            ClickAction.None -> {}
            ClickAction.NavigateToLocalScreen
                -> {
                try {
                    safeNavigateTo(navController = navController, route = feature.data)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            ClickAction.NavigateToPlayStore -> {
                try {
                    RatingUtils.openAppInPlayStore(this@MainActivity, feature.data)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

    }

    fun openPublisherInPlayStore() {
        val intent = Intent(
            Intent.ACTION_VIEW,
            "market://dev?id=${AppConstants.PLAY_STORE_DEVELOPER_ID}".toUri()
        )

        try {
            this.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            this.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    AppConstants.PLAY_STORE_DEVELOPER_URL_FULL.toUri()
                )
            )
        }
    }
}






