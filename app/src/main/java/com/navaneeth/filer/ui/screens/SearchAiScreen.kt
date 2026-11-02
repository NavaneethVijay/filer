package com.navaneeth.filer.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.navaneeth.filer.R
import com.navaneeth.filer.data.model.DownloadState
import com.navaneeth.filer.data.storage.IndexKind
import com.navaneeth.filer.ui.components.BoldLargeTopBar
import com.navaneeth.filer.ui.components.GroupDivider
import com.navaneeth.filer.ui.components.GroupTitle
import com.navaneeth.filer.ui.components.LocalBottomBarSpace
import com.navaneeth.filer.ui.components.SettingRow
import com.navaneeth.filer.ui.components.SettingsGroup
import com.navaneeth.filer.ui.components.SwitchRow
import com.navaneeth.filer.ui.components.rememberSmartSearchEnabler
import com.navaneeth.filer.ui.util.rememberHaptics
import com.navaneeth.filer.ui.viewmodel.LibraryViewModel
import com.navaneeth.filer.ui.viewmodel.SettingsViewModel
import com.navaneeth.filer.ui.viewmodel.SmartFolder

@Composable
fun SearchAiScreen(
    library: LibraryViewModel,
    settings: SettingsViewModel,
    onBack: () -> Unit,
    onOpenAiPlugins: () -> Unit,
    onBrowseStorage: () -> Unit
) {
    val haptics = rememberHaptics()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val downloadState by library.downloadState.collectAsState()
    val enableSmartSearch = rememberSmartSearchEnabler(library)
    val wholePhone by library.wholePhone.collectAsState()
    val smartFolders by library.smartFolders.collectAsState()
    val indexedKinds by settings.indexedKinds.collectAsState()

    var confirmRemove by remember { mutableStateOf<SmartFolder?>(null) }
    var confirmKindOff by remember { mutableStateOf<IndexKind?>(null) }
    var confirmWholePhoneOff by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            BoldLargeTopBar(
                title = stringResource(R.string.settings_search_ai_title),
                onBack = onBack,
                scrollBehavior = scrollBehavior
            )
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
                        title = stringResource(R.string.smart_search_title),
                        subtitle = smartSearchStatus(downloadState),
                        trailing = { SmartSearchAction(downloadState, onEnable = enableSmartSearch) }
                    )
                    GroupDivider()
                    SettingRow(
                        icon = Icons.Rounded.Extension,
                        title = stringResource(R.string.settings_ai_plugins),
                        subtitle = stringResource(R.string.settings_ai_plugins_body),
                        chevron = true,
                        onClick = { haptics.tick(); onOpenAiPlugins() }
                    )
                }
            }

            item { GroupTitle(stringResource(R.string.section_smart_folders)) }
            item {
                SettingsGroup {
                    val phone = wholePhone
                    val phoneFailedNote = if (phone != null && phone.failed > 0) " · " + pluralStringResource(R.plurals.smart_folder_failed, phone.failed, phone.failed) else ""
                    SwitchRow(
                        icon = Icons.Rounded.Smartphone,
                        title = stringResource(R.string.whole_phone_title),
                        subtitle = (if (phone != null && phone.indexing) {
                            stringResource(R.string.smart_folder_progress, phone.ready, phone.total)
                        } else {
                            stringResource(R.string.whole_phone_body)
                        }) + phoneFailedNote,
                        checked = phone != null,
                        onCheckedChange = { on ->
                            haptics.toggle(on)
                            if (on) library.setWholePhone(true) else confirmWholePhoneOff = true
                        }
                    )
                    GroupDivider()
                    smartFolders.forEach { folder ->
                        val failedNote = if (folder.failed > 0) " · " + pluralStringResource(R.plurals.smart_folder_failed, folder.failed, folder.failed) else ""
                        SettingRow(
                            icon = Icons.Rounded.Folder,
                            title = folder.name,
                            subtitle = (if (folder.indexing) {
                                stringResource(R.string.smart_folder_progress, folder.ready, folder.total)
                            } else {
                                library.displayPath(folder.path)
                            }) + failedNote,
                            trailing = {
                                IconButton(onClick = { confirmRemove = folder }) {
                                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_remove_folder, folder.name))
                                }
                            }
                        )
                        GroupDivider()
                    }
                    SettingRow(
                        icon = Icons.Rounded.Add,
                        title = stringResource(R.string.action_add_folder),
                        subtitle = stringResource(R.string.smart_folders_add_hint),
                        accent = true,
                        onClick = onBrowseStorage
                    )
                }
            }

            item { GroupTitle(stringResource(R.string.section_kinds)) }
            item {
                SettingsGroup {
                    IndexKind.entries.forEachIndexed { index, kind ->
                        if (index > 0) GroupDivider()
                        SwitchRow(
                            icon = kind.icon,
                            title = stringResource(kind.title),
                            subtitle = stringResource(kind.body),
                            checked = kind in indexedKinds,
                            onCheckedChange = { on ->
                                haptics.toggle(on)
                                if (on) settings.setKindIndexed(kind, true) else confirmKindOff = kind
                            }
                        )
                    }
                }
            }
        }
    }

    confirmRemove?.let { folder ->
        ConfirmDialog(
            title = stringResource(R.string.remove_smart_title, folder.name),
            body = stringResource(R.string.remove_smart_body),
            confirm = stringResource(R.string.action_remove),
            onConfirm = { haptics.confirm(); library.removeSmartFolder(folder); confirmRemove = null },
            onDismiss = { confirmRemove = null }
        )
    }
    confirmKindOff?.let { kind ->
        ConfirmDialog(
            title = stringResource(R.string.kind_off_title, stringResource(kind.title).lowercase()),
            body = stringResource(R.string.kind_off_body),
            confirm = stringResource(R.string.action_turn_off),
            onConfirm = { haptics.confirm(); settings.setKindIndexed(kind, false); confirmKindOff = null },
            onDismiss = { confirmKindOff = null }
        )
    }
    if (confirmWholePhoneOff) {
        ConfirmDialog(
            title = stringResource(R.string.whole_phone_off_title),
            body = stringResource(R.string.whole_phone_off_body),
            confirm = stringResource(R.string.action_turn_off),
            onConfirm = { haptics.confirm(); library.setWholePhone(false); confirmWholePhoneOff = false },
            onDismiss = { confirmWholePhoneOff = false }
        )
    }
}

private val IndexKind.icon: ImageVector
    get() = when (this) {
        IndexKind.PHOTOS -> Icons.Rounded.Image
        IndexKind.PDFS -> Icons.Rounded.PictureAsPdf
        IndexKind.TEXT -> Icons.Rounded.Description
    }

private val IndexKind.title: Int
    get() = when (this) {
        IndexKind.PHOTOS -> R.string.kind_photos
        IndexKind.PDFS -> R.string.kind_pdfs
        IndexKind.TEXT -> R.string.kind_text
    }

private val IndexKind.body: Int
    get() = when (this) {
        IndexKind.PHOTOS -> R.string.kind_photos_body
        IndexKind.PDFS -> R.string.kind_pdfs_body
        IndexKind.TEXT -> R.string.kind_text_body
    }
