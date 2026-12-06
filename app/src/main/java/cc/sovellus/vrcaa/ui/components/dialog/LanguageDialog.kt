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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cc.sovellus.vrcaa.R
import cc.sovellus.vrcaa.ui.components.misc.languageDisplayName
import cc.sovellus.vrcaa.ui.components.misc.languageFlags

@Composable
fun LanguageDialog(
    selected: List<String>,
    maximum: Int,
    onDismiss: () -> Unit,
    onConfirmation: (languages: List<String>) -> Unit
) {
    val remaining = maximum - selected.size
    val picked = remember { mutableStateListOf<String>() }
    val query = remember { mutableStateOf("") }
    val languages = remember(selected) {
        languageFlags.keys
            .filter { it !in selected }
            .map { it to languageDisplayName(it) }
            .sortedBy { it.second }
    }

    AlertDialog(
        title = {
            Text(text = stringResource(R.string.language_dialog_title))
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.language_dialog_remaining).format(remaining - picked.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    value = query.value,
                    onValueChange = { query.value = it },
                    label = { Text(text = stringResource(R.string.language_dialog_search)) },
                    singleLine = true,
                )
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(
                        languages.filter { (code, name) ->
                            name.contains(query.value, ignoreCase = true) || code.contains(query.value, ignoreCase = true)
                        },
                        key = { it.first }
                    ) { (code, name) ->
                        val checked = code in picked
                        val enabled = checked || picked.size < remaining
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .toggleable(
                                    value = checked,
                                    enabled = enabled,
                                    onValueChange = { isChecked ->
                                        if (isChecked) picked.add(code) else picked.remove(code)
                                    }
                                )
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
                            Image(
                                painter = painterResource(languageFlags[code] ?: R.drawable.flag_unk),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .padding(horizontal = 8.dp)
                                    .size(28.dp, 20.dp)
                            )
                            Text(text = name)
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
                enabled = picked.isNotEmpty(),
                onClick = {
                    onConfirmation(picked.toList())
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
