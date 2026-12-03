package com.snotradev.msunclasses.screens

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snotradev.msunclasses.LocalNavController
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.local.DataState
import com.snotradev.msunclasses.data.models.SelectorData
import com.snotradev.msunclasses.data.models.SelectorOption
import com.snotradev.msunclasses.ui.composables.MenuButton
import com.snotradev.msunclasses.ui.composables.ScreenHeader
import com.snotradev.msunclasses.ui.composables.SomethingWentWrong
import com.snotradev.msunclasses.ui.composables.StepsDisplay
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.viewmodels.GroupSelectorViewModel
import com.snotradev.msunclasses.viewmodels.MainViewModel

sealed interface GroupSelectorScreenEvent {
    data object RetryButtonClicked: GroupSelectorScreenEvent
    data object ReturnButtonClicked: GroupSelectorScreenEvent
    data class OptionSelected(val option: SelectorOption): GroupSelectorScreenEvent
}

@Composable
fun GroupSelectorScreenRoot(
    mainViewModel: MainViewModel,
    groupSelectorViewModel: GroupSelectorViewModel
) {
    val navController = LocalNavController.current

    val currentStepIndex = groupSelectorViewModel.stepsDoneState.collectAsStateWithLifecycle().value
    val selectorState = groupSelectorViewModel.selectorDataLoader.observeAsStateWithLifecycle().value
    val hasErrors = mainViewModel.hasErrorsState.collectAsStateWithLifecycle().value

    BackHandler {
        if (currentStepIndex > 0) groupSelectorViewModel.loadPreviousStep()
        else navController.navigateUp()
    }

    GroupSelectorScreen(
        currentStepIndex = currentStepIndex,
        selectorData = selectorState,
        hasErrors = hasErrors
    ) { event ->
        when (event) {
            is GroupSelectorScreenEvent.ReturnButtonClicked -> { navController.navigateUp() }
            is GroupSelectorScreenEvent.OptionSelected -> {
                if (currentStepIndex < 2) groupSelectorViewModel.selectOption(event.option)
                else {
                    mainViewModel.setScheduleSelector(event.option.value)
                    navController.navigateUp()
                }
            }
            is GroupSelectorScreenEvent.RetryButtonClicked -> { mainViewModel.retryFailed() }
        }
    }
}

@Composable
fun GroupSelectorScreen(
    currentStepIndex: Int,
    selectorData: DataState<SelectorData>,
    hasErrors: Boolean,
    onEvent: (GroupSelectorScreenEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        ScreenHeader(
            label = stringResource(R.string.group_selectors),
            onReturnClick = { onEvent(GroupSelectorScreenEvent.ReturnButtonClicked) }
        )

        StepsDisplay(3, currentStepIndex, Modifier.padding(horizontal = Dimensions.medium))
        SomethingWentWrong(hasErrors, Modifier.padding(horizontal = Dimensions.medium)) {
            onEvent(GroupSelectorScreenEvent.RetryButtonClicked)
        }
        GroupSelector(selectorData) { onEvent(it) }
    }
}

@Composable
fun GroupSelector(
    selectorData: DataState<SelectorData>,
    onEvent: (GroupSelectorScreenEvent) -> Unit
) {
    AnimatedContent(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
        targetState = selectorData,
        transitionSpec = {
            if (initialState is DataState.Success) {
                ContentTransform(
                    targetContentEnter = EnterTransition.None,
                    initialContentExit = fadeOut() + slideOutHorizontally { -it/10 },
                    sizeTransform = null
                )
            }
            else if (targetState is DataState.Success) {
                ContentTransform(
                    targetContentEnter = fadeIn() + slideInHorizontally { it/10 },
                    initialContentExit = ExitTransition.None,
                    sizeTransform = null
                )
            }
            else {
                ContentTransform(
                    targetContentEnter = EnterTransition.None,
                    initialContentExit = ExitTransition.None,
                    sizeTransform = null
                )
            }
        }
    ) { targetState ->
        if (targetState is DataState.Success) {
            Column(
                verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
            ) {
                Text(
                    text = targetState.data.selectorName,
                    fontSize = Dimensions.textLargest,
                    fontWeight = FontWeight.W600,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = Dimensions.large)
                )

                Column(
                    modifier = Modifier
                        .padding(horizontal = Dimensions.medium)
                        .clip(RoundedCornerShape(Dimensions.medium))
                        .verticalScroll(ScrollState(0)),
                    verticalArrangement = Arrangement.spacedBy(Dimensions.tiny)
                ) {
                    targetState.data.options.forEach { option ->
                        MenuButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onEvent(GroupSelectorScreenEvent.OptionSelected(option)) }
                        ) {
                            Text(
                                text = option.name,
                                fontSize = Dimensions.textMedium,
                                fontWeight = FontWeight.W600,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .padding(horizontal = Dimensions.large, vertical = Dimensions.medium)
                            )
                        }
                    }
                }
            }
        }else if (targetState is DataState.Processing){
            Box(
                modifier = Modifier.fillMaxSize(),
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

@Preview (showSystemUi = true)
@Composable
fun GroupSelectorPreview() {
    MSUNClassesTheme(darkTheme = true) {
        val selectorData = DataState.Success(
            SelectorData(
                "Выберите группу:",
                listOf(SelectorOption("123", "test"), SelectorOption("123", "test"))
            )
        )

        GroupSelectorScreen(
            1,
            selectorData,
            true
        ) {

        }
    }
}