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
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cc.sovellus.vrcaa.R
import cc.sovellus.vrcaa.api.vrchat.http.interfaces.IFavorites
import cc.sovellus.vrcaa.api.vrchat.http.models.Avatar
import cc.sovellus.vrcaa.manager.FavoriteManager
import cc.sovellus.vrcaa.ui.components.card.AvatarCard
import cc.sovellus.vrcaa.ui.components.dialog.FavoriteDialog
import cc.sovellus.vrcaa.ui.components.misc.BadgesFromTags
import cc.sovellus.vrcaa.ui.components.misc.Description
import cc.sovellus.vrcaa.ui.components.misc.SubHeader
import cc.sovellus.vrcaa.ui.screen.misc.LoadingIndicatorScreen
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import java.util.TimeZone

class UserAvatarScreen(
    private val avatar: Avatar
) : Screen {

    override val key = uniqueScreenKey

    @Composable
    override fun Content() {
        val model = rememberScreenModel { UserAvatarScreenModel(avatar) }

        val state by model.state.collectAsState()

        when (val result = state) {
            is UserAvatarScreenModel.UserAvatarState.Loading -> LoadingIndicatorScreen().Content()
            is UserAvatarScreenModel.UserAvatarState.Result -> HandleResult(result.avatar, model)
            else -> {}
        }
    }

    @SuppressLint("LocalContextGetResourceValueCall")
    @OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
    @Composable
    private fun HandleResult(avatar: Avatar, model: UserAvatarScreenModel) {

        val navigator = LocalNavigator.currentOrThrow
        val context = LocalContext.current

        var isMenuExpanded by remember { mutableStateOf(false) }
        var isDialogShown by remember { mutableStateOf(false) }
        val groupMetadata by model.groupMetadata.collectAsState()

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                modifier = Modifier
                    .fillMaxHeight()
                    .clickable(
                        onClick = {
                            isMenuExpanded = false
                        },
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    )
                    .blur(
                        if (isMenuExpanded) {
                            100.dp
                        } else {
                            0.dp
                        }
                    ),
                topBar = {
                    TopAppBar(
                        navigationIcon = {
                            IconButton(onClick = {
                                navigator.pop()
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

            AnimatedVisibility(
                visible = isMenuExpanded,
                enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
                modifier = Modifier
                    .systemBarsPadding()
                    .navigationBarsPadding()
                    .align(Alignment.TopEnd)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxHeight()
                        .clip(
                            RoundedCornerShape(
                                topStart = 10.dp,
                                bottomStart = 10.dp,
                                topEnd = 0.dp,
                                bottomEnd = 0.dp
                            )
                        )
                        .fillMaxWidth(0.7f)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .zIndex(1f),
                    shadowElevation = 8.dp
                ) {
                    LazyColumn {
                        item {
                            ElevatedCard(
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                                modifier = Modifier
                                    .padding(top = 8.dp, start = 8.dp, end = 8.dp)
                                    .fillMaxWidth()
                            ) {
                                GlideImage(
                                    model = avatar.thumbnailImageUrl ?: avatar.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp),
                                    contentScale = ContentScale.Crop,
                                    loading = placeholder(R.drawable.image_placeholder),
                                    failure = placeholder(R.drawable.image_placeholder)
                                )

                                Column(
                                    modifier = Modifier.padding(
                                        start = 12.dp,
                                        end = 12.dp,
                                        top = 8.dp,
                                        bottom = 12.dp
                                    )
                                ) {
                                    Text(
                                        text = avatar.name,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = stringResource(R.string.world_author_label).format(avatar.authorName),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }

                        item {
                            Column(
                                modifier = Modifier.padding(
                                    start = 8.dp,
                                    end = 8.dp,
                                    top = 8.dp,
                                    bottom = 16.dp
                                )
                            ) {
                                val options: MutableList<String> = mutableListOf()
                                val icons: MutableList<ImageVector> = mutableListOf()

                                var selectIndex = -1
                                var favoriteIndex = -1
                                var copyIndex = -1

                                options.add(stringResource(R.string.avatar_dropdown_label_select))
                                icons.add(Icons.Default.CheckCircle)
                                selectIndex = options.size - 1

                                if (FavoriteManager.isFavorite("avatar", avatar.id)) {
                                    options.add(stringResource(R.string.favorite_label_remove))
                                } else {
                                    options.add(stringResource(R.string.favorite_label_add))
                                }
                                icons.add(Icons.Default.Star)
                                favoriteIndex = options.size - 1

                                options.add(stringResource(R.string.copy_id_label))
                                icons.add(Icons.Default.ContentCopy)
                                copyIndex = options.size - 1

                                options.forEachIndexed { index, label ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp, horizontal = 4.dp)
                                            .clip(RoundedCornerShape(80))
                                            .background(
                                                MaterialTheme.colorScheme.secondary.copy(
                                                    alpha = 0.12f
                                                )
                                            )
                                            .clickable(onClick = {
                                                when (index) {
                                                    selectIndex -> {
                                                        model.selectAvatar()
                                                    }

                                                    favoriteIndex -> {
                                                        if (FavoriteManager.isFavorite("avatar", avatar.id)) {
                                                            model.removeFavorite()
                                                        } else {
                                                            isDialogShown = true
                                                        }
                                                    }

                                                    copyIndex -> {
                                                        val clipboard =
                                                            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        val clip =
                                                            ClipData.newPlainText(null, avatar.id)
                                                        clipboard.setPrimaryClip(clip)

                                                        Toast.makeText(
                                                            context,
                                                            context.getString(R.string.copied_toast)
                                                                .format(avatar.name),
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                }
                                                isMenuExpanded = false
                                            })
                                            .padding(vertical = 16.dp, horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = icons[index],
                                            contentDescription = null
                                        )

                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(start = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
