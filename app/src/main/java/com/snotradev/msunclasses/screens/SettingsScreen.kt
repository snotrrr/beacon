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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.snotradev.msunclasses.BuildConfig
import com.snotradev.msunclasses.LocalMainViewModel
import com.snotradev.msunclasses.LocalNavController
import com.snotradev.msunclasses.R
import com.snotradev.msunclasses.data.DataState
import com.snotradev.msunclasses.data.UIThemes
import com.snotradev.msunclasses.ui.theme.MSUNClassesTheme
import com.snotradev.msunclasses.utilities.Dimensions
import com.snotradev.msunclasses.utilities.MenuButton
import com.snotradev.msunclasses.utilities.MenuSwitch
import com.snotradev.msunclasses.utilities.ScreenHeader

@Composable
fun SettingsScreen(){
    val mainVM = LocalMainViewModel.current
    val navController = LocalNavController.current
    val uriHandler = LocalUriHandler.current

    Column() {
        ScreenHeader(
            label = stringResource(R.string.settings),
            returnIcon = Icons.AutoMirrored.Default.ArrowBack,
        ) { navController.navigateUp() }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(ScrollState(0))
                .padding(top = Dimensions.medium)
                .padding(horizontal = Dimensions.medium),
            horizontalAlignment = Alignment.Start
        ) {
            AboutApp()
            Button(
                onClick = {
                    uriHandler.openUri("https://t.me/snotrastuff")
                },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = Dimensions.tiny, bottom = Dimensions.medium)
            ) {
                Text(
                    text = stringResource(R.string.telegram),
                    fontSize = Dimensions.textMedium,
                    fontWeight = FontWeight.W600
                )
            }

            val preferences = mainVM.preferencesStateFlow.collectAsState().value
            if (preferences is DataState.Success) {
                Title(
                    title = stringResource(R.string.theme_selector),
                    modifier = Modifier
                        .padding(bottom = Dimensions.small, start = Dimensions.large)
                )
                Column(
                    Modifier.clip(RoundedCornerShape(Dimensions.medium))
                ) {
                    ThemesRadioButtons(preferences.data.theme) {
                        mainVM.setUITheme(UIThemes.entries[it])
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        MenuSwitch(
                            label = stringResource(R.string.dynamic_colors),
                            selected = preferences.data.dynamicColors,
                            modifier = Modifier.padding(top = Dimensions.tiny)
                        ) { mainVM.setDynamicColor(!preferences.data.dynamicColors) }
                    }
                }

                MenuSwitch(
                    label = stringResource(R.string.long_break),
                    selected = preferences.data.longBreak,
                    modifier = Modifier.padding(top = Dimensions.large)
                        .clip(RoundedCornerShape(Dimensions.medium))
                ) {
                    mainVM.setLongBreak(!preferences.data.longBreak)
                }

                MenuButton(
                    label = stringResource(R.string.any_bugs),
                    modifier = Modifier.padding(top = Dimensions.large)
                        .clip(RoundedCornerShape(Dimensions.medium))
                ) {
                    uriHandler.openUri("https://t.me/snotrastuff?direct")
                }
            }
        }
    }
}

@Composable
fun Title(title: String, modifier: Modifier = Modifier){
    Text(
        text = title,
        fontSize = Dimensions.textMedium,
        fontWeight = FontWeight.W600,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

@Composable
fun AboutApp(){
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimensions.large))
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier
            .padding(horizontal = Dimensions.large, vertical = Dimensions.medium)
            .fillMaxWidth()
            .weight(1f)
            .align(Alignment.CenterVertically)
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
fun ThemesRadioButtons(selectedTheme: UIThemes, onSelect: (Int) -> Unit){

    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimensions.tiny)
    ) {
        for (i in 0..2){
            val BaseBackgroundColor = MaterialTheme.colorScheme.surfaceContainer
            var backgroundColorState by remember { mutableStateOf(BaseBackgroundColor) }

            val BaseTextColor = MaterialTheme.colorScheme.onSurfaceVariant
            var textColorState by remember { mutableStateOf(BaseTextColor) }

            if (i == selectedTheme.ordinal){
                backgroundColorState = MaterialTheme.colorScheme.primary
                textColorState = MaterialTheme.colorScheme.onPrimary
            }
            else {
                backgroundColorState = MaterialTheme.colorScheme.surfaceContainer
                textColorState = MaterialTheme.colorScheme.onSurfaceVariant
            }

            val animatedBackgroundColor = animateColorAsState(backgroundColorState)
            val animatedTextColor = animateColorAsState(textColorState)

            Box(
                Modifier
                    .clickable(interactionSource = null, indication = LocalIndication.current) {
                        onSelect(i)
                    }
                    .clip(RoundedCornerShape(Dimensions.tiny))
                    .background(animatedBackgroundColor.value)
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = Dimensions.small, horizontal = Dimensions.medium),
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = stringArrayResource(R.array.themes)[i],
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
fun SettingsPreview(){
    MSUNClassesTheme(dynamicColor = false, darkTheme = true) {
    }
}