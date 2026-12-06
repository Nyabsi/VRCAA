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

package cc.sovellus.vrcaa.ui.screen.friends

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cafe.adriel.voyager.core.model.rememberNavigatorScreenModel
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.core.screen.uniqueScreenKey
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cc.sovellus.vrcaa.R
import cc.sovellus.vrcaa.api.vrchat.http.models.Friend
import cc.sovellus.vrcaa.helper.StatusHelper
import cc.sovellus.vrcaa.ui.components.layout.FriendItem
import cc.sovellus.vrcaa.ui.screen.friends.FriendsScreenModel.FriendsState
import cc.sovellus.vrcaa.ui.screen.misc.LoadingIndicatorScreen
import cc.sovellus.vrcaa.ui.screen.profile.UserProfileScreen

class FriendsScreen : Screen {

    override val key = uniqueScreenKey

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val model = navigator.rememberNavigatorScreenModel { FriendsScreenModel() }

        BackHandler(
            enabled = model.currentIndex.intValue != 0,
            onBack = {
                model.currentIndex.intValue = 0
            }
        )

        val state by model.state.collectAsState()

        when (state) {
            is FriendsState.Loading -> LoadingIndicatorScreen().Content()
            is FriendsState.Result -> ShowScreen(model)
            else -> {}
        }
    }

    @Composable
    fun ShowScreen(model: FriendsScreenModel)
    {
        val friends by model.friends.collectAsStateWithLifecycle()
        val favorites by model.favoriteGroups.collectAsStateWithLifecycle()
        val favoriteGroups = favorites.values
            .map { group -> group.map { it.id }.toSet() }
            .filter { it.isNotEmpty() }
            .sortedBy { it.size }
            .mapIndexed { index, ids -> "group$index" to ids }
        val favoriteIds = favoriteGroups.flatMap { it.second }.toSet()

        val options = stringArrayResource(R.array.friend_selection_options)
        val icons = listOf(Icons.Filled.Star, Icons.Filled.Person, Icons.Filled.Web, Icons.Filled.PersonOff)

        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MultiChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp)
            ) {
                options.forEachIndexed { index, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = options.size
                        ),
                        icon = {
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
                        },
                        onCheckedChange = {
                            model.currentIndex.intValue = index
                        },
                        checked = index == model.currentIndex.intValue
                    ) {
                        Text(text = label, softWrap = true, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            when (model.currentIndex.intValue) {
                0 -> ShowFriendsFavorite(friends, favoriteGroups)
                1 -> ShowFriends(friends, favoriteGroups, favoriteIds)
                2 -> ShowFriendsOnWebsite(friends, favoriteGroups, favoriteIds)
                3 -> ShowFriendsOffline(friends, favoriteGroups, favoriteIds)
            }
        }
    }

    private fun sortByActivity(friends: List<Friend>): List<Friend> {
        return friends.sortedWith(
            compareBy(
                { !it.location.contains("wrld_") },
                { it.platform.isEmpty() },
                { StatusHelper.getStatusFromString(it.status) }
            )
        )
    }

    private fun favoriteSections(
        friends: List<Friend>,
        favoriteGroups: List<Pair<String, Set<String>>>
    ): List<Pair<String, List<Friend>>> {
        return favoriteGroups.map { (tag, ids) ->
            tag to sortByActivity(friends.filter { ids.contains(it.id) }.distinctBy { it.id })
        }
    }

    @Composable
    fun ShowFriendSections(
        sections: List<Pair<String, List<Friend>>>
    ) {
        if (sections.all { it.second.isEmpty() }) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = stringResource(R.string.result_not_found))
            }
        } else {
            val navigator = LocalNavigator.currentOrThrow
            LazyColumn(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(1.dp),
                state = rememberLazyListState()
            ) {
                var first = true
                sections.forEach { (section, members) ->
                    if (members.isEmpty())
                        return@forEach

                    if (!first) {
                        item(key = "divider:$section") {
                            HorizontalDivider(
                                color = Color.Gray,
                                thickness = 0.5.dp
                            )
                        }
                    }
                    first = false

                    items(members, key = { "$section:${it.id}" }) { friend ->
                        FriendItem(
                            friend = friend,
                            callback = { navigator.parent?.parent?.push(UserProfileScreen(friend.id)) }
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun ShowFriendsFavorite(
        friends: List<Friend>,
        favoriteGroups: List<Pair<String, Set<String>>>
    ) {
        ShowFriendSections(favoriteSections(friends, favoriteGroups))
    }

    @Composable
    fun ShowFriends(
        friends: List<Friend>,
        favoriteGroups: List<Pair<String, Set<String>>>,
        favoriteIds: Set<String>
    ) {
        val filteredFriends = friends.filter { it.platform != "web" && it.platform.isNotEmpty() }
        val others = filteredFriends.filter { !favoriteIds.contains(it.id) }

        ShowFriendSections(
            favoriteSections(filteredFriends, favoriteGroups) + listOf(
                "instances" to others.filter { it.location.contains("wrld_") }.sortedBy { StatusHelper.getStatusFromString(it.status) },
                "online" to others.filter { !it.location.contains("wrld_") }.sortedBy { StatusHelper.getStatusFromString(it.status) }
            )
        )
    }

    @Composable
    fun ShowFriendsOnWebsite(
        friends: List<Friend>,
        favoriteGroups: List<Pair<String, Set<String>>>,
        favoriteIds: Set<String>
    ) {
        val filteredFriends = friends.filter { it.platform == "web" }

        ShowFriendSections(
            favoriteSections(filteredFriends, favoriteGroups) + listOf(
                "web" to filteredFriends.filter { !favoriteIds.contains(it.id) }.sortedBy { StatusHelper.getStatusFromString(it.status) }
            )
        )
    }

    @Composable
    fun ShowFriendsOffline(
        friends: List<Friend>,
        favoriteGroups: List<Pair<String, Set<String>>>,
        favoriteIds: Set<String>
    ) {
        val filteredFriends = friends.filter { it.platform.isEmpty() }

        ShowFriendSections(
            favoriteSections(filteredFriends, favoriteGroups) + listOf(
                "offline" to filteredFriends.filter { !favoriteIds.contains(it.id) }.sortedBy { StatusHelper.getStatusFromString(it.status) }
            )
        )
    }
}