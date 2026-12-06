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

package cc.sovellus.vrcaa.helper

import cc.sovellus.vrcaa.R

object ContentHelper {

    val contentTags = listOf(
        "content_sex" to R.string.content_tag_sex,
        "content_adult" to R.string.content_tag_adult,
        "content_violence" to R.string.content_tag_violence,
        "content_gore" to R.string.content_tag_gore,
        "content_horror" to R.string.content_tag_horror
    )

    fun selectedContentTags(tags: List<String>): List<String> {
        val known = contentTags.map { it.first }
        return tags.filter { it in known }
    }

    fun replaceContentTags(tags: List<String>, selected: List<String>): List<String> {
        val known = contentTags.map { it.first }
        return tags.filterNot { it in known } + selected
    }
}
