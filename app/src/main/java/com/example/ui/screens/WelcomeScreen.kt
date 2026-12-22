package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.InfoSheetType
import com.example.ui.components.WelcomeIllustration
import com.example.ui.components.WhatsAppTopBar
import com.example.ui.theme.LocalExtraColors

@Composable
fun WelcomeScreen(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenInfoSheet: (InfoSheetType) -> Unit,
    onAgreeAndContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val extraColors = LocalExtraColors.current

    val privacyText = stringResource(R.string.welcome_privacy_policy)
    val termsText = stringResource(R.string.welcome_terms_of_service)
    val prefix = stringResource(R.string.welcome_subtitle_prefix)
    val middle = stringResource(R.string.welcome_subtitle_middle)
    val suffix = stringResource(R.string.welcome_subtitle_suffix)

    val subtitleAnnotated = buildAnnotatedString {
        append(prefix)
        withLink(
            LinkAnnotation.Clickable(
                tag = "privacy",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = extraColors.accentLink,
                        fontWeight = FontWeight.Medium,
                    )
                ),
                linkInteractionListener = { onOpenInfoSheet(InfoSheetType.PRIVACY_POLICY) },
            )
        ) {
            append(privacyText)
        }
        append(middle)
        withLink(
            LinkAnnotation.Clickable(
                tag = "terms",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = extraColors.accentLink,
                        fontWeight = FontWeight.Medium,
                    )
                ),
                linkInteractionListener = { onOpenInfoSheet(InfoSheetType.TERMS_OF_SERVICE) },
            )
        ) {
            append(termsText)
        }
        append(suffix)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            WhatsAppTopBar(
                showBackArrow = true,
                onBackClick = { (context as? Activity)?.finish() },
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onHelpClick = { onOpenInfoSheet(InfoSheetType.HELP) },
                onLinkDeviceClick = { onOpenInfoSheet(InfoSheetType.LINK_DEVICE) },
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = onAgreeAndContinue,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .heightIn(min = 48.dp)
                        .testTag("agree_and_continue_button"),
                ) {
                    Text(
                        text = stringResource(R.string.agree_and_continue),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Spacer(modifier = Modifier.weight(0.55f))

            WelcomeIllustration(
                contentDescriptionText = stringResource(R.string.cd_welcome_illustration),
                isDarkTheme = isDarkTheme,
            )

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = stringResource(R.string.welcome_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("welcome_title"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = subtitleAnnotated,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp),
            )

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
