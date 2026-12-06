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

package cc.sovellus.vrcaa.ui.components.dialog

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cc.sovellus.vrcaa.R
import cc.sovellus.vrcaa.api.vrchat.http.interfaces.IInventory
import cc.sovellus.vrcaa.api.vrchat.http.models.Inventory
import cc.sovellus.vrcaa.manager.ApiManager.api
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import kotlinx.coroutines.launch

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun BoopDialog(
    userId: String,
    displayName: String,
    onDismiss: () -> Unit,
    onConfirmation: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val emojis = remember { mutableStateListOf<Inventory.Data>() }
    val selectedEmoji = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val owned = api.inventory.fetchInventory(IInventory.PropType.EMOJI, arrayListOf(), arrayListOf(), arrayListOf("ugc"), false)
        val custom = api.inventory.fetchInventory(IInventory.PropType.EMOJI, arrayListOf("Custom Emoji"), arrayListOf("ugc"), arrayListOf(), false)
        emojis.addAll((owned + custom).distinctBy { it.id })
    }

    AlertDialog(
        title = {
            Text(text = stringResource(R.string.boop_dialog_title).format(displayName))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selectedEmoji.value == null,
                            onClick = { selectedEmoji.value = null }),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = selectedEmoji.value == null, onClick = {
                        selectedEmoji.value = null
                    })
                    Text(text = stringResource(R.string.boop_dialog_no_emoji))
                }

                if (emojis.isNotEmpty()) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(64.dp),
                        modifier = Modifier.heightIn(max = 280.dp)
                    ) {
                        items(emojis, key = { it.id }) { emoji ->
                            GlideImage(
                                model = emoji.imageUrl,
                                contentDescription = emoji.name,
                                modifier = Modifier
                                    .padding(4.dp)
                                    .aspectRatio(1f / 1f)
                                    .clip(RoundedCornerShape(10))
                                    .border(
                                        width = 2.dp,
                                        color = if (selectedEmoji.value == emoji.id) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(10)
                                    )
                                    .clickable(onClick = {
                                        selectedEmoji.value = emoji.id
                                    })
                            )
                        }
                    }
                }
            }
        },
        onDismissRequest = {
            onDismiss()
        },
        confirmButton = {
            TextButton(
                onClick = {
                    coroutineScope.launch {
                        val result = api.friends.boop(userId, selectedEmoji.value)

                        if (result) {
                            Toast.makeText(
                                context,
                                context.getString(R.string.boop_toast_sent).format(displayName),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                context.getString(R.string.boop_toast_failed).format(displayName),
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                        onConfirmation()
                    }
                }
            ) {
                Text(stringResource(R.string.boop_dialog_button_boop))
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onDismiss() }
            ) {
                Text(stringResource(R.string.boop_dialog_button_cancel))
            }
        }
    )
}
