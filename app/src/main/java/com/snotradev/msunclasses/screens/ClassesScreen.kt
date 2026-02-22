package com.snotradev.msunclasses.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.LocalOverscrollFactory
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snotradev.msunclasses.LocalMainViewModel
import com.snotradev.msunclasses.LocalNavController
import com.snotradev.msunclasses.NavRoutes
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.ClassDay
import com.snotradev.msunclasses.data.ClassWeek
import com.snotradev.msunclasses.data.DataState
import com.snotradev.msunclasses.data.StudyClass
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.utilities.ScreenHeaderWithAction
import com.snotradev.msunclasses.utilities.SomethingWentWrong
import java.time.LocalDateTime

@Composable
fun ClassesScreen(){
    val navController = LocalNavController.current
    val mainVM = LocalMainViewModel.current

    val classesDataState = mainVM.classesFlow.collectAsState(DataState.Nothing()).value
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        ScreenHeaderWithAction(
            label = stringResource(R.string.classes_schedule),
            returnIcon = Icons.AutoMirrored.Default.ArrowBack,
            actionIcon = Icons.Default.Clear,
            onReturnClick = { navController.navigateUp() }
        ) { navController.navigate(NavRoutes.GROUP_SELECTORS) }

        AnimatedVisibility(
            visible = mainVM.retryManager.hasToRetryByContextStateFlow.collectAsState().value
        ) {
            SomethingWentWrong {
                mainVM.retryManager.invokeAll()
            }
        }

        Classes(classesDataState)
    }
}

@Composable
fun Classes(classesDataState: DataState<ClassWeek>){
    if (classesDataState is DataState.Success) {
        val classes = classesDataState.data
        val pagerState = rememberPagerState(
            initialPage = if (classes.days.size >= LocalDateTime.now().dayOfWeek.value)
                LocalDateTime.now().dayOfWeek.value - 1
            else 0
        ) { classes.days.size }

        Text(
            text = "${stringResource(R.string.group)}: ${classes.groupName}",
            fontSize = Dimensions.textMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .padding(horizontal = Dimensions.medium)
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.surfaceContainer,
                    CircleShape
                )
                .padding(vertical = Dimensions.tiny)
        )

        HorizontalPager(pagerState,
            pageSpacing = Dimensions.medium,
            verticalAlignment = Alignment.Top
        ) { page ->
            Day(classes.days[page])
        }
    }
    else if (classesDataState is DataState.Processing){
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

@Composable
fun Day(day: ClassDay){
    CompositionLocalProvider(
        LocalOverscrollFactory provides null
    ) {
        Column(
            Modifier
                .padding(horizontal = Dimensions.medium)
                .navigationBarsPadding()
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.surfaceContainer,
                    RoundedCornerShape(Dimensions.large)
                )
                .verticalScroll(ScrollState(0))
                .padding(horizontal = Dimensions.medium)
        ) {
            Text(
                text = day.dayName,
                fontSize = Dimensions.textLargest,
                fontWeight = FontWeight.W600,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(Dimensions.medium)
            )

            day.classes.forEach {
                StudyClass(it)
            }
        }
    }
}

@Composable
fun StudyClass(studyClass: StudyClass){
    Column(
        modifier = Modifier
            .padding(bottom = Dimensions.medium)
            .background(
                MaterialTheme.colorScheme.background,
                RoundedCornerShape(Dimensions.medium)
            )
            .fillMaxWidth()
            .padding(horizontal = Dimensions.medium, vertical = Dimensions.small),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimensions.tiny)
    ) {
        Text(
            text = studyClass.oddData,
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
            text = studyClass.evenData,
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
                text = "${studyClass.num} | ${studyClass.time}",
                fontSize = Dimensions.textBasic,
                fontWeight = FontWeight.W600,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}