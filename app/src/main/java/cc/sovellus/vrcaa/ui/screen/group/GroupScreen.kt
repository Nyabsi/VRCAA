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

package cc.sovellus.vrcaa.ui.screen.group

import android.annotation.SuppressLint
import android.app.Activity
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Cabin
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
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
import androidx.compose.ui.res.stringArrayResource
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
import cc.sovellus.vrcaa.api.vrchat.http.models.Group
import cc.sovellus.vrcaa.api.vrchat.http.models.GroupInstance
import cc.sovellus.vrcaa.helper.LocationHelper
import cc.sovellus.vrcaa.ui.components.card.GroupCard
import cc.sovellus.vrcaa.ui.components.dialog.GenericDialog
import cc.sovellus.vrcaa.ui.components.misc.Description
import cc.sovellus.vrcaa.ui.components.misc.RegionFlag
import cc.sovellus.vrcaa.ui.components.misc.SubHeader
import cc.sovellus.vrcaa.ui.screen.misc.LoadingIndicatorScreen
import cc.sovellus.vrcaa.ui.screen.profile.UserProfileScreen
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder

class GroupScreen(
    private val groupId: String,
    private val peek: Boolean = false
) : Screen {

    override val key = uniqueScreenKey

    @Composable
    override fun Content() {

        val context = LocalContext.current

        val model = rememberScreenModel { GroupScreenModel(context, groupId) }

        val state by model.state.collectAsState()

        when (val result = state) {
            is GroupScreenModel.GroupState.Loading -> LoadingIndicatorScreen().Content()
            is GroupScreenModel.GroupState.Result -> MultiChoiceHandler(
                result.group, result.instances, model
            )

            else -> {}
        }
    }

    @SuppressLint("LocalContextGetResourceValueCall")
    @OptIn(ExperimentalMaterial3Api::class, ExperimentalGlideComposeApi::class)
    @Composable
    fun MultiChoiceHandler(
        group: Group?, instances: ArrayList<GroupInstance>, model: GroupScreenModel
    ) {
        val navigator = LocalNavigator.currentOrThrow
        val context = LocalContext.current

        var isMenuExpanded by remember { mutableStateOf(false) }

        if (group == null) {
            Toast.makeText(
                context, stringResource(R.string.group_toast_not_found_message), Toast.LENGTH_SHORT
            ).show()

            if (peek) {
                if (context is Activity) {
                    context.finish()
                }
            } else {
                navigator.pop()
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    modifier = Modifier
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
                    TopAppBar(navigationIcon = {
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
                    }, actions = {
                        IconButton(onClick = { isMenuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = null
                            )
                        }
                    }, title = {
                        Text(
                            text = group.name, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    })
                }, content = {

                    val options = stringArrayResource(R.array.group_selection_options)
                    val icons = listOf(Icons.Filled.Cabin, Icons.Filled.LocationOn)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = it.calculateTopPadding(), bottom = it.calculateBottomPadding()
                            ),
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MultiChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp)
                        ) {
                            options.forEachIndexed { index, label ->
                                SegmentedButton(shape = SegmentedButtonDefaults.itemShape(
                                    index = index, count = options.size
                                ), icon = {
                                    SegmentedButtonDefaults.Icon(
                                        active = index == model.currentIndex.intValue,
                                        activeContent = {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(SegmentedButtonDefaults.IconSize).offset(y = 2.5.dp)
                                            )
                                        },
                                        inactiveContent = {
                                            Icon(
                                                imageVector = icons[index],
                                                contentDescription = null,
                                                modifier = Modifier.size(SegmentedButtonDefaults.IconSize).offset(y = 2.5.dp)
                                            )
                                        }
                                    )
                                }, onCheckedChange = {
                                    model.currentIndex.intValue = index
                                }, checked = index == model.currentIndex.intValue
                                ) {
                                    Text(text = label, softWrap = true, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }

                        when (model.currentIndex.intValue) {
                            0 -> ShowGroupInfo(group)
                            1 -> ShowGroupInstances(model, instances)
                        }
                    }
                })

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
                                        model = group.bannerUrl,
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
                                            text = group.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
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

                                    var ownerIndex = -1
                                    var membershipIndex = -1
                                    var copyIndex = -1

                                    options.add(stringResource(R.string.group_page_dropdown_view_author))
                                    icons.add(Icons.Default.Person)
                                    ownerIndex = options.size - 1

                                    if (group.membershipStatus == "inactive") {
                                        if (group.joinState != "closed") {
                                            if (group.joinState == "open") {
                                                options.add(stringResource(R.string.group_page_dropdown_join_group))
                                            } else {
                                                options.add(stringResource(R.string.group_page_dropdown_request_invite))
                                            }
                                            icons.add(Icons.Default.GroupAdd)
                                            membershipIndex = options.size - 1
                                        }
                                    } else {
                                        if (group.membershipStatus == "requested") {
                                            options.add(stringResource(R.string.group_page_dropdown_request_invite_cancel))
                                            icons.add(Icons.Default.Close)
                                        } else {
                                            options.add(stringResource(R.string.group_page_dropdown_leave_group))
                                            icons.add(Icons.AutoMirrored.Filled.ExitToApp)
                                        }
                                        membershipIndex = options.size - 1
                                    }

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
                                                        ownerIndex -> {
                                                            navigator.push(UserProfileScreen(group.ownerId))
                                                        }

                                                        membershipIndex -> {
                                                            if (group.membershipStatus == "inactive") {
                                                                model.joinGroup(group.joinState == "open")
                                                            } else if (group.membershipStatus == "requested") {
                                                                model.withdrawInvite()
                                                            } else {
                                                                model.leaveGroup()
                                                            }
                                                        }

                                                        copyIndex -> {
                                                            val clipboard =
                                                                context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                            val clip =
                                                                ClipData.newPlainText(null, group.id)
                                                            clipboard.setPrimaryClip(clip)

                                                            Toast.makeText(
                                                                context,
                                                                context.getString(R.string.copied_toast)
                                                                    .format(group.name),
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

    @Composable
    private fun ShowGroupInfo(group: Group) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GroupCard(
                        groupName = group.name,
                        discriminator = group.discriminator,
                        shortCode = group.shortCode,
                        bannerUrl = group.bannerUrl,
                        iconUrl = group.iconUrl,
                        totalMembers = group.memberCount,
                        languages = group.languages
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.Start
                ) {
                    ElevatedCard(
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 6.dp
                        ),
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 80.dp),
                    ) {
                        SubHeader(title = stringResource(R.string.group_page_label_description))
                        Description(text = group.description)
                    }

                    ElevatedCard(
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 6.dp
                        ),
                        modifier = Modifier
                            .padding(bottom = 16.dp)
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 80.dp),
                    ) {
                        SubHeader(title = stringResource(R.string.group_page_label_rules))
                        Description(text = group.rules)
                    }
                }
            }
        }
    }

    @Composable
    private fun ShowGroupInstances(
        model: GroupScreenModel, instances: ArrayList<GroupInstance>
    ) {
        val dialogState = remember { mutableStateOf(false) }

        if (dialogState.value) {
            GenericDialog(onDismiss = { dialogState.value = false },
                onConfirmation = {
                    dialogState.value = false
                    model.selfInvite()
                },
                title = stringResource(R.string.world_instance_invite_dialog_title),
                description = stringResource(R.string.world_instance_invite_dialog_description)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (instances.isEmpty()) {
                item {
                    Text(stringResource(R.string.world_instance_no_public_instances_message))
                }
            } else {
                items(instances) { instance ->
                    val result = LocationHelper.parseLocationInfo(instance.location)
                    ListItem(headlineContent = {
                        Text("Capacity: ${instance.memberCount}/${instance.world.capacity}, ${result.instanceType}")
                    }, overlineContent = {
                        Text("${instance.world.name} #${instance.instanceId}")
                    }, trailingContent = {
                        RegionFlag(result.regionId)
                    }, modifier = Modifier.clickable(onClick = {
                        dialogState.value = true
                        model.clickedInstance.value = instance.location
                    }))
                }
            }
        }
    }
}