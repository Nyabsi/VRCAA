/*
 * Copyright (C) 2025. Nyabsi <nyabsi@sovellus.cc>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cc.sovellus.vrcaa.ui.screen.avatar

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cc.sovellus.vrcaa.R
import cc.sovellus.vrcaa.api.vrchat.http.interfaces.IFavorites
import cc.sovellus.vrcaa.api.vrchat.http.models.Avatar
import cc.sovellus.vrcaa.helper.ContentHelper
import cc.sovellus.vrcaa.manager.CacheManager
import cc.sovellus.vrcaa.manager.FavoriteManager
import cc.sovellus.vrcaa.ui.components.card.AvatarCard
import cc.sovellus.vrcaa.ui.components.dialog.FavoriteDialog
import cc.sovellus.vrcaa.ui.components.dialog.GenericDialog
import cc.sovellus.vrcaa.ui.components.input.ComboInput
import cc.sovellus.vrcaa.ui.components.misc.BadgesFromTags
import cc.sovellus.vrcaa.ui.components.misc.Description
import cc.sovellus.vrcaa.ui.components.misc.SubHeader
import cc.sovellus.vrcaa.ui.screen.misc.LoadingIndicatorScreen
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.launch

class AvatarScreen(
    private val avatarId: String,
    private val peek: Boolean = false,
    @Transient
    private val onInvalidAvatar: (() -> Unit)? = null
) : Screen {

    override val key = uniqueScreenKey

    @Composable
    override fun Content() {
        val model = rememberScreenModel { AvatarScreenModel(avatarId) }

        val state by model.state.collectAsState()

        when (val result = state) {
            is AvatarScreenModel.AvatarState.Loading -> LoadingIndicatorScreen().Content()
            is AvatarScreenModel.AvatarState.Failure -> HandleFailure()
            is AvatarScreenModel.AvatarState.Result -> HandleResult(result.avatar, model)
            else -> {}
        }
    }

    @Composable
    private fun HandleFailure() {
        val navigator = LocalNavigator.currentOrThrow
        val context = LocalContext.current

        if (peek) {
            if (context is Activity) {
                Toast.makeText(
                    context,
                    stringResource(R.string.avatar_toast_avatar_not_found_message),
                    Toast.LENGTH_SHORT
                ).show()
                context.finish()
            }
        } else {
            val once = remember(Unit) { mutableStateOf(false) }
            if (!once.value) {
                Toast.makeText(
                    context,
                    stringResource(R.string.avatar_toast_avatar_not_found_message),
                    Toast.LENGTH_SHORT
                ).show()
                navigator.pop()
                once.value = true
            }
        }

        onInvalidAvatar?.invoke()
    }

    @SuppressLint("LocalContextGetResourceValueCall")
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun HandleResult(avatar: Avatar, model: AvatarScreenModel) {

        val navigator = LocalNavigator.currentOrThrow
        val context = LocalContext.current

        var isMenuExpanded by remember { mutableStateOf(false) }
        var isDialogShown by remember { mutableStateOf(false) }
        var isEditDialogShown by remember { mutableStateOf(false) }
        var isDeleteDialogShown by remember { mutableStateOf(false) }
        val currentUser by CacheManager.user.collectAsState()
        val isOwner = currentUser.id.isNotEmpty() && currentUser.id == avatar.authorId
        val groupMetadata by model.groupMetadata.collectAsState()

        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = {
                            if (peek) {
                                if (context is Activity) {
                                    context.finish()
                                }
                            } else {
                                navigator.pop()
                            }
                        }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { isMenuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = null
                        )

                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            DropdownMenu(
                                expanded = isMenuExpanded,
                                onDismissRequest = { isMenuExpanded = false },
                                offset = DpOffset(0.dp, 0.dp)
                            ) {
                                DropdownMenuItem(
                                    onClick = {
                                        model.selectAvatar()
                                    },
                                    text = { Text(stringResource(R.string.avatar_dropdown_label_select)) }
                                )
                                if (FavoriteManager.isFavorite("avatar", avatar.id)) {
                                    DropdownMenuItem(
                                        onClick = {
                                            model.removeFavorite()
                                            isMenuExpanded = false
                                        },
                                        text = { Text(stringResource(R.string.favorite_label_remove)) }
                                    )
                                } else {
                                    DropdownMenuItem(
                                        onClick = {
                                            isDialogShown = true
                                            isMenuExpanded = false
                                        },
                                        text = { Text(stringResource(R.string.favorite_label_add)) }
                                    )
                                }
                                DropdownMenuItem(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText(null, avatar.id)
                                        clipboard.setPrimaryClip(clip)

                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.copied_toast).format(avatar.name),
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        isMenuExpanded = false
                                    },
                                    text = { Text(stringResource(R.string.copy_id_label)) }
                                )
                                if (isOwner) {
                                    DropdownMenuItem(
                                        onClick = {
                                            isEditDialogShown = true
                                            isMenuExpanded = false
                                        },
                                        text = { Text(stringResource(R.string.avatar_dropdown_label_edit)) }
                                    )
                                    DropdownMenuItem(
                                        onClick = {
                                            isDeleteDialogShown = true
                                            isMenuExpanded = false
                                        },
                                        text = { Text(stringResource(R.string.avatar_dropdown_label_delete)) }
                                    )
                                }
                            }
                        }
                    }
                    },
                    title = {
                        Text(text = avatar.name)
                    }
                )
            },
            content = { padding ->

                if (isDialogShown) {
                    FavoriteDialog(
                        type = IFavorites.FavoriteType.FAVORITE_AVATAR,
                        id = avatar.id,
                        metadata = FavoriteManager.FavoriteMetadata(
                            avatar.id,
                            "",
                            avatar.name,
                            avatar.thumbnailImageUrl ?: avatar.imageUrl ?: ""
                        ),
                        groupMetadata = groupMetadata,
                        maximumFavorites = FavoriteManager.getMaximumFavoritesForType(IFavorites.FavoriteType.FAVORITE_AVATAR),
                        onDismiss = { isDialogShown = false },
                        onConfirmation = { isDialogShown = false }
                    )
                }

                if (isEditDialogShown) {
                    val editSheetState = rememberModalBottomSheetState()
                    val editScope = rememberCoroutineScope()
                    val editName = remember { mutableStateOf(avatar.name) }
                    val editDescription = remember { mutableStateOf(avatar.description) }
                    val editReleaseStatus = remember { mutableStateOf(avatar.releaseStatus.ifEmpty { "private" }) }
                    val editContentTags = remember { mutableStateListOf<String>().apply { addAll(ContentHelper.selectedContentTags(avatar.tags)) } }

                    ModalBottomSheet(
                        onDismissRequest = { isEditDialogShown = false },
                        sheetState = editSheetState
                    ) {
                        LazyColumn {
                            item {
                                ListItem(leadingContent = {
                                    OutlinedButton(onClick = {
                                        isEditDialogShown = false
                                    }) {
                                        Text(stringResource(R.string.profile_edit_dialog_button_cancel))
                                    }
                                }, trailingContent = {
                                    Button(
                                        enabled = editName.value.isNotBlank(),
                                        onClick = {
                                            model.updateAvatar(editName.value.trim(), editDescription.value, editReleaseStatus.value, editContentTags.toList())
                                            editScope.launch {
                                                editSheetState.hide()
                                            }.invokeOnCompletion {
                                                isEditDialogShown = false
                                            }
                                        }
                                    ) {
                                        Text(stringResource(R.string.profile_edit_dialog_button_apply))
                                    }
                                }, headlineContent = { })
                            }

                            item {
                                ListItem(
                                    headlineContent = {
                                        Text(
                                            text = stringResource(R.string.edit_dialog_label_name),
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                    },
                                    supportingContent = {
                                        OutlinedTextField(
                                            modifier = Modifier
                                                .fillMaxWidth(),
                                            value = editName.value,
                                            onValueChange = { editName.value = it },
                                            singleLine = true
                                        )
                                    }
                                )
                            }

                            item {
                                ListItem(
                                    headlineContent = {
                                        Text(
                                            text = stringResource(R.string.edit_dialog_label_description),
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                    },
                                    supportingContent = {
                                        OutlinedTextField(
                                            modifier = Modifier
                                                .fillMaxWidth(),
                                            value = editDescription.value,
                                            onValueChange = { editDescription.value = it },
                                            minLines = 4
                                        )
                                    }
                                )
                            }

                            item {
                                ListItem(
                                    headlineContent = {
                                        Text(
                                            text = stringResource(R.string.edit_dialog_label_visibility),
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                    },
                                    supportingContent = {
                                        ComboInput(
                                            options = listOf("public", "private"),
                                            readableOptions = mapOf(
                                                "public" to stringResource(R.string.generic_text_public),
                                                "private" to stringResource(R.string.generic_text_private)
                                            ),
                                            selection = editReleaseStatus
                                        )
                                    }
                                )
                            }

                            item {
                                ListItem(
                                    headlineContent = {
                                        Text(
                                            text = stringResource(R.string.edit_dialog_label_content_tags),
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                    },
                                    supportingContent = {
                                        Column {
                                            ContentHelper.contentTags.forEach { (tag, label) ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .toggleable(
                                                            value = tag in editContentTags,
                                                            onValueChange = { checked ->
                                                                if (checked) editContentTags.add(tag) else editContentTags.remove(tag)
                                                            }
                                                        ),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Checkbox(checked = tag in editContentTags, onCheckedChange = null)
                                                    Text(text = stringResource(label))
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                if (isDeleteDialogShown) {
                    GenericDialog(
                        onDismiss = { isDeleteDialogShown = false },
                        onConfirmation = {
                            isDeleteDialogShown = false
                            model.deleteAvatar { result ->
                                if (result) {
                                    if (peek) {
                                        if (context is Activity) {
                                            context.finish()
                                        }
                                    } else {
                                        navigator.pop()
                                    }
                                }
                            }
                        },
                        title = stringResource(R.string.avatar_delete_dialog_title),
                        description = stringResource(R.string.avatar_delete_dialog_description).format(avatar.name)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(
                            top = padding.calculateTopPadding(),
                            bottom = padding.calculateBottomPadding(),
                            start = 16.dp,
                            end = 16.dp
                        )
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AvatarCard(avatar)

                    Spacer(modifier = Modifier.padding(8.dp))

                    ElevatedCard(
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 6.dp
                        ),
                        modifier = Modifier.widthIn(0.dp, 520.dp)
                    ) {
                        SubHeader(title = stringResource(R.string.avatar_title_description))
                        Description(text = avatar.description)

                        val userTimeZone = TimeZone.getDefault().toZoneId()
                        val formatter = DateTimeFormatter.ofLocalizedDateTime(java.time.format.FormatStyle.SHORT)
                            .withLocale(Locale.getDefault())

                        val createdAtFormatted = ZonedDateTime.parse(avatar.createdAt).withZoneSameInstant(userTimeZone).format(formatter)
                        val updatedAtFormatted = ZonedDateTime.parse(avatar.updatedAt).withZoneSameInstant(userTimeZone).format(formatter)

                        SubHeader(title = stringResource(R.string.avatar_title_created_at))
                        Description(text = createdAtFormatted)

                        SubHeader(title = stringResource(R.string.avatar_title_updated_at))
                        Description(text = updatedAtFormatted)

                        SubHeader(title = stringResource(R.string.avatar_title_version))
                        Description(text = avatar.version.toString())

                        SubHeader(title = stringResource(R.string.avatar_title_content_labels))
                        BadgesFromTags(
                            tags = avatar.tags,
                            tagPropertyName = "content",
                            localizationResourceInt = R.string.avatar_text_content_labels_not_found
                        )
                    }
                }
            }
        )
    }
}
