package com.snotradev.msunclasses.screens

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snotradev.msunclasses.LocalNavController
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.local.DataState
import com.snotradev.msunclasses.data.models.Link
import com.snotradev.msunclasses.data.models.LinkGroup
import com.snotradev.msunclasses.ui.composables.MenuButton
import com.snotradev.msunclasses.ui.composables.ScreenHeader
import com.snotradev.msunclasses.ui.composables.SomethingWentWrong
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.viewmodels.LinksListScreenViewModel
import com.snotradev.msunclasses.viewmodels.MainViewModel

sealed interface LinksListScreenEvent {
    data object ReturnButtonClicked: LinksListScreenEvent
    data object RetryButtonClicked: LinksListScreenEvent
    data class LinkButtonClicked(val link: String): LinksListScreenEvent
}

@Composable
fun LinksListScreenRoot(
    screenLabel: String,
    linksListViewModel: LinksListScreenViewModel,
    mainViewModel: MainViewModel
) {
    val linksState = linksListViewModel.linksLoader.observeAsStateWithLifecycle().value
    val hasErrors = mainViewModel.hasErrorsState.collectAsStateWithLifecycle().value
    val uriHandler = LocalUriHandler.current
    val navController = LocalNavController.current

    LinksListScreen(
        screenLabel,
        linksState,
        hasErrors
    ) { event ->
        when (event){
            is LinksListScreenEvent.ReturnButtonClicked -> { navController.navigateUp() }
            is LinksListScreenEvent.RetryButtonClicked -> { mainViewModel.retryFailed() }
            is LinksListScreenEvent.LinkButtonClicked -> { uriHandler.openUri(event.link) }
        }
    }
}

@Composable
fun LinksListScreen(
    screenLabel: String,
    linkGroupList: DataState<List<LinkGroup>>,
    hasErrors: Boolean,
    onEvent: (LinksListScreenEvent) -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenHeader(
            label = screenLabel,
            onReturnClick = { onEvent(LinksListScreenEvent.ReturnButtonClicked) }
        )

        SomethingWentWrong(
            visible = hasErrors,
            modifier = Modifier
                .padding(horizontal = Dimensions.medium)
                .padding(top = Dimensions.medium)
        ) { onEvent(LinksListScreenEvent.RetryButtonClicked) }

        if (linkGroupList is DataState.Success) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(ScrollState(0))
                    .padding(horizontal = Dimensions.medium)
                    .padding(top = Dimensions.medium)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
            ) {
                linkGroupList.data.forEach { groupedLinks ->
                    CategoryLabel(
                        label = groupedLinks.categoryTitle,
                        modifier = Modifier.padding(horizontal = Dimensions.medium)
                    )

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Dimensions.medium)),
                        verticalArrangement = Arrangement.spacedBy(Dimensions.tiny)
                    ) {
                        groupedLinks.links.forEach { link ->
                            MenuButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    onEvent(LinksListScreenEvent.LinkButtonClicked(link.value))
                                }
                            ) {
                                Text(
                                    text = link.name,
                                    fontSize = Dimensions.textBasic,
                                    fontWeight = FontWeight.W600,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = Dimensions.small, horizontal = Dimensions.large)
                                )
                            }
                        }
                    }
                }
            }
        }
        else if (linkGroupList is DataState.Processing){
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(45.dp),
                    strokeWidth = 5.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CategoryLabel(label: String, modifier: Modifier = Modifier){
    Text(
        text = label,
        fontSize = Dimensions.textLargest,
        fontWeight = FontWeight.W600,
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = modifier
    )
}

@Preview(showSystemUi = true)
@Composable
fun PDFClassesPreview(){
    MSUNClassesTheme(darkTheme = true, dynamicColor = false) {
        LinksListScreen(
            screenLabel = stringResource(R.string.pdf_schedule),
            linkGroupList = DataState.Success(listOf(
                LinkGroup(
                    categoryTitle = "Очная форма обучения",
                    links = listOf(
                        Link(
                            name = "214.41 группа Программирование Котлин 2026 Осень.pdf",
                            value = "test"
                        ),
                        Link(
                            name = "214.41 группа",
                            value = "test"
                        )
                    )
                ),
                LinkGroup(
                    categoryTitle = "Заочная форма обучения",
                    links = listOf(
                        Link(
                            name = "214.41 группа",
                            value = "test"
                        ),
                        Link(
                            name = "214.41 группа",
                            value = "test"
                        )
                    )
                )
            )),
            hasErrors = false
        ) { }
    }
}