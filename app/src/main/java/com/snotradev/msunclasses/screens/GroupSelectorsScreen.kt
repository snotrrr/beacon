package com.snotradev.msunclasses.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snotradev.msunclasses.LocalMainViewModel
import com.snotradev.msunclasses.LocalNavController
import com.snotradev.msunclasses.NavRoutes
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.DataState
import com.snotradev.msunclasses.data.Selector
import com.snotradev.msunclasses.data.SelectorData
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.utilities.Hint
import com.snotradev.msunclasses.utilities.MenuButton
import com.snotradev.msunclasses.utilities.ScreenHeader
import com.snotradev.msunclasses.utilities.SomethingWentWrong
import com.snotradev.msunclasses.utilities.StepsDisplay
import com.snotradev.msunclasses.viewmodels.GroupSelectorsViewModel

@Composable
fun GroupSelectorsScreen(selectorVM: GroupSelectorsViewModel){
    val navController = LocalNavController.current
    val mainVM = LocalMainViewModel.current

    val selectorData = selectorVM.selectorDataStateFlow.collectAsState(DataState.Nothing()).value

    BackHandler {
        if (selectorVM.stepsDoneStateFlow.value > 0){
            selectorVM.loadPreviousStep()
        }else
            navController.navigateUp()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        ScreenHeader(
            label = stringResource(R.string.group_selectors),
            returnIcon = Icons.Default.Clear
        ) { navController.navigateUp() }

        AnimatedVisibility(
            visible = mainVM.retryManager.hasToRetryByContextStateFlow.collectAsState().value
        ) {
            SomethingWentWrong {
                mainVM.retryManager.invokeAll()
            }
        }

        val step = selectorVM.stepsDoneStateFlow.collectAsState().value
        StepsDisplay(3,
            step,
            Modifier.padding(horizontal = Dimensions.medium).padding(top = Dimensions.medium))

        Selector(
            enabled = selectorData is DataState.Success,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Dimensions.medium),
            dataState = selectorData
        ) {
            if (selectorData is DataState.Success) {
                if (step < 2) {
                    selectorVM.selectOption(it)
                    selectorVM.loadSelectorData()
                } else {
                    mainVM.setSelector(Selector(
                        value = selectorData.data.optionValuesList[it],
                        type = Selector.SelectorType.HTML
                    ))
                    navController.navigateUp()
                }
            }
        }

        Hint(stringResource(R.string.cant_find_group),
            Modifier
                .padding(top = Dimensions.large)
                .fillMaxWidth()
                .padding(horizontal = Dimensions.large))
        MenuButton(
            stringResource(R.string.pdf_classes),
            Modifier
                .padding(horizontal = Dimensions.medium)
                .clip(RoundedCornerShape(Dimensions.medium))
        ) {
            navController.navigate(NavRoutes.PDF_CLASSES)
        }
    }
}

@Composable
fun Selector(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    dataState: DataState<SelectorData>,
    onSet: (Int) -> Unit
){
    val expandedState = remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .animateContentSize()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.large)
                )
            .fillMaxWidth()
            .clickable(enabled = enabled, interactionSource = null, indication = null){
                expandedState.value = !expandedState.value
            }
    ) {
        Text(
            text = if (dataState is DataState.Success) dataState.data.selectorName else "",
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.W600,
            fontSize = Dimensions.textMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = Dimensions.large, Dimensions.medium)
        )

        if (dataState is DataState.Success) {

            AnimatedVisibility(expandedState.value) {
                Column(
                    modifier = Modifier
                        .padding(
                            start = Dimensions.tiny,
                            end = Dimensions.tiny,
                            bottom = Dimensions.tiny
                        )
                        .background(
                            MaterialTheme.colorScheme.surfaceContainerLow,
                            RoundedCornerShape(Dimensions.large - Dimensions.tiny)
                        )
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .verticalScroll(ScrollState(0))
                        .padding(vertical = Dimensions.tiny)
                ) {
                    dataState.data.optionNamesList.forEachIndexed { index, option ->
                        Text(
                            text = option,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = Dimensions.textMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(Dimensions.large - Dimensions.tiny))
                                .clickable(
                                    enabled = expandedState.value,
                                    interactionSource = null,
                                    indication = LocalIndication.current
                                ) {
                                    expandedState.value = false
                                    onSet(index)
                                }
                                .padding(vertical = Dimensions.small, horizontal = Dimensions.large)
                        )
                    }
                }
            }
        }
    }
}