package com.snotradev.msunclasses.screens

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
import com.snotradev.msunclasses.ui.composables.MenuPanel
import com.snotradev.msunclasses.ui.composables.QuickAccessEvent
import com.snotradev.msunclasses.ui.composables.QuickAccessItem
import com.snotradev.msunclasses.ui.composables.QuickAccessMenuButton
import com.snotradev.msunclasses.ui.composables.SomethingWentWrong
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.utilities.getLessonTimeByNumber
import com.snotradev.msunclasses.viewmodels.MainViewModel
import java.time.LocalDate
import java.time.LocalDateTime

sealed interface HomeScreenEvent {
    data object RetryButtonClicked: HomeScreenEvent
    data object ScheduleButtonClicked : HomeScreenEvent
    data object SettingButtonClicked : HomeScreenEvent
    data object MsunWebsiteButtonClicked : HomeScreenEvent
    data object CourseButtonClicked : HomeScreenEvent
    data object ScoresButtonClicked : HomeScreenEvent
    data class PDFScheduleEvent(val quickAccessEvent: QuickAccessEvent) : HomeScreenEvent
    data class PDFExamsEvent(val quickAccessEvent: QuickAccessEvent) : HomeScreenEvent
}

@Composable
fun HomeScreenRoot(mainViewModel: MainViewModel) {
    val navController = LocalNavController.current
    val uriHandler = LocalUriHandler.current

    val isWeekOdd = mainViewModel.isWeekOdd.observeAsStateWithLifecycle().value
    val schedule = mainViewModel.schedule.observeAsStateWithLifecycle().value
    val currentLessonNum = mainViewModel.currentLessonNum.collectAsStateWithLifecycle().value
    val userPreferences = mainViewModel.userPreferencesState.collectAsStateWithLifecycle().value
    val hasErrors = mainViewModel.hasErrorsState.collectAsStateWithLifecycle().value

    HomeScreen(
        quickAccessLessonsUri = userPreferences.cachedPdfScheduleUri,
        quickAccessExamsUri = userPreferences.cachedPdfExamUri,
        isWeekOdd = isWeekOdd,
        currentLessonNum = currentLessonNum,
        schedule = schedule,
        longBreak = userPreferences.longBreak,
        hasErrors = hasErrors
    ) { event ->
        when (event) {
            is HomeScreenEvent.RetryButtonClicked -> { mainViewModel.retryFailed() }
            is HomeScreenEvent.ScheduleButtonClicked -> { navController.navigate(NavRoutes.CLASSES) }
            is HomeScreenEvent.SettingButtonClicked -> { navController.navigate(NavRoutes.SETTINGS) }
            is HomeScreenEvent.MsunWebsiteButtonClicked -> { uriHandler.openUri("https://msun.ru/") }
            is HomeScreenEvent.CourseButtonClicked -> { uriHandler.openUri("https://course.msun.ru") }
            is HomeScreenEvent.ScoresButtonClicked -> {
                uriHandler.openUri("https://www.msun.ru/dir/edu/edu_monitor/code/users/login_student")
            }
            is HomeScreenEvent.PDFScheduleEvent -> {
                when (event.quickAccessEvent) {
                    QuickAccessEvent.MAIN_BUTTON_CLICKED -> { navController.navigate(NavRoutes.PDF_CLASSES) }
                    QuickAccessEvent.QUICK_ACCESS_ITEM_CLICKED -> { /*TODO*/ }
                    QuickAccessEvent.REMOVE_BUTTON_CLICKED -> { /*TODO*/ }
                }
            }
            is HomeScreenEvent.PDFExamsEvent -> {
                when (event.quickAccessEvent) {
                    QuickAccessEvent.MAIN_BUTTON_CLICKED -> { navController.navigate(NavRoutes.EXAMS) }
                    QuickAccessEvent.QUICK_ACCESS_ITEM_CLICKED -> { /*TODO*/ }
                    QuickAccessEvent.REMOVE_BUTTON_CLICKED -> { /*TODO*/ }
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    quickAccessLessonsUri: String,
    quickAccessExamsUri: String,
    isWeekOdd: DataState<Boolean>,
    currentLessonNum: Int?,
    schedule: DataState<WeeklySchedule>,
    longBreak: Boolean,
    hasErrors: Boolean,
    onEvent: (HomeScreenEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        HomeScreenHeader(isWeekOdd, currentLessonNum, schedule, longBreak) { onEvent(it) }

        SomethingWentWrong(hasErrors, Modifier.padding(horizontal = Dimensions.medium)) {
            onEvent(HomeScreenEvent.RetryButtonClicked)
        }

        HomeScreenFooter(quickAccessLessonsUri, quickAccessExamsUri) { onEvent(it) }
    }
}

@Composable
fun HomeScreenHeader(
    isWeekOdd: DataState<Boolean>,
    currentLessonNum: Int?,
    schedule: DataState<WeeklySchedule>,
    longBreak: Boolean,
    onEvent: (HomeScreenEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(bottomEnd = Dimensions.large, bottomStart = Dimensions.large)
            )
            .statusBarsPadding()
            .padding(horizontal = Dimensions.medium, vertical = Dimensions.small)
            .animateContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.small)
    ) {
        IsWeekOdd(isWeekOdd)
        CurrentLesson(currentLessonNum, schedule, longBreak)

        Button(
            onClick = { onEvent(HomeScreenEvent.ScheduleButtonClicked) }
        ) {
            Text(
                text = stringResource(R.string.lessons_schedule),
                fontSize = Dimensions.textMedium
            )
        }
    }

    /*Text(
        text = "Поле для заметок...",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = Dimensions.textMedium,
        fontStyle = FontStyle.Italic,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimensions.medium)
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.medium)
            )
            .padding(horizontal = Dimensions.medium, vertical = Dimensions.small)
    )*/
}

@Composable
fun CurrentLesson(
    currentLessonNum: Int?,
    schedule: DataState<WeeklySchedule>,
    longBreak: Boolean,
){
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
        when (schedule){
            is DataState.Processing -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(45.dp),
                    strokeWidth = 5.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            is DataState.Success -> {
                val dayOfWeek = LocalDate.now().dayOfWeek.ordinal
                val currentLesson = schedule.data
                    .dailyShedules.getOrNull(dayOfWeek)
                    ?.scheduleItems?.find { lesson ->
                        lesson.num == currentLessonNum
                    }

                if (currentLesson != null) {
                    val lessonTime = getLessonTimeByNumber(currentLesson.num, longBreak)
                    Text(
                        text = currentLesson.oddData,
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
                        text = currentLesson.evenData,
                        fontSize = Dimensions.textBasic,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${currentLesson.num} | ${lessonTime.start} - ${lessonTime.endInclusive}",
                        fontSize = Dimensions.textBasic,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.W600,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            .padding(horizontal = Dimensions.medium)
                    )
                }
                else {
                    Text(
                        text = stringResource(R.string.no_lessons),
                        fontSize = Dimensions.textMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.W600
                    )
                }
            }
            else -> {
                Text(
                    text = if (schedule is DataState.Failure)
                        stringResource(R.string.something_went_wrong)
                    else stringResource(R.string.no_group_selected),
                    fontSize = Dimensions.textMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.W600
                )
            }
        }
    }
}

@Composable
fun HomeScreenFooter(
    quickAccessLessonsUri: String,
    quickAccessExamsUri: String,
    onEvent: (HomeScreenEvent) -> Unit
){
    Column(
        modifier = Modifier
            .padding(horizontal = Dimensions.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        SettingsButton { onEvent(it) }
        MsunResources { onEvent(it) }

        QuickAccessMenuButton(
            label = stringResource(R.string.pdf_schedule),
            modifier = Modifier.fillMaxWidth(),
            onClick = { onEvent(HomeScreenEvent.PDFScheduleEvent(QuickAccessEvent.MAIN_BUTTON_CLICKED)) }
        ) {
            if (quickAccessLessonsUri.isNotEmpty()) {
                QuickAccessItem(
                    label = quickAccessLessonsUri,
                    onClick = {
                        onEvent(HomeScreenEvent.PDFScheduleEvent(QuickAccessEvent.QUICK_ACCESS_ITEM_CLICKED))
                    },
                    onRemoveClick = {
                        onEvent(HomeScreenEvent.PDFScheduleEvent(QuickAccessEvent.REMOVE_BUTTON_CLICKED))
                    }
                )
            }
        }

        QuickAccessMenuButton(
            label = stringResource(R.string.exams),
            modifier = Modifier.fillMaxWidth(),
            onClick = { onEvent(HomeScreenEvent.PDFExamsEvent(QuickAccessEvent.MAIN_BUTTON_CLICKED)) }
        ) {
            if (quickAccessExamsUri.isNotEmpty()) {
                QuickAccessItem(
                    label = quickAccessLessonsUri,
                    onClick = {
                        onEvent(HomeScreenEvent.PDFExamsEvent(QuickAccessEvent.QUICK_ACCESS_ITEM_CLICKED))
                    },
                    onRemoveClick = {
                        onEvent(HomeScreenEvent.PDFExamsEvent(QuickAccessEvent.REMOVE_BUTTON_CLICKED))
                    }
                )
            }
        }
    }
}

@Composable
fun SettingsButton(onClick: (HomeScreenEvent) -> Unit) {
    Text(
        text = stringResource(R.string.settings),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = Dimensions.textMedium,
        fontWeight = FontWeight.W600,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surfaceContainer, CircleShape)
            .clickable{ onClick(HomeScreenEvent.SettingButtonClicked) }
            .padding(horizontal = Dimensions.large, vertical = Dimensions.tiny)
    )
}

@Composable
fun MsunResources(onEvent: (HomeScreenEvent) -> Unit){
    Row(
        modifier = Modifier.clip(RoundedCornerShape(Dimensions.medium)),
        horizontalArrangement = Arrangement.spacedBy(Dimensions.tiny)
    ) {
        MenuPanel(
            stringResource(R.string.msun_website),
            painter = painterResource(R.drawable.outline_language_24),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { onEvent(HomeScreenEvent.MsunWebsiteButtonClicked) }
        MenuPanel(
            stringResource(R.string.course),
            painter = painterResource(R.drawable.outline_directions_boat_24),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { onEvent(HomeScreenEvent.CourseButtonClicked) }
        MenuPanel(
            stringResource(R.string.brs),
            painter = painterResource(R.drawable.outline_counter_5_24),
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { onEvent(HomeScreenEvent.ScoresButtonClicked) }
    }
}

@Composable
@Preview(showSystemUi = true, showBackground = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
)
fun HomeScreenPreview(){
    val schedule = listOf(
        DataState.Success(WeeklySchedule(
            groupName = "214.41",
            dailyShedules = listOf(
                DailySchedule(listOf(Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."))),
                DailySchedule(listOf(Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."))),
                DailySchedule(listOf(Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."))),
                DailySchedule(listOf(Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."))),
                DailySchedule(listOf(Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."))),
                DailySchedule(listOf(Lesson(num = 1, oddData = "Программирование Kotlin", evenData = "Котлинцев И. А."))),
            )
        )),
        DataState.Failure(Exception()),
        DataState.Processing,
        DataState.Empty
    )

    MSUNClassesTheme(darkTheme = true, dynamicColor = false) {
        HomeScreen (
            quickAccessLessonsUri = "214.41_2026_Осень.pdf",
            quickAccessExamsUri = "214.41_2026_Экзамены.pdf",
            isWeekOdd = DataState.Success(true),
            schedule = schedule[0],
            currentLessonNum = 1,
            longBreak = true,
            hasErrors = false
        ) {}
    }
}