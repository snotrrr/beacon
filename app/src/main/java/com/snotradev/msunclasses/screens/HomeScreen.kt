package com.snotradev.msunclasses.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.snotradev.msunclasses.LocalMainViewModel
import com.snotradev.msunclasses.LocalNavController
import com.snotradev.msunclasses.NavRoutes
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.DataState
import com.snotradev.msunclasses.data.Selector
import com.snotradev.msunclasses.data.StudyClass
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.utilities.MenuButton
import com.snotradev.msunclasses.utilities.MenuIconButton
import com.snotradev.msunclasses.utilities.SomethingWentWrong
import com.snotradev.msunclasses.viewmodels.HomeScreenViewModel

val LocalHomeScreenViewModel = compositionLocalOf<HomeScreenViewModel> {
    error("No homescreen viewmodel provided!")
}

@Composable
fun HomeScreenRoot(homeScreenVM: HomeScreenViewModel){
    CompositionLocalProvider(
        LocalHomeScreenViewModel provides homeScreenVM
    ) {
        HomeScreen()
    }
}

@Composable
fun HomeScreen(){
    val mainVM = LocalMainViewModel.current

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HomeScreenHeader()

        AnimatedVisibility(
            visible = mainVM.retryManager.hasToRetryByContextStateFlow.collectAsState().value
        ) {
            SomethingWentWrong {
                mainVM.retryManager.invokeAll()
            }
        }

        SettingsButton()

        HomeScreenLinks()
    }
}

@Composable
fun HomeScreenHeader(){
    val mainVM = LocalMainViewModel.current
    val homeScreenVM = LocalHomeScreenViewModel.current

    val isWeekOddDataState = homeScreenVM.isWeekOddFlow.collectAsState(DataState.Nothing()).value
    val classesSelector = mainVM.classesSelectorStateFlow.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(bottomEnd = Dimensions.large, bottomStart = Dimensions.large)
            )
            .statusBarsPadding()
            .padding(Dimensions.medium)
            .animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.small)
    ) {
        IsWeekOdd(isWeekOddDataState)

        if (!classesSelector?.value.isNullOrEmpty())
            when(classesSelector.type){
                Selector.SelectorType.HTML -> {
                    val currentClassDataState =
                        mainVM.currentClassFlow.collectAsState(DataState.Nothing()).value
                    CurrentClass(currentClassDataState)
                }
                Selector.SelectorType.PDF -> {
                    CurrentPDFClass(classesSelector)
                }
            }
        else
            NoGroupSelected()
    }
}

@Composable
fun SettingsButton(){
    val navController = LocalNavController.current

    Box(
        modifier = Modifier
            .padding(vertical = Dimensions.medium)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(interactionSource = null, indication = LocalIndication.current) {
                navController.navigate(NavRoutes.SETTINGS)
            }
            .padding(vertical = Dimensions.tiny, horizontal = Dimensions.large)
    ){
        Text(
            text = stringResource(R.string.settings),
            fontSize = Dimensions.textBasic,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun NoGroupSelected(){
    val navController = LocalNavController.current

    Box(
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.background,
                RoundedCornerShape(Dimensions.medium)
            )
            .fillMaxWidth()
            .padding(horizontal = Dimensions.medium, vertical = Dimensions.small)
    ) {
        Text(
            text = stringResource(R.string.no_group_selected),
            fontSize = Dimensions.textLarge,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Button(
        {
            navController.navigate(NavRoutes.GROUP_SELECTORS)
        }
    ) {
        Text(
            text = stringResource(R.string.group_selectors),
            fontSize = Dimensions.textMedium,
            fontWeight = FontWeight.W600
        )
    }
}

@Composable
fun IsWeekOdd(isOddDataState: DataState<Boolean>){
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                RoundedCornerShape(Dimensions.small)
            )
            .padding(vertical = Dimensions.tiny, horizontal = Dimensions.small),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isOddDataState is DataState.Success)
            "${stringResource(R.string.week_status_is)} ${if (isOddDataState.data) stringResource(R.string.odd) else stringResource(R.string.even)}"
            else "",
            fontSize = Dimensions.textMedium,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun CurrentClassLoadingIndicator(){
    CircularProgressIndicator(
        modifier = Modifier
            .padding(vertical = 20.dp)
            .size(45.dp),
        strokeWidth = 5.dp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun CurrentPDFClass(pdfSelector: Selector){
    val uriHandler = LocalUriHandler.current
    val navController = LocalNavController.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.background,
                RoundedCornerShape(Dimensions.medium)
            )
            .clickable(interactionSource = null, indication = LocalIndication.current) {
                uriHandler.openUri(pdfSelector.value)
            }
            .padding(vertical = Dimensions.medium, horizontal = Dimensions.large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        Text(
            text = pdfSelector.title,
            fontSize = Dimensions.textMedium,
            fontWeight = FontWeight.W600,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Icon(painterResource(R.drawable.new_window_24),
            contentDescription = "",
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    Button(
        {
            navController.navigate(NavRoutes.GROUP_SELECTORS)
        }
    ) {
        Text(
            text = stringResource(R.string.group_selectors),
            fontSize = Dimensions.textMedium,
            fontWeight = FontWeight.W600
        )
    }
}
@Composable
fun CurrentClass(classDataState: DataState<StudyClass?>){
    val navController = LocalNavController.current

    if (classDataState is DataState.Processing)
        CurrentClassLoadingIndicator()
    else{
        Column(
            modifier = Modifier
                .background(
                    MaterialTheme.colorScheme.background,
                    RoundedCornerShape(Dimensions.medium)
                )
                .fillMaxWidth()
                .padding(horizontal = Dimensions.medium, vertical = Dimensions.small),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimensions.tiny)
        ) {
            if (classDataState is DataState.Success){
                val currentClass = classDataState.data
                if (currentClass != null){
                    Text(
                        text = currentClass.oddData,
                        fontSize = Dimensions.textBasic,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Dimensions.large),
                        thickness = 1.dp
                    )

                    Text(
                        text = currentClass.evenData,
                        fontSize = Dimensions.textBasic,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                CircleShape
                            )
                            .padding(horizontal = Dimensions.medium)
                    ) {
                        Text(
                            text = "${currentClass.num} | ${currentClass.time}",
                            fontSize = Dimensions.textBasic,
                            fontWeight = FontWeight.W600,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }else{
                    Text(
                        text = stringResource(R.string.nothing_there),
                        fontSize = Dimensions.textLarge,
                        fontWeight = FontWeight.W600,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            else if (classDataState is DataState.Failure){
                Text(
                    text = stringResource(R.string.something_went_wrong),
                    fontSize = Dimensions.textLarge,
                    fontWeight = FontWeight.W600,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    Button(
        {
            navController.navigate(NavRoutes.CLASSES)
        }
    ) {
        Text(
            text = stringResource(R.string.classes_schedule),
            fontSize = Dimensions.textMedium,
            fontWeight = FontWeight.W600
        )
    }
}

@Composable
fun HomeScreenLinks(){
    val navController = LocalNavController.current
    val homeScreenVM = LocalHomeScreenViewModel.current
    val uriHandler = LocalUriHandler.current

    val links = homeScreenVM.LinksFlow.collectAsState(DataState.Nothing()).value

    CompositionLocalProvider(
        LocalOverscrollFactory provides null
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = Dimensions.medium)
                .navigationBarsPadding()
                .clip(RoundedCornerShape(Dimensions.medium))
                .verticalScroll(ScrollState(0))
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(Dimensions.large),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                Modifier.clip(CircleShape),
                horizontalArrangement = Arrangement.spacedBy(Dimensions.tiny)
            ) {
                MenuButton(
                    stringResource(R.string.msun_website),
                    Modifier.weight(1f)
                ) {
                    uriHandler.openUri("https://www.msun.ru/")
                }
                MenuButton(
                    stringResource(R.string.course),
                    Modifier.weight(1f)
                ) {
                    uriHandler.openUri("https://course.msun.ru/login/index.php")
                }
            }

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(Dimensions.medium)),
                verticalArrangement = Arrangement.spacedBy(Dimensions.tiny)
            ) {
                MenuButton(stringResource(R.string.pdf_classes)) {
                    navController.navigate(NavRoutes.PDF_CLASSES)
                }
                MenuButton(stringResource(R.string.exams)) {
                    navController.navigate(NavRoutes.EXAMS)
                }
            }

            if (links is DataState.Success) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dimensions.medium)),
                    verticalArrangement = Arrangement.spacedBy(Dimensions.tiny)
                ) {
                    links.data.forEach { (name, link) ->
                        MenuIconButton(
                            label = name,
                            fontSize = Dimensions.textBasic,
                            painter = painterResource(R.drawable.new_window_24)
                        ) { uriHandler.openUri(link) }
                    }
                }
            }else{
                IconButton(
                    onClick = { homeScreenVM.loadLinks() },
                    enabled = links !is DataState.Processing,
                    colors = IconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    if (links is DataState.Processing){
                        CircularProgressIndicator(
                            modifier = Modifier.size(26.dp),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }else{
                        Icon(Icons.Default.KeyboardArrowDown, "",
                            modifier = Modifier.size(26.dp))
                    }
                }
            }
        }
    }
}

@Composable
@Preview(showSystemUi = true, showBackground = false)
fun HomeScreenPreview(){
    MSUNClassesTheme(darkTheme = true) {

    }
}