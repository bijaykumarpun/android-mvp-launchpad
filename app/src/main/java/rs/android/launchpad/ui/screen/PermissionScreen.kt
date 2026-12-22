package rs.android.launchpad.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddModerator
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import rs.android.launchpad.R
import rs.android.launchpad.ui.components.PageScaffold

@Composable
fun PermissionScreen(
    onGrantPermissionTapped: () -> Unit

) {
    PageScaffold(
        content = {
            PermissionScreenContent(onGrantPermissionTapped = onGrantPermissionTapped)
        }
    )
}

@Composable
private fun PermissionScreenContent(
    onGrantPermissionTapped: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.AddModerator, contentDescription = "")
        Spacer(modifier = Modifier.height(21.dp))
        Text(
            stringResource(R.string.title_allow_required_permission),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(R.string.grant_usage_access_permission),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "• ${stringResource(R.string.msg_body_file_salety_and_app_data)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }


        Spacer(modifier = Modifier.height(28.dp))
        Button(onClick = onGrantPermissionTapped) {
            Text(
                stringResource(R.string.button_title_grant_permission),
                modifier = Modifier.padding(8.dp)
            )
        }

    }

}