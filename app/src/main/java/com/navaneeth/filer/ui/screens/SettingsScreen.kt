package com.navaneeth.filer.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.navaneeth.filer.R
import com.navaneeth.filer.data.model.DownloadState
import com.navaneeth.filer.data.update.UpdateStatus
import com.navaneeth.filer.ui.components.BoldLargeTopBar
import com.navaneeth.filer.ui.components.GroupDivider
import com.navaneeth.filer.ui.components.GroupTitle
import com.navaneeth.filer.ui.components.LocalBottomBarSpace
import com.navaneeth.filer.ui.components.SettingRow
import com.navaneeth.filer.ui.components.SettingsGroup
import com.navaneeth.filer.ui.components.SwitchRow
import com.navaneeth.filer.ui.util.formatSize
import com.navaneeth.filer.ui.util.rememberHaptics
import com.navaneeth.filer.ui.viewmodel.LibraryViewModel
import com.navaneeth.filer.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    library: LibraryViewModel,
    settings: SettingsViewModel,
    onBack: () -> Unit,
    onOpenSearchAi: () -> Unit,
    onOpenIndexingPerf: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenDeveloper: () -> Unit
) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val builtInViewer by settings.builtInViewer.collectAsState()
    val phoneColors by settings.phoneColors.collectAsState()
    val developerMode by settings.developerMode.collectAsState()
    val downloadState by library.downloadState.collectAsState()
    val summary by settings.indexSummary.collectAsState()

    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            BoldLargeTopBar(stringResource(R.string.tab_settings), onBack, scrollBehavior)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = LocalBottomBarSpace.current + 32.dp)
        ) {
            item { GroupTitle(stringResource(R.string.section_search)) }
            item {
                SettingsGroup {
                    SettingRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = stringResource(R.string.settings_search_ai_title),
                        subtitle = smartSearchStatus(downloadState),
                        chevron = true,
                        onClick = { haptics.tick(); onOpenSearchAi() }
                    )
                    GroupDivider()
                    SettingRow(
                        icon = Icons.Rounded.Speed,
                        title = stringResource(R.string.settings_indexing_perf_title),
                        subtitle = if (summary.total > 0) {
                            stringResource(R.string.index_ready, summary.ready, summary.total)
                        } else {
                            stringResource(R.string.settings_indexing_perf_subtitle)
                        },
                        chevron = true,
                        onClick = { haptics.tick(); onOpenIndexingPerf() }
                    )
                }
            }

            item { GroupTitle(stringResource(R.string.settings_appearance_title)) }
            item {
                SettingsGroup {
                    SwitchRow(
                        icon = Icons.Rounded.Palette,
                        title = stringResource(R.string.phone_colors),
                        subtitle = stringResource(R.string.phone_colors_body),
                        checked = phoneColors,
                        onCheckedChange = { haptics.toggle(it); settings.setPhoneColors(it) }
                    )
                    GroupDivider()
                    SwitchRow(
                        icon = Icons.Rounded.PhotoLibrary,
                        title = stringResource(R.string.built_in_viewer),
                        subtitle = stringResource(R.string.built_in_viewer_body),
                        checked = builtInViewer,
                        onCheckedChange = { haptics.toggle(it); settings.setBuiltInViewer(it) }
                    )
                }
            }

            item { GroupTitle(stringResource(R.string.updates_title)) }
            item {
                SettingsGroup {
                    UpdateSection(settings, versionName)
                }
            }

            item { GroupTitle(stringResource(R.string.settings_about_title)) }
            item {
                SettingsGroup {
                    SettingRow(
                        icon = Icons.Rounded.Shield,
                        title = stringResource(R.string.privacy_about),
                        chevron = true,
                        onClick = { haptics.tick(); onOpenPrivacy() }
                    )
                    if (developerMode) {
                        GroupDivider()
                        SettingRow(
                            icon = Icons.Rounded.Code,
                            title = stringResource(R.string.settings_developer_title),
                            subtitle = stringResource(R.string.settings_developer_subtitle),
                            chevron = true,
                            onClick = { haptics.tick(); onOpenDeveloper() }
                        )
                    }
                }
            }

            item {
                Text(
                    text = stringResource(R.string.version_label, versionName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp)
                )
            }
        }
    }
}

@Composable
internal fun smartSearchStatus(state: DownloadState): String = when (state) {
    DownloadState.Ready -> stringResource(R.string.smart_search_status_on)
    is DownloadState.Downloading -> stringResource(R.string.smart_search_status_downloading, (state.percent * 100).toInt())
    is DownloadState.Checking, is DownloadState.Verifying -> stringResource(R.string.smart_search_setting_up)
    DownloadState.Paused -> stringResource(R.string.smart_search_status_paused)
    is DownloadState.Error -> stringResource(R.string.smart_search_status_error)
    DownloadState.Idle -> stringResource(R.string.smart_search_status_off)
}

@Composable
internal fun SmartSearchAction(state: DownloadState, onEnable: () -> Unit) {
    when (state) {
        DownloadState.Ready -> Text(stringResource(R.string.state_on), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        is DownloadState.Downloading -> {
            val progress by animateFloatAsState(state.percent, label = "settingsDownload")
            CircularProgressIndicator(progress = { progress }, modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
        }
        is DownloadState.Checking, is DownloadState.Verifying ->
            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
        DownloadState.Paused -> TextButton(onClick = onEnable) { Text(stringResource(R.string.action_resume)) }
        is DownloadState.Error -> TextButton(onClick = onEnable) { Text(stringResource(R.string.action_try_again)) }
        DownloadState.Idle -> TextButton(onClick = onEnable) { Text(stringResource(R.string.action_turn_on)) }
    }
}

@Composable
internal fun IndexProgressRow(ready: Int, total: Int, failed: Int, onClick: () -> Unit) {
    // Failed files are finished too (retried only when they change), so they fill the bar.
    val fraction = if (total > 0) (ready + failed) / total.toFloat() else 0f
    val animated by animateFloatAsState(fraction, label = "indexFraction")
    ListItem(
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.clickable(role = Role.Button, onClick = onClick),
        leadingContent = { Icon(Icons.Rounded.Analytics, contentDescription = null) },
        headlineContent = { Text(stringResource(R.string.index_status)) },
        supportingContent = {
            Column {
                Text(
                    if (failed > 0) stringResource(R.string.index_ready_with_failures, ready, total, failed)
                    else stringResource(R.string.index_ready, ready, total)
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(progress = { animated }, modifier = Modifier.fillMaxWidth())
            }
        },
        trailingContent = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null) }
    )
}

@Composable
internal fun ConfirmDialog(
    title: String,
    body: String,
    confirm: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirm, color = if (destructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

@Composable
private fun UpdateSection(settings: SettingsViewModel, currentVersion: String) {
    val context = LocalContext.current
    val haptics = rememberHaptics()
    val updateStatus by settings.updateStatus.collectAsState()
    val autoCheck by settings.autoCheckUpdates.collectAsState()

    when (val status = updateStatus) {
        UpdateStatus.Idle -> {
            SettingRow(
                icon = Icons.Rounded.SystemUpdate,
                title = stringResource(R.string.updates_check),
                subtitle = stringResource(R.string.version_label, currentVersion),
                onClick = { haptics.tick(); settings.checkForUpdates() }
            )
        }
        UpdateStatus.Checking -> {
            SettingRow(
                icon = Icons.Rounded.SystemUpdate,
                title = stringResource(R.string.updates_checking),
                trailing = { CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp) }
            )
        }
        is UpdateStatus.UpToDate -> {
            SettingRow(
                icon = Icons.Rounded.CheckCircle,
                title = stringResource(R.string.updates_up_to_date, status.currentVersion),
                subtitle = stringResource(R.string.updates_check),
                onClick = { haptics.tick(); settings.checkForUpdates() }
            )
        }
        is UpdateStatus.Available -> {
            val release = status.release
            val sizeStr = formatSize(context, release.apkSizeBytes)
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.updates_available_title, release.versionName),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (release.title.isNotBlank()) {
                            Text(
                                text = release.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { haptics.confirm(); settings.downloadUpdate(release) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.updates_action_download, sizeStr))
                }
            }
        }
        is UpdateStatus.Downloading -> {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = stringResource(R.string.updates_downloading, (status.progress * 100).toInt()),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { status.progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        is UpdateStatus.ReadyToInstall -> {
            val release = status.release
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.updates_ready_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.updates_ready_body, release.versionName),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { haptics.confirm(); settings.installUpdate(context, status.apkFile) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.updates_action_install))
                }
            }
        }
        is UpdateStatus.Failed -> {
            SettingRow(
                icon = Icons.Rounded.Refresh,
                title = stringResource(R.string.updates_error),
                subtitle = status.message,
                onClick = { haptics.tick(); settings.checkForUpdates() }
            )
        }
    }

    GroupDivider()
    SwitchRow(
        icon = Icons.Rounded.Sync,
        title = stringResource(R.string.updates_auto_check),
        subtitle = stringResource(R.string.updates_auto_check_body),
        checked = autoCheck,
        onCheckedChange = {
            haptics.toggle(it)
            settings.setAutoCheckUpdates(it)
        }
    )
}
