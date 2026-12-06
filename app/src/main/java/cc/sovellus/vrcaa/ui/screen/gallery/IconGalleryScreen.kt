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

package cc.sovellus.vrcaa.ui.screen.gallery

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.model.rememberScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cc.sovellus.vrcaa.App
import cc.sovellus.vrcaa.R
import cc.sovellus.vrcaa.api.vrchat.http.models.File
import cc.sovellus.vrcaa.extension.columnCountOption
import cc.sovellus.vrcaa.extension.fixedColumnSize
import cc.sovellus.vrcaa.helper.TimeHelper
import cc.sovellus.vrcaa.manager.CacheManager
import cc.sovellus.vrcaa.ui.components.dialog.ImagePreviewDialog
import cc.sovellus.vrcaa.ui.components.layout.ImageItem
import cc.sovellus.vrcaa.ui.components.misc.EmptyResult
import cc.sovellus.vrcaa.ui.screen.misc.LoadingIndicatorScreen
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi

class IconGalleryScreen : Screen {

    override val key = uniqueScreenKey

    @Composable
    override fun Content() {
        val model = rememberScreenModel { IconGalleryScreenModel() }
        val state by model.state.collectAsState()

        when (val result = state) {
            is IconGalleryScreenModel.IconGalleryState.Loading -> LoadingIndicatorScreen().Content()
            is IconGalleryScreenModel.IconGalleryState.Empty -> DisplayResult(arrayListOf(), model)
            is IconGalleryScreenModel.IconGalleryState.Result -> DisplayResult(result.files, model)
            else -> {}
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
    @Composable
    private fun DisplayResult(files: ArrayList<File>, model: IconGalleryScreenModel) {
        val navigator = LocalNavigator.currentOrThrow

        var previewFile by remember { mutableStateOf<File.Version.File?>(null) }
        var previewFileId by remember { mutableStateOf<String?>(null) }
        val user = CacheManager.user.collectAsState().value

        val pickImage = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            model.uploadFile(uri)
        }

        Scaffold(
            modifier = Modifier.blur(if (previewFile != null) { 100.dp } else { 0.dp }),
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null
                            )
                        }
                    },
                    title = {
                        Text(text = stringResource(R.string.icon_gallery_page_title))
                    }
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    modifier = Modifier.padding(4.dp),
                    onClick = {
                        CacheManager.profile.value.let { profile ->
                            if (user.tags.contains("system_supporter")) {
                                pickImage.launch(arrayOf("image/png", "image/jpeg", "image/gif"))
                            } else {
                                Toast.makeText(
                                    App.getContext(),
                                    App.getContext().getString(R.string.misc_no_premium_subscription),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(stringResource(R.string.icon_gallery_page_button_upload))
                    }
                )
            },
            content = { padding ->

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = padding.calculateTopPadding(),
                            bottom = padding.calculateBottomPadding()
                        ),
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (files.isEmpty()) {
                        EmptyResult(Icons.Outlined.AccountCircle)
                    } else {
                        LazyVerticalGrid(
                            columns = when (model.preferences.columnCountOption) {
                                0 -> GridCells.Adaptive(160.dp)
                                else -> GridCells.Fixed(model.preferences.fixedColumnSize)
                            },
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                top = 12.dp,
                                end = 16.dp,
                                bottom = 88.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            content = {
                                items(files.size) {
                                    val file = files[it]
                                    ImageItem(
                                        url = file.versions.last().file.url,
                                        aspectRatio = 1f,
                                        caption = TimeHelper.formatDate(file.versions.last().createdAt),
                                        onClick = {
                                            previewFile = file.versions.last().file
                                            previewFileId = file.id
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
            }
        )

        previewFile?.let {
            ImagePreviewDialog(
                url = it.url,
                name = it.fileName,
                onDismiss = { previewFile = null },
                onDelete = {
                    previewFileId?.let { id -> model.deleteFile(id) }
                }
            )
        }
    }
}