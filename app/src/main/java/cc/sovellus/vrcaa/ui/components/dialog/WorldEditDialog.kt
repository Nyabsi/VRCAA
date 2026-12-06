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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import cc.sovellus.vrcaa.R
import cc.sovellus.vrcaa.api.vrchat.http.models.World

@Composable
fun WorldEditDialog(
    world: World,
    onDismiss: () -> Unit,
    onConfirmation: (name: String, description: String, capacity: Int, recommendedCapacity: Int) -> Unit
) {
    val name = remember { mutableStateOf(world.name) }
    val description = remember { mutableStateOf(world.description) }
    val capacity = remember { mutableStateOf(world.capacity.toString()) }
    val recommendedCapacity = remember { mutableStateOf(world.recommendedCapacity.toString()) }

    val capacityValue = capacity.value.toIntOrNull()
    val recommendedCapacityValue = recommendedCapacity.value.toIntOrNull()
    val isValid = name.value.isNotBlank() &&
            capacityValue != null && capacityValue in 1..40 &&
            recommendedCapacityValue != null && recommendedCapacityValue in 1..capacityValue

    AlertDialog(
        title = {
            Text(text = stringResource(R.string.world_edit_dialog_title))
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
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    value = capacity.value,
                    onValueChange = { capacity.value = it.filter { c -> c.isDigit() } },
                    label = { Text(text = stringResource(R.string.world_edit_dialog_label_capacity)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    value = recommendedCapacity.value,
                    onValueChange = { recommendedCapacity.value = it.filter { c -> c.isDigit() } },
                    label = { Text(text = stringResource(R.string.world_edit_dialog_label_recommended_capacity)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                )
            }
        },
        onDismissRequest = {
            onDismiss()
        },
        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = {
                    onConfirmation(name.value.trim(), description.value, capacityValue ?: world.capacity, recommendedCapacityValue ?: world.recommendedCapacity)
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
