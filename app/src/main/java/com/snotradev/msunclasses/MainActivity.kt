package com.snotradev.msunclasses

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.snotradev.msunclasses.data.models.UIThemes
import com.snotradev.msunclasses.data.network.MSUNApi
import com.snotradev.msunclasses.screens.GroupSelectorScreen
import com.snotradev.msunclasses.screens.GroupSelectorScreenRoot
import com.snotradev.msunclasses.screens.HomeScreenRoot
import com.snotradev.msunclasses.screens.LinksListScreen
import com.snotradev.msunclasses.screens.LinksListScreenRoot
import com.snotradev.msunclasses.screens.ScheduleScreenRoot
import com.snotradev.msunclasses.screens.SettingsScreenRoot
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.ViewModelFactoryBuilder
import com.snotradev.msunclasses.viewmodels.MainViewModel

val LocalNavController = compositionLocalOf<NavHostController> {
    error("No NavController provided!")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        WindowCompat.enableEdgeToEdge(window)

        setContent {
            val beaconApp = application as BeaconApplication
            val viewModelFactoryBuilder = beaconApp.viewModelFactoryBuilder

            val mainViewModel: MainViewModel =
                viewModel(factory = viewModelFactoryBuilder.getMainViewModelFactory())
            val dataStoreReady = mainViewModel.isDataStoreReady.collectAsStateWithLifecycle().value

            if (dataStoreReady) {
                val userPreferences = mainViewModel.userPreferencesState.collectAsStateWithLifecycle().value

                val darkTheme = when (userPreferences.theme) {
                    UIThemes.DARK -> true
                    UIThemes.LIGHT -> false
                    UIThemes.SYSTEM -> isSystemInDarkTheme()
                }
                val dynamicColor = userPreferences.dynamicColors

                LaunchedEffect(darkTheme) {
                    insetsController.isAppearanceLightStatusBars = !darkTheme
                }

                val navController = rememberNavController()

                MSUNClassesTheme(darkTheme = darkTheme, dynamicColor = dynamicColor) {
                    CompositionLocalProvider(LocalNavController provides navController) {
                        AppBase(viewModelFactoryBuilder, mainViewModel)
                    }
                }
            } else {
                Box(
                    Modifier.background(MaterialTheme.colorScheme.background)
                ) {}
            }
        }
    }

    @SuppressLint("RestrictedApi")
    @Composable
    private fun AppBase(
        viewModelFactoryBuilder: ViewModelFactoryBuilder,
        mainViewModel: MainViewModel
    ) {
        val navController = LocalNavController.current

        NavHost(
            navController = navController,
            startDestination = NavRoutes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            enterTransition = { slideInVertically{ it/60 } + fadeIn() },
            exitTransition = { slideOutVertically{ -it/60 } + fadeOut() },
            popEnterTransition = { slideInVertically{ -it/60 } + fadeIn() },
            popExitTransition = { slideOutVertically{ it/60 } + fadeOut() }
        ){
            composable(NavRoutes.HOME) {
                HomeScreenRoot(mainViewModel)
            }
            composable(NavRoutes.CLASSES) {
                ScheduleScreenRoot(mainViewModel)
            }
            composable(NavRoutes.GROUP_SELECTORS) {
                GroupSelectorScreenRoot(
                    mainViewModel = mainViewModel,
                    groupSelectorViewModel = viewModel(
                        factory = viewModelFactoryBuilder.getGroupSelectorViewModelFactory()
                    )
                )
            }
            composable(NavRoutes.PDF_CLASSES) {
                LinksListScreenRoot(
                    screenLabel = stringResource(R.string.pdf_schedule),
                    linksListViewModel = viewModel(
                        factory = viewModelFactoryBuilder.getLinksListScreenVMFactory(
                            pageURL = "${MSUNApi.MSUN_URL}${MSUNApi.RU}${MSUNApi.RASP}"
                        )
                    ),
                    mainViewModel = mainViewModel
                )
            }
            composable(NavRoutes.EXAMS) {
                LinksListScreenRoot(
                    screenLabel = stringResource(R.string.exams),
                    linksListViewModel = viewModel(
                        factory = viewModelFactoryBuilder.getLinksListScreenVMFactory(
                        "${MSUNApi.MSUN_URL}${MSUNApi.RU}${MSUNApi.EXAM}"
                        )
                    ),
                    mainViewModel = mainViewModel
                )
            }
            composable(NavRoutes.SETTINGS) {
                SettingsScreenRoot(mainViewModel)
            }
        }
    }
}

object NavRoutes{
    const val HOME = "home"
    const val CLASSES = "classes"
    const val GROUP_SELECTORS = "selectors"
    const val PDF_CLASSES = "pdf_classes"
    const val EXAMS = "exams"
    const val SETTINGS = "settings"
}