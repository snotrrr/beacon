package com.snotradev.msunclasses.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.snotradev.msunclasses.LocalMainViewModel
import com.snotradev.msunclasses.LocalNavController
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.DataState
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.utilities.MenuIconButton
import com.snotradev.msunclasses.utilities.ScreenHeader
import com.snotradev.msunclasses.utilities.SomethingWentWrong
import com.snotradev.msunclasses.viewmodels.LinksListScreenViewModel

@Composable
fun LinksListScreen(
    label: String,
    linksListVM: LinksListScreenViewModel,
    onLinkClick: (Map.Entry<String, String>) -> Unit = {}
){
    val navController = LocalNavController.current
    val mainVM = LocalMainViewModel.current
    val uriHandler = LocalUriHandler.current
    
    val titledLinks = linksListVM.linksStateFlow.collectAsState(DataState.Nothing()).value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenHeader(
            label = label,
            returnIcon = Icons.AutoMirrored.Default.ArrowBack) {
            navController.navigateUp()
        }

        AnimatedVisibility(
            visible = mainVM.retryManager.hasToRetryByContextStateFlow.collectAsState().value
        ) {
            SomethingWentWrong {
                mainVM.retryManager.invokeAll()
            }
        }

        if (titledLinks is DataState.Success) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(ScrollState(0))
                    .padding(Dimensions.medium),
                verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
            ) {
                titledLinks.data.forEach { titledLink ->
                    CategoryLabel(titledLink.key)

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(Dimensions.medium)),
                        verticalArrangement = Arrangement.spacedBy(Dimensions.tiny)
                    ) {
                        titledLink.value.forEach { link ->
                            MenuIconButton(
                                label = link.key,
                                fontSize = Dimensions.textBasic,
                                painter = painterResource(R.drawable.new_window_24)
                            ) {
                                onLinkClick(link)
                                uriHandler.openUri(link.value)
                            }
                        }
                    }
                }
            }
        }
        else if (titledLinks is DataState.Processing){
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
fun CategoryLabel(label: String){
    Text(
        text = label,
        fontSize = Dimensions.textLargest,
        fontWeight = FontWeight.W600,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Preview(showSystemUi = true)
@Composable
fun PDFClassesPreview(){
    MSUNClassesTheme(darkTheme = true, dynamicColor = false) {
        //PDFClassesScreen()
    }
}