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

package cc.sovellus.vrcaa.api.vrchat.http.interfaces

import cc.sovellus.vrcaa.api.vrchat.http.models.World

interface IWorlds {

    suspend fun fetchRecent(): ArrayList<World>
    suspend fun fetchWorldsByName(query: String, sort: String, tags: List<String>, notags: List<String>, n: Int = 100, offset: Int = 0): ArrayList<World>
    suspend fun fetchWorldsByAuthorId(userId: String, private: Boolean, n: Int = 100, offset: Int = 0, worlds: ArrayList<World> = arrayListOf()): ArrayList<World>
    suspend fun fetchWorldByWorldId(worldId: String): World?
    suspend fun updateWorld(worldId: String, name: String?, description: String?, capacity: Int?, recommendedCapacity: Int?, tags: List<String>?): World?
    suspend fun deleteWorld(worldId: String): Boolean
    suspend fun publishWorld(worldId: String): Boolean
    suspend fun unpublishWorld(worldId: String): Boolean
}