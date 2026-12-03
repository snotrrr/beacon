package com.snotradev.msunclasses.screens

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.snotradev.msunclasses.BuildConfig
import com.snotradev.msunclasses.LocalNavController
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.models.UIThemes
import com.snotradev.msunclasses.data.models.UserPreferences
import com.snotradev.msunclasses.ui.composables.MenuButton
import com.snotradev.msunclasses.ui.composables.MenuSwitch
import com.snotradev.msunclasses.ui.composables.ScreenHeader
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.viewmodels.MainViewModel

sealed interface SettingsScreenEvent{
    data object ReturnButtonClicked: SettingsScreenEvent
    data class ThemeButtonClicked(val theme: UIThemes): SettingsScreenEvent
    data object DynamicColorsSwitchClicked: SettingsScreenEvent
    data object LongBreakSwitchClicked: SettingsScreenEvent
    data object TelegramButtonClicked: SettingsScreenEvent
    data object AnyBugsButtonClicked: SettingsScreenEvent
}

@Composable
fun SettingsScreenRoot(mainViewModel: MainViewModel) {
    val userPreferences = mainViewModel.userPreferencesState.collectAsStateWithLifecycle().value
    val navController = LocalNavController.current
    val uriHandler = LocalUriHandler.current

    val tgChannelUrl = stringResource(R.string.tg_channel_url)
    val direct = stringResource(R.string.tg_direct)

    SettingsScreen(
        preferences = userPreferences
    ) { event ->
        when (event) {
            is SettingsScreenEvent.DynamicColorsSwitchClicked -> {
                mainViewModel.setUserPreferences { prefs ->
                    prefs.copy(dynamicColors = !prefs.dynamicColors)
                }
            }
            is SettingsScreenEvent.LongBreakSwitchClicked -> {
                mainViewModel.setUserPreferences { prefs ->
                    prefs.copy(longBreak = !prefs.longBreak)
                }
            }
            is SettingsScreenEvent.ReturnButtonClicked -> navController.navigateUp()
            is SettingsScreenEvent.ThemeButtonClicked -> {
                mainViewModel.setUserPreferences { prefs ->
                    prefs.copy(theme = event.theme)
                }
            }
            is SettingsScreenEvent.TelegramButtonClicked -> {
                uriHandler.openUri(tgChannelUrl)
            }
            is SettingsScreenEvent.AnyBugsButtonClicked -> {
                uriHandler.openUri("$tgChannelUrl$direct")
            }
        }
    }
}

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onEvent: (SettingsScreenEvent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ScreenHeader(
            label = stringResource(R.string.settings),
            onReturnClick = { onEvent(SettingsScreenEvent.ReturnButtonClicked) }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Dimensions.medium)
                .navigationBarsPadding()
                .padding(horizontal = Dimensions.medium)
                .verticalScroll(ScrollState(0)),
            verticalArrangement = Arrangement.spacedBy(Dimensions.medium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AboutApp()

            Button(
                onClick = { onEvent(SettingsScreenEvent.TelegramButtonClicked) }
            ) {
                Text(
                    text = stringResource(R.string.telegram),
                    fontSize = Dimensions.textMedium
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Dimensions.large)
            ) {
                AppThemeBlock(
                    selectedTheme = preferences.theme,
                    dynamicColors = preferences.dynamicColors
                ) { onEvent(it) }

                MenuSwitch(
                    label = stringResource(R.string.long_break),
                    selected = preferences.longBreak,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Dimensions.medium))
                ) { onEvent(SettingsScreenEvent.LongBreakSwitchClicked) }

                MenuButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimensions.medium)),
                    onClick = { onEvent(SettingsScreenEvent.AnyBugsButtonClicked) }
                ) {
                    Text(
                        text = stringResource(R.string.any_bugs),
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
}

@Composable
fun AppThemeBlock(
    selectedTheme: UIThemes,
    dynamicColors: Boolean,
    onEvent: (SettingsScreenEvent) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Dimensions.medium)
    ) {
        Text(
            text = stringResource(R.string.theme_selector),
            fontSize = Dimensions.textLargest,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Dimensions.medium)
        )
        Column(
            modifier = Modifier.clip(RoundedCornerShape(Dimensions.medium)),
            verticalArrangement = Arrangement.spacedBy(Dimensions.tiny)
        ) {
            ThemesRadioButtons(selectedTheme = selectedTheme) { onEvent(it) }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MenuSwitch(
                    label = stringResource(R.string.dynamic_colors),
                    selected = dynamicColors,
                    modifier = Modifier.fillMaxWidth()
                ) { onEvent(SettingsScreenEvent.DynamicColorsSwitchClicked) }
            }
        }
    }
}

@Composable
fun AboutApp() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(Dimensions.large)
            ),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = Dimensions.medium, horizontal = Dimensions.large)
                .align(Alignment.CenterVertically)
                .weight(1f)
        ) {
            Text(
                text = "${stringResource(R.string.app_name)} ${BuildConfig.VERSION_NAME}",
                fontSize = Dimensions.textLargest,
                fontWeight = FontWeight.W600,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.developed_by),
                fontSize = Dimensions.textBasic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            painterResource(R.drawable.ic_launcher_foreground),
            null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(80.dp)
                .align(Alignment.Bottom)
        )
    }
}

@Composable
fun ThemesRadioButtons(selectedTheme: UIThemes, onSelect: (SettingsScreenEvent.ThemeButtonClicked) -> Unit){
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimensions.tiny)
    ) {
        UIThemes.entries.forEach { theme ->
            val animatedBackgroundColor = animateColorAsState(
                targetValue = if (theme == selectedTheme) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceContainer
            )
            val animatedTextColor = animateColorAsState(
                targetValue = if (theme == selectedTheme) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box(
                Modifier
                    .clickable(interactionSource = null, indication = LocalIndication.current) {
                        onSelect(SettingsScreenEvent.ThemeButtonClicked(theme))
                    }
                    .clip(RoundedCornerShape(Dimensions.tiny))
                    .background(animatedBackgroundColor.value)
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = Dimensions.small, horizontal = Dimensions.medium),
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = stringArrayResource(R.array.themes)[theme.ordinal],
                    fontSize = Dimensions.textBasic,
                    fontWeight = FontWeight.W600,
                    color = animatedTextColor.value,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showSystemUi = true)
@Composable
fun SettingsScreenPreview() {
    MSUNClassesTheme(darkTheme = true) {
        SettingsScreen(
            preferences = UserPreferences(
                theme = UIThemes.SYSTEM,
                dynamicColors = false,
                longBreak = true,
                cachedPdfExamUri = "",
                cachedPdfScheduleUri = ""
            )
        ) {}
    }
}