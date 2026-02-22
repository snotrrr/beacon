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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.snotradev.msunclasses.data.DataRepository
import com.snotradev.msunclasses.data.DataState
import com.snotradev.msunclasses.data.MSUNApi
import com.snotradev.msunclasses.data.Selector
import com.snotradev.msunclasses.data.UIThemes
import com.snotradev.msunclasses.preferences.DataStoreManager
import com.snotradev.msunclasses.screens.ClassesScreen
import com.snotradev.msunclasses.screens.GroupSelectorsScreen
import com.snotradev.msunclasses.screens.HomeScreenRoot
import com.snotradev.msunclasses.screens.LinksListScreen
import com.snotradev.msunclasses.screens.SettingsScreen
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.RetryManager
import com.snotradev.msunclasses.utilities.ViewModelFactoryBuilder
import com.snotradev.msunclasses.viewmodels.MainViewModel

val LocalNavController = compositionLocalOf<NavHostController> {
    error("No NavController provided!")
}

val LocalMainViewModel = compositionLocalOf<MainViewModel> {
    error("No viewmodel provided!")
}

val LocalViewModelFactoryBuilder = compositionLocalOf<ViewModelFactoryBuilder> {
    error("No viewmodel factory builder provided!")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        val dataStoreManager = DataStoreManager(applicationContext)
        val dataRepository = DataRepository(dataStoreManager)
        val retryManager = RetryManager()
        val viewModelFactoryBuilder = ViewModelFactoryBuilder(dataRepository, retryManager)

        //enableEdgeToEdge()
        WindowCompat.enableEdgeToEdge(window)

        setContent {
            CompositionLocalProvider(
                LocalNavController provides rememberNavController(),
                LocalViewModelFactoryBuilder provides viewModelFactoryBuilder,
                LocalMainViewModel provides viewModel(
                    factory = viewModelFactoryBuilder.getMainVMFactory()
                )
            ) {

                val preferences = LocalMainViewModel.current.preferencesStateFlow.collectAsState().value
                if (preferences is DataState.Success){
                    val darkTheme = when (preferences.data.theme){
                        UIThemes.DARK -> true
                        UIThemes.LIGHT -> false
                        UIThemes.SYSTEM -> isSystemInDarkTheme()
                    }
                    val dynamicColor = preferences.data.dynamicColors

                    insetsController.isAppearanceLightStatusBars = !darkTheme
                    MSUNClassesTheme(darkTheme = darkTheme, dynamicColor = dynamicColor) {
                        AppBase()
                    }
                }else{
                    Box(Modifier.fillMaxSize().background(colorResource(R.color.ic_launcher_background)))
                }
            }
        }
    }

    @SuppressLint("RestrictedApi")
    @Composable
    private fun AppBase() {
        val navCon = LocalNavController.current
        val mainVM = LocalMainViewModel.current
        val vmFactoryBuilder = LocalViewModelFactoryBuilder.current

        val previousBackStackSize = remember {mutableIntStateOf(0)}
        LaunchedEffect(navCon.currentBackStackEntryFlow.collectAsState(null).value) {
            if (navCon.currentBackStackEntry?.destination?.route == NavRoutes.HOME)
                mainVM.retryManager.clearBackStack()

            val currentBackStackSize = navCon.currentBackStack.value.size
            val toContextBackStack = currentBackStackSize > previousBackStackSize.intValue
            mainVM.retryManager.setContext(
                navCon.currentBackStackEntry?.destination?.route ?: "",
                toContextBackStack
            )
            previousBackStackSize.intValue = currentBackStackSize
        }

        NavHost(navCon, startDestination = NavRoutes.HOME,
            Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            enterTransition = { slideInVertically{ it/60 } + fadeIn() },
            exitTransition = { slideOutVertically{ -it/60 } + fadeOut() },
            popEnterTransition = { slideInVertically{ -it/60 } + fadeIn() },
            popExitTransition = { slideOutVertically{ it/60 } + fadeOut() }
        ){
            composable(NavRoutes.HOME) {
                HomeScreenRoot(
                    viewModel(
                        factory = vmFactoryBuilder.getHomeScreenVMFactory()
                    )
                )
            }
            composable(NavRoutes.CLASSES) {
                ClassesScreen()
            }
            composable(NavRoutes.GROUP_SELECTORS) {
                GroupSelectorsScreen(
                    viewModel(
                        factory = vmFactoryBuilder.getGroupSelectorsVMFactory()
                    )
                )
            }
            composable(NavRoutes.PDF_CLASSES) {
                LinksListScreen(
                    stringResource(R.string.pdf_classes),
                    viewModel(
                    factory = vmFactoryBuilder.getLinksListScreenVMFactory(
                        "${MSUNApi.MSUN_URL}${MSUNApi.RU}${MSUNApi.RASP}"
                    )
                )) { link ->
                    mainVM.setSelector(Selector(
                        value = link.value,
                        type = Selector.SelectorType.PDF,
                        title = link.key
                    ))
                }
            }
            composable(NavRoutes.EXAMS) {
                LinksListScreen(
                    stringResource(R.string.exams),
                    viewModel(
                    factory = vmFactoryBuilder.getLinksListScreenVMFactory(
                        "${MSUNApi.MSUN_URL}${MSUNApi.RU}${MSUNApi.EXAM}"
                    )
                ))
            }
            composable(NavRoutes.SETTINGS) {
                SettingsScreen()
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