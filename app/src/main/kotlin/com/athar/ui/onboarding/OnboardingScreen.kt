package com.athar.ui.onboarding

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.athar.R
import com.athar.core.designsystem.component.AtharCard
import com.athar.core.designsystem.component.AtharText
import com.athar.core.designsystem.theme.AtharTheme

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val theme = AtharTheme
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var smsGranted by remember { mutableStateOf(hasSmsPermissions(context)) }

    val supportsSms = com.athar.BuildConfig.FLAVOR == "personalFullSms"
    val complete by viewModel.onboardingComplete.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(complete) { if (complete == true) onFinished() }
    val smsLauncher = rememberLauncherForActivityResult(RequestMultiplePermissions()) {
        smsGranted = hasSmsPermissions(context)
    }
    var pending by rememberSaveable { mutableStateOf<android.net.Uri?>(null) }
    val importLauncher = rememberLauncherForActivityResult(OpenDocument()) { pending = it }
    val importWorking = state.importStatus is OnboardingImportStatus.Working
    val busy = importWorking || state.saving
    val back: () -> Unit = {
        if (!busy) {
            if (!supportsSms && state.pageIndex == 3) viewModel.back()
            viewModel.back()
        }
    }
    BackHandler(state.pageIndex > 0 || busy, onBack = back)
    pending?.let { uri ->
        AlertDialog(
            onDismissRequest = { pending = null }, containerColor = theme.colors.parchment,
            title = { AtharText(stringResource(R.string.setup_confirm), style = theme.typography.headline) },
            text = { AtharText(stringResource(R.string.setup_review)) },
            confirmButton = {
                TextButton(onClick = { pending = null; viewModel.importCsv(context.contentResolver, uri) }) {
                    AtharText(stringResource(R.string.onboarding_import_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) { AtharText(stringResource(R.string.setup_cancel)) }
            },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.colors.parchment),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(theme.spacing.l),
            verticalArrangement = Arrangement.spacedBy(theme.spacing.l),
        ) {
            PageIndicator(current = if (!supportsSms && state.pageIndex == 3) 2 else state.pageIndex,
                total = if (supportsSms) state.totalPages else state.totalPages - 1)
            Box(modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(androidx.compose.runtime.key(state.pageIndex) { rememberScrollState() })
            ) {
                when (state.pageIndex) {
                    0 -> WelcomePage()
                    1 -> PrivacyPage()
                    2 -> SmsPage(
                        granted = smsGranted,
                        onGrant = { smsLauncher.launch(SMS_PERMISSIONS) },
                    )
                    3 -> ImportPage(
                        status = state.importStatus,
                        onImport = { importLauncher.launch(CSV_MIME_TYPES) },
                    )
                }
            }
            if (state.saveFailed) AtharText(stringResource(R.string.setup_save_failed), color = theme.colors.crimson)
            if (state.pageIndex == 1 && state.importStatus !is OnboardingImportStatus.Done) {
                SheetButton(stringResource(R.string.setup_manual), theme.colors.ember, theme.colors.parchment,
                    viewModel::finish, Modifier.fillMaxWidth(), enabled = !busy)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                if (state.pageIndex > 0) {
                    SheetButton(
                        text = stringResource(R.string.onboarding_action_back),
                        background = theme.colors.divider,
                        textColor = theme.colors.ink,
                        onClick = back, enabled = !busy,
                        modifier = Modifier.weight(1f),
                    )
                }
                SheetButton(
                    text = when {
                        importWorking -> stringResource(R.string.onboarding_action_importing)
                        state.pageIndex == 1 -> stringResource(R.string.setup_options)
                        state.pageIndex == 2 && !smsGranted -> stringResource(R.string.setup_skip)
                        state.pageIndex < state.totalPages - 1 -> stringResource(R.string.onboarding_action_next)
                        state.importStatus is OnboardingImportStatus.Done ->
                            stringResource(R.string.onboarding_action_start_imported)
                        else -> stringResource(R.string.onboarding_action_start)
                    },
                    background = if (state.pageIndex in 1..2) theme.colors.divider else theme.colors.ember,
                    textColor = if (state.pageIndex in 1..2) theme.colors.ink else theme.colors.parchment,
                    enabled = !busy,
                    onClick = {
                        if (state.pageIndex < state.totalPages - 1) {
                            if (!supportsSms && state.pageIndex == 1) viewModel.next()
                            viewModel.next()
                        } else {
                            viewModel.finish()
                        }
                    },
                    modifier = Modifier.weight(if (state.pageIndex == 0) 1f else 2f),
                )
            }
        }
    }
}

@Composable
private fun ImportPage(
    status: OnboardingImportStatus,
    onImport: () -> Unit,
) {
    val theme = AtharTheme
    Column(
        verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        modifier = Modifier.fillMaxWidth(),
    ) {
        AtharText(stringResource(R.string.setup_optional), style = theme.typography.overline, color = theme.colors.ember)
        AtharText(text = stringResource(R.string.onboarding_import_title), style = theme.typography.title)
        AtharText(
            text = stringResource(R.string.onboarding_import_body),
            style = theme.typography.body,
            color = theme.colors.muted,
        )
        AtharCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(theme.spacing.s),
            ) {
                AtharText(
                    text = stringResource(R.string.onboarding_import_card_title),
                    style = theme.typography.headline,
                )
                AtharText(
                    text = stringResource(R.string.onboarding_import_card_body),
                    style = theme.typography.body,
                    color = theme.colors.muted,
                )
                SheetButton(
                    text = when (status) {
                        OnboardingImportStatus.Working ->
                            stringResource(R.string.onboarding_import_working)
                        is OnboardingImportStatus.Done ->
                            stringResource(R.string.onboarding_import_done_button)
                        else -> stringResource(R.string.onboarding_import_button)
                    },
                    background = if (status is OnboardingImportStatus.Done) {
                        theme.colors.olive
                    } else {
                        theme.colors.ember
                    },
                    textColor = theme.colors.parchment,
                    enabled = status !is OnboardingImportStatus.Working &&
                        status !is OnboardingImportStatus.Done,
                    onClick = onImport,
                    modifier = Modifier.fillMaxWidth(),
                )
                when (status) {
                    OnboardingImportStatus.Idle -> AtharText(
                        text = stringResource(R.string.onboarding_import_skip_note),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                    OnboardingImportStatus.Working -> AtharText(
                        text = stringResource(R.string.onboarding_import_working_detail),
                        style = theme.typography.caption,
                        color = theme.colors.muted,
                    )
                    is OnboardingImportStatus.Done -> AtharText(
                        text = stringResource(
                            R.string.onboarding_import_done,
                            status.imported,
                            status.skipped,
                        ),
                        style = theme.typography.caption,
                        color = theme.colors.olive,
                    )
                    is OnboardingImportStatus.Failed -> AtharText(
                        text = stringResource(R.string.setup_failure),
                        style = theme.typography.caption,
                        color = theme.colors.crimson,
                    )
                }
            }
        }
    }
}

@Composable
private fun PageIndicator(current: Int, total: Int) {
    val theme = AtharTheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(theme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AtharText(stringResource(R.string.setup_step, (current + 1).toString(), total.toString()),
            style = theme.typography.caption, color = theme.colors.muted)
        repeat(total) { i ->
            Box(
                modifier = Modifier
                    .weight(1f).heightIn(min = 5.dp)
                    .clip(CircleShape)
                    .background(if (i <= current) theme.colors.ember else theme.colors.divider),
            )
        }
    }
}

@Composable
private fun WelcomePage() {
    val theme = AtharTheme
    Column(
        verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        modifier = Modifier.fillMaxWidth(),
    ) {
        WelcomeArt()
        AtharText(text = stringResource(R.string.onboarding_welcome_title), style = theme.typography.landmark)
        AtharText(
            text = stringResource(R.string.setup_intro),
            style = theme.typography.subtitle,
            color = theme.colors.muted,
        )
        AtharText(
            text = stringResource(R.string.setup_how),
            style = theme.typography.body,
            color = theme.colors.muted,
        )
    }
}

@Composable
private fun PrivacyPage() {
    val theme = AtharTheme
    Column(
        verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        modifier = Modifier.fillMaxWidth(),
    ) {
        AtharText(text = stringResource(R.string.onboarding_privacy_title), style = theme.typography.title)
        AtharText(
            text = stringResource(R.string.onboarding_privacy_body),
            style = theme.typography.body,
            color = theme.colors.muted,
        )
        PrivacyBullet(text = stringResource(R.string.onboarding_privacy_bullet_1))
        PrivacyBullet(text = stringResource(R.string.onboarding_privacy_bullet_2))
        PrivacyBullet(text = stringResource(R.string.onboarding_privacy_bullet_3))
    }
}

@Composable
private fun PrivacyBullet(text: String) {
    val theme = AtharTheme
    AtharCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(theme.spacing.s),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(theme.colors.ember),
            )
            AtharText(text = text, style = theme.typography.body)
        }
    }
}

@Composable
private fun SmsPage(granted: Boolean, onGrant: () -> Unit) {
    val theme = AtharTheme
    Column(
        verticalArrangement = Arrangement.spacedBy(theme.spacing.m),
        modifier = Modifier.fillMaxWidth(),
    ) {
        AtharText(stringResource(R.string.setup_optional), style = theme.typography.overline, color = theme.colors.ember)
        AtharText(text = stringResource(R.string.onboarding_sms_title), style = theme.typography.title)
        AtharText(
            text = stringResource(R.string.setup_sms),
            style = theme.typography.body,
            color = theme.colors.muted,
        )
        if (granted) {
            AtharText(
                text = stringResource(R.string.onboarding_sms_granted),
                style = theme.typography.headline,
                color = theme.colors.olive,
            )
        } else {
            SheetButton(
                text = stringResource(R.string.onboarding_sms_grant_button),
                background = theme.colors.ember,
                textColor = theme.colors.parchment,
                onClick = onGrant,
                modifier = Modifier.fillMaxWidth(),
            )
            AtharText(
                text = stringResource(R.string.onboarding_sms_skip_note),
                style = theme.typography.caption,
                color = theme.colors.muted,
            )
        }
    }
}

@Composable
private fun SheetButton(
    text: String,
    background: androidx.compose.ui.graphics.Color,
    textColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val theme = AtharTheme
    Box(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(theme.shapes.pill)
            .alpha(if (enabled) 1f else 0.56f)
            .background(background)
            .clickable(enabled = enabled, role = androidx.compose.ui.semantics.Role.Button, onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        AtharText(text = text, style = theme.typography.headline,
            color = if (background == theme.colors.ember) theme.colors.onEmber else textColor)
    }
}

private val SMS_PERMISSIONS = arrayOf(
    Manifest.permission.RECEIVE_SMS,
    Manifest.permission.READ_SMS,
)

private val CSV_MIME_TYPES = arrayOf(
    "text/csv",
    "text/comma-separated-values",
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    "application/vnd.ms-excel",
    "*/*",
)

private fun hasSmsPermissions(context: Context): Boolean = SMS_PERMISSIONS.all {
    ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
}