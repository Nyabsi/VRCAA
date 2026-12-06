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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cc.sovellus.vrcaa.R
import cc.sovellus.vrcaa.api.vrchat.http.models.Avatar

@Composable
fun AvatarEditDialog(
    avatar: Avatar,
    onDismiss: () -> Unit,
    onConfirmation: (name: String, description: String, releaseStatus: String) -> Unit
) {
    val name = remember { mutableStateOf(avatar.name) }
    val description = remember { mutableStateOf(avatar.description) }
    val releaseStatus = remember { mutableStateOf(avatar.releaseStatus.ifEmpty { "private" }) }

    val statuses = listOf(
        "public" to stringResource(R.string.generic_text_public),
        "private" to stringResource(R.string.generic_text_private)
    )

    AlertDialog(
        title = {
            Text(text = stringResource(R.string.avatar_edit_dialog_title))
        },
        text = {
            Column {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    value = name.value,
                    onValueChange = { name.value = it },
                    label = { Text(text = stringResource(R.string.edit_dialog_label_name)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    value = description.value,
                    onValueChange = { description.value = it },
                    label = { Text(text = stringResource(R.string.edit_dialog_label_description)) },
                    maxLines = 4,
                )
                statuses.forEach { (status, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = releaseStatus.value == status,
                                onClick = { releaseStatus.value = status }),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = releaseStatus.value == status, onClick = {
                            releaseStatus.value = status
                        })
                        Text(text = label)
                    }
                }
            }
        },
        onDismissRequest = {
            onDismiss()
        },
        confirmButton = {
            TextButton(
                enabled = name.value.isNotBlank(),
                onClick = {
                    onConfirmation(name.value.trim(), description.value, releaseStatus.value)
                }
            ) {
                Text(stringResource(R.string.generic_text_ok))
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.generic_text_cancel))
            }
        }
    )
}
