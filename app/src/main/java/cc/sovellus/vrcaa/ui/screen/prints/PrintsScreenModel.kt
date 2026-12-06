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

package cc.sovellus.vrcaa.ui.screen.prints

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import cafe.adriel.voyager.core.model.StateScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import cc.sovellus.vrcaa.App
import cc.sovellus.vrcaa.R
import cc.sovellus.vrcaa.api.vrchat.http.models.Print
import cc.sovellus.vrcaa.manager.ApiManager.api
import cc.sovellus.vrcaa.manager.CacheManager
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class PrintsScreenModel : StateScreenModel<PrintsScreenModel.PrintsState>(PrintsState.Init) {

    sealed class PrintsState {
        data object Init : PrintsState()
        data object Loading : PrintsState()
        data object Empty : PrintsState()
        data class Result(
            val prints: ArrayList<Print>
        ) : PrintsState()
    }

    private val context: Context = App.getContext()
    val preferences: SharedPreferences = App.getPreferences()

    private var prints: ArrayList<Print> = arrayListOf()
    var currentUri = mutableStateOf<Uri?>(null)

    init {
        fetchPrints()
    }

    private fun fetchPrints() {
        mutableState.value = PrintsState.Loading
        App.setLoadingText(R.string.loading_text_prints)
        screenModelScope.launch {
            prints = api.prints.fetchPrintsByUserId(CacheManager.profile.value.id)

            if (prints.isEmpty())
                mutableState.value = PrintsState.Empty
            else
                mutableState.value = PrintsState.Result(prints)
        }
    }

    fun deletePrint(printId: String) {
        screenModelScope.launch {
            if (api.prints.deletePrint(printId)) {
                prints = ArrayList(prints.filter { it.id != printId })
                if (prints.isEmpty())
                    mutableState.value = PrintsState.Empty
                else
                    mutableState.value = PrintsState.Result(prints)
                Toast.makeText(
                    context,
                    context.getString(R.string.content_toast_deleted),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    context,
                    context.getString(R.string.content_toast_delete_failed),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun uploadFile(uri: Uri?, note: String, border: Boolean) {
        uri?.let {
            screenModelScope.launch {
                api.prints.uploadPrint(uri, note, LocalDateTime.now(), border)?.let {
                    fetchPrints()
                }
            }
        }
    }
}