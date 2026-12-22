package rs.android.launchpad.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.SignalWifiStatusbarConnectedNoInternet4
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import rs.android.launchpad.R
import rs.android.launchpad.models.ProductDetailDisplayModel
import rs.android.launchpad.ui.components.IconButton
import rs.android.launchpad.ui.components.PageScaffold
import rs.android.launchpad.ui.components.PageTopBar
import rs.android.launchpad.util.constants.UiConstants

@Composable
fun PaywallScreen(
    products: List<ProductDetailDisplayModel>,
    isEarlyBirdPricing: Boolean?,
    onToggleEarlyBirdPricing: () -> Unit,
    onContinueButtonTapped: (id: String) -> Unit,
    onNavigateBackRequested: () -> Unit,
    onRestorePurchaseTapped: () -> Unit,
    onPrivacyAndTermsTapped: () -> Unit,
    onRefreshPurchaseOptionsTapped: () -> Unit,
    systemAppsSize: Int?,
) {
    PageScaffold(
        topAppBar = {
            PageTopBar(endIconComponent = {
                IconButton(Icons.Filled.Close, onTapped = onNavigateBackRequested)
            })
        },
        content = {
            if (products.isNotEmpty()) {
                PaywallScreenContent(
                    products = products,
                    isEarlyBirdPricing = isEarlyBirdPricing,
                    onToggleEarlyBirdPricing = onToggleEarlyBirdPricing,
                    onContinueButtonTapped = onContinueButtonTapped,
                    onRestorePurchaseTapped = onRestorePurchaseTapped,
                    onPrivacyAndTermsTapped = onPrivacyAndTermsTapped,
                )
            } else {
                RefreshSection(onRefreshButtonTapped = onRefreshPurchaseOptionsTapped)
            }
        }
    )
}

@Composable
private fun PaywallScreenContent(
    products: List<ProductDetailDisplayModel>,
    isEarlyBirdPricing: Boolean?,
    onToggleEarlyBirdPricing: () -> Unit,
    onContinueButtonTapped: (id: String) -> Unit,
    onRestorePurchaseTapped: () -> Unit,
    onPrivacyAndTermsTapped: () -> Unit,

) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        var selectedProductId by remember { mutableStateOf(products.first().id) }
//        LaunchedEffect(isEarlyBirdPricing) {
//            selectedProductId = ""
//        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.align(Alignment.Center)) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier
                        .size(78.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .graphicsLayer {
                            scaleX = 1.3f
                            scaleY = 1.3f
                        }
                )
                ProLabel(modifier = Modifier.align(Alignment.BottomEnd))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Premium",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SingleFeatureDescription(
                Icons.Outlined.RocketLaunch,
                "Feature 1"
            )

//            SingleFeatureDescription(
//                icon = Icons.Filled.Security,
//                feat = "Feature 1",

//                onClickableStringTapped = onNavigateToSystemApps
//            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        isEarlyBirdPricing?.let {
            Spacer(modifier = Modifier.height(8.dp))
            EarlyBirdPricingOption(isEarlyBirdPricing, onToggle = onToggleEarlyBirdPricing)
        }
        Spacer(modifier = Modifier.height(28.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            products.forEach { product ->
                SinglePricingOption(
                    product.price,
                    title = stringResource(product.title),
                    bodies = product.messages.map { stringResource(it.resId, *it.args) },
                    isSelected = selectedProductId == product.id,
                    onTapped = {
                        selectedProductId = product.id
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
        Button(
            colors = ButtonDefaults.buttonColors().copy(
                containerColor = Color(0xFF009688),
                contentColor = Color.White
            ),
            onClick = {
                if (selectedProductId.isNotEmpty()) {
                    onContinueButtonTapped.invoke(selectedProductId)
                }

            }, modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue", modifier = Modifier.padding(12.dp))
        }
        Spacer(modifier = Modifier.height(28.dp))
        DisclaimerSection(
            onRestorePurchaseTapped = onRestorePurchaseTapped,
            onPrivacyAndTermsTapped = onPrivacyAndTermsTapped
        )


    }

}

@Composable
private fun ProLabel(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(UiConstants.PREMIUM_LABEL_COLOR))
    ) {
        Text(
            "Pro",
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun RefreshSection(onRefreshButtonTapped: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Outlined.SignalWifiStatusbarConnectedNoInternet4, contentDescription = "")
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Failed to load pricing options",
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Please check your internet connection and try again",
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onRefreshButtonTapped) {
            Text("Retry", modifier = Modifier.padding(8.dp))
        }
    }


}

@Composable
private fun DisclaimerSection(
    modifier: Modifier = Modifier,
    onRestorePurchaseTapped: () -> Unit,
    onPrivacyAndTermsTapped: () -> Unit

) {
    Column(
        modifier = modifier
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center

    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text(
                text = "Restore Purchase",
                color = MaterialTheme.colorScheme.primary,
//                fontSize = 12.sp,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onRestorePurchaseTapped() }
                    .padding(horizontal = 8.dp),
                textDecoration = TextDecoration.Underline
            )
            Text(
                text = "Privacy & Terms",
                color = MaterialTheme.colorScheme.primary,
//                fontSize = 14.sp,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onPrivacyAndTermsTapped() }
                    .padding(horizontal = 8.dp),
                textDecoration = TextDecoration.Underline
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            "Payment will be charged to your Google Play account. Subscriptions renew automatically unless cancelled. Subscription can be managed from your Play Store settings",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            textAlign = TextAlign.Center,
            color = Color.Gray.copy(alpha = 0.8f)
        )


    }
}


@Composable
private fun EarlyBirdPricingOption(isOn: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            Text(
                "Enable Early Bird Pricing",
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                "Get more value for less while the app is still growing",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Switch(
            checked = isOn,
            onCheckedChange = { onToggle.invoke() }
        )
    }
}

@Composable
private fun SingleFeatureDescription(
    icon: ImageVector,
    feat: String,
    clickableString: String = "",
    onClickableStringTapped: () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            icon, contentDescription = "",
            modifier = Modifier.size(21.dp),
            tint = MaterialTheme.colorScheme.secondary
        )

        val linkColor = MaterialTheme.colorScheme.primary
        val annotatedText = remember(feat, clickableString, linkColor) {
            buildAnnotatedString {
                val start = feat.indexOf(clickableString)
                if (clickableString.isNotEmpty() && start >= 0) {
                    val end = start + clickableString.length
                    append(feat.substring(0, start))
                    withLink(
                        LinkAnnotation.Clickable(
                            tag = "clickable",
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = linkColor,
                                    textDecoration = TextDecoration.Underline,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        ) {
                            onClickableStringTapped()
                        }
                    ) {
                        append(feat.substring(start, end))
                    }
                    append(feat.substring(end))
                } else {
                    append(feat)
                }
            }
        }

        Text(
            text = annotatedText,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(4.dp)
        )
    }
}

@Composable
private fun SinglePricingOption(
    price: String,
    title: String,
    bodies: List<String>,
    isSelected: Boolean,
    onTapped: () -> Unit
) {
    Box() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) Color(0xFF009688).copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceContainer)
                .then(
                    if (isSelected) {
                        Modifier.border(
                            1.dp, Color(0xFF009688),
                            RoundedCornerShape(16.dp)
                        )
                    } else Modifier
                )
                .clickable {
                    onTapped.invoke()
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                    bodies.forEach { body ->
                        Text(
                            "∙ $body",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }

                }

            }
            Text(
                price,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

}