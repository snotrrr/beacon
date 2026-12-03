package com.snotradev.msunclasses.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snotradev.msunclasses.LocalNavController
import com.snotradev.msunclasses.NavRoutes
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.local.DataState
import com.snotradev.msunclasses.data.models.DailySchedule
import com.snotradev.msunclasses.data.models.Lesson
import com.snotradev.msunclasses.data.models.WeeklySchedule
import com.snotradev.msunclasses.ui.composables.IsWeekOdd
import com.snotradev.msunclasses.ui.composables.ScreenHeader
import com.snotradev.msunclasses.ui.composables.SomethingWentWrong
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.utilities.getLessonTimeByNumber
import com.snotradev.msunclasses.viewmodels.MainViewModel
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

sealed interface ScheduleScreenEvent {
    data object RetryButtonClicked: ScheduleScreenEvent
    data object ReturnButtonClicked: ScheduleScreenEvent
    data object EditButtonCLicked: ScheduleScreenEvent
    data object ChangeGroupButtonClicked: ScheduleScreenEvent
}

@Composable
fun ScheduleScreenRoot(mainViewModel: MainViewModel){
    val navController = LocalNavController.current

    val hasErrors = mainViewModel.hasErrorsState.collectAsStateWithLifecycle().value
    val isWeekOdd = mainViewModel.isWeekOdd.observeAsStateWithLifecycle().value
    val schedule = mainViewModel.schedule.observeAsStateWithLifecycle().value
    val userPreferences = mainViewModel.userPreferencesState.collectAsStateWithLifecycle().value

    ScheduleScreen(
        isWeekOdd = isWeekOdd,
        schedule = schedule,
        hasErrors = hasErrors,
        longBreak = userPreferences.longBreak
    ) { event ->
        when (event) {
            is ScheduleScreenEvent.ReturnButtonClicked -> { navController.navigateUp() }
            is ScheduleScreenEvent.EditButtonCLicked -> { /*TODO*/ }
            is ScheduleScreenEvent.RetryButtonClicked -> { mainViewModel.retryFailed() }
            is ScheduleScreenEvent.ChangeGroupButtonClicked -> {
                navController.navigate(NavRoutes.GROUP_SELECTORS)
            }
        }
    }
}

@Composable
fun ScheduleScreen(
    isWeekOdd: DataState<Boolean>,
    schedule: DataState<WeeklySchedule>,
    longBreak: Boolean,
    hasErrors: Boolean,
    onEvent: (ScheduleScreenEvent) -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        ScreenHeader(
            label = stringResource(R.string.lessons_schedule),
            onReturnClick = { onEvent(ScheduleScreenEvent.ReturnButtonClicked) }
        ) {
            ScheduleHeaderActions { onEvent(it) }
        }

        SomethingWentWrong(hasErrors, Modifier.padding(horizontal = Dimensions.medium)) {
            onEvent(ScheduleScreenEvent.RetryButtonClicked)
        }

        IsWeekOdd(isWeekOdd, Modifier.padding(horizontal = Dimensions.medium))

        if (schedule is DataState.Success){
            GroupName(schedule.data.groupName)
            SchedulePager(schedule.data, longBreak)
        }
        else if (schedule is DataState.Processing) {
            Box(
                Modifier.fillMaxSize(),
                Alignment.Center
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
fun ScheduleHeaderActions(onEvent: (ScheduleScreenEvent) -> Unit) {
    Row(
        modifier = Modifier
            .height(IntrinsicSize.Min)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            modifier = Modifier
                .clip(RoundedCornerShape(Dimensions.tiny)),
            onClick = { onEvent(ScheduleScreenEvent.ChangeGroupButtonClicked) }
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.edit),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        VerticalDivider(
            modifier = Modifier.fillMaxHeight(0.6f),
            thickness = 2.dp
        )
        IconButton(
            modifier = Modifier.clip(RoundedCornerShape(Dimensions.tiny)),
            onClick = { onEvent(ScheduleScreenEvent.EditButtonCLicked) }
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = stringResource(R.string.edit),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DaysOfWeek(daysCount: Int, selected: Int, onClick: (Int) -> Unit){
    Row(
        modifier = Modifier
            .padding(horizontal = Dimensions.medium)
            .height(IntrinsicSize.Min)
            .horizontalScroll(ScrollState(0)),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.tiny)
    ) {
        for(i in 0..daysCount - 1) {
            val animatedContainerColor = animateColorAsState(
                targetValue = if (selected == i) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceContainer
            )
            val animatedContentColor = animateColorAsState(
                targetValue = if (selected == i) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            val animatedContainerShape = animateDpAsState(
                targetValue = if (selected == i) 100.dp else Dimensions.medium
            )
            
            Box(
                modifier = Modifier
                    .background(
                        animatedContainerColor.value,
                        RoundedCornerShape(animatedContainerShape.value)
                    )
                    .clickable { onClick(i) }
                    .fillMaxHeight()
                    .aspectRatio(1f, true),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = DayOfWeek.of(i + 1).getDisplayName(TextStyle.SHORT, Locale.forLanguageTag("ru")).replaceFirstChar { it.uppercase() },
                    fontSize = Dimensions.textMedium,
                    fontWeight = FontWeight.W600,
                    color = animatedContentColor.value,
                    modifier = Modifier.padding(Dimensions.medium)
                )
            }
        }
    }
}

@Composable
fun SchedulePager(
    schedule: WeeklySchedule,
    longBreak: Boolean
){
    val pagerCoroutineScope = rememberCoroutineScope()
    val dayOfWeek = LocalDate.now().dayOfWeek
    val pagerState = rememberPagerState(
        initialPage = if (dayOfWeek.ordinal < schedule.dailyShedules.size) dayOfWeek.ordinal else 0
    ) { schedule.dailyShedules.size }

    DaysOfWeek(
        daysCount = schedule.dailyShedules.size,
        selected = pagerState.currentPage
    ) { pagerCoroutineScope.launch { pagerState.animateScrollToPage(it) } }

    HorizontalPager(
        verticalAlignment = Alignment.Top,
        state = pagerState,
        pageSpacing = Dimensions.medium
    ) { pageNum ->
        SchedulePage(schedule.dailyShedules[pageNum], longBreak)
    }
}

@Composable
fun SchedulePage(
    dailySchedule: DailySchedule,
    longBreak: Boolean
){
    Column(
        modifier = Modifier
            .padding(horizontal = Dimensions.medium)
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.large)
            )
            .padding(Dimensions.medium)
            .clip(RoundedCornerShape(Dimensions.medium))
            .verticalScroll(ScrollState(0)),
        verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        for (item in dailySchedule.scheduleItems){
            LessonItem(item, longBreak)
        }
    }
}

@Composable
fun LessonItem(lesson: Lesson, longBreak: Boolean){
    val lessonTime = getLessonTimeByNumber(lesson.num, longBreak)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.background,
                RoundedCornerShape(Dimensions.medium))
            .padding(horizontal = Dimensions.medium, vertical = Dimensions.small),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.tiny)
    ) {
        Text(
            text = lesson.oddData,
            fontSize = Dimensions.textBasic,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth()
        )
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimensions.large)
        )
        Text(
            text = lesson.evenData,
            fontSize = Dimensions.textBasic,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "${lesson.num} | ${lessonTime.start} - ${lessonTime.endInclusive}",
            fontSize = Dimensions.textBasic,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.W600,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                .padding(horizontal = Dimensions.medium)
        )
    }
}

@Composable
fun GroupName(groupName: String) {
    Box(
        Modifier
            .padding(horizontal = Dimensions.medium)
            .background(
                MaterialTheme.colorScheme.secondary,
                CircleShape
            )
            .fillMaxWidth()
            .padding(horizontal = Dimensions.small, vertical = Dimensions.tiny),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${stringResource(R.string.group)}: $groupName",
            color = MaterialTheme.colorScheme.onSecondary,
            fontWeight = FontWeight.W600,
            fontSize = Dimensions.textMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
@Preview (showSystemUi = true, showBackground = false)
fun ScheduleScreenPreview(){
    val schedule = listOf(
        DataState.Success(WeeklySchedule(
            groupName = "214.41",
            dailyShedules = listOf(
                DailySchedule(listOf(
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    )),
                DailySchedule(listOf(
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                )),DailySchedule(listOf(
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                )),DailySchedule(listOf(
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                )),DailySchedule(listOf(
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                    Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."),
                )),
            )
        )),
        DataState.Failure(Exception()),
        DataState.Processing,
        DataState.Empty
    )

    MSUNClassesTheme(darkTheme = true, dynamicColor = false) {
        ScheduleScreen(
            isWeekOdd = DataState.Success(true),
            schedule = schedule[0],
            hasErrors = false,
            longBreak = true
        ) {}
    }
}