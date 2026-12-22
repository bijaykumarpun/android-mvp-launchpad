package rs.android.launchpad.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import rs.android.launchpad.R
import rs.android.launchpad.models.AppTheme
import rs.android.launchpad.ui.components.PageScaffold
import rs.android.launchpad.ui.components.PageTopBar

@Composable
fun SettingsScreen(
    onGetPremiumButtonTapped: () -> Unit,
    isUserPro: Boolean,
    // app theme
    appTheme: AppTheme,
    onThemeOptionTapped: () -> Unit,

    onRateAppTapped: () -> Unit,

    ) {
    PageScaffold(
        topAppBar = {

            PageTopBar(stringResource(R.string.page_title_settings))

        },
        content = {
            SettingsScreenContent(
                onGetPremiumButtonTapped, isUserPro = isUserPro,
                appTheme = appTheme,
                onThemeOptionTapped = onThemeOptionTapped,
                onRateAppTapped = onRateAppTapped

            )

        }
    )

}

@Composable
private fun SettingsScreenContent(
    onGetPremiumButtonTapped: () -> Unit,
    isUserPro: Boolean,
    appTheme: AppTheme,
    onThemeOptionTapped: () -> Unit,
    onRateAppTapped: () -> Unit
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 4.dp),
//        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (isUserPro.not()) {
            UpgradeSection(onGetPremiumButtonTapped)
            Spacer(modifier = Modifier.height(21.dp))
        }
        ThemeSection(appTheme, onThemeOptionTapped)
        RateAppSection(
            onRateAppTapped = onRateAppTapped
        )
    }

}

@Composable
fun ThemeSection(
    appTheme: AppTheme,
    onThemeOptionTapped: () -> Unit
) {
    ListItem(
        modifier = Modifier
//            .clip(RoundedCornerShape(12.dp))
            .clickable {
                onThemeOptionTapped.invoke()
            },
        headlineContent = {
            Text(
                stringResource(R.string.headline_theme),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        supportingContent = {
            Text(
                appTheme.getTitle(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        },
        trailingContent = {
            appTheme.getIcon()?.let {
                Image(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier
                        .size(21.dp),
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.secondary),

                    )
            }


        }
    )
}


@Composable
private fun RateAppSection(onRateAppTapped: () -> Unit) {
    ListItem(
        modifier = Modifier
//            .clip(RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(bottomStart = 12.dp, bottomEnd = 12.dp))

            .clickable {
                onRateAppTapped.invoke()
            },
        headlineContent = {
            Text(
                stringResource(R.string.headline_more_apps),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        supportingContent = {
            Text(
                stringResource(R.string.more_apps_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        },
        trailingContent = {
            Icon(
                Icons.Outlined.Cake,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    )
}

@Composable
private fun UpgradeSection(
    onGetPremiumButtonTapped: () -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            ListItem(
                modifier = Modifier.clickable {
                    onGetPremiumButtonTapped.invoke()
                },
                headlineContent = {
                    Text(
                        stringResource(R.string.headline_get_premium),
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                supportingContent = {
                    Text(
                        stringResource(R.string.get_premium_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                },
                trailingContent = {
                    Icon(
                        Icons.Filled.WorkspacePremium,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp),
                        contentDescription = ""

                    )

                }
            )

        }
    }


}
