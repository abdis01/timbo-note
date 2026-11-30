package com.timbo.note.domain.util

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

data class LocalProfile(
    val id: String,
    val name: String,
    val avatar: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

private val Context.profileDataStore by preferencesDataStore(name = "timbo_profile")

/**
 * Stores a single local-only profile. There are no accounts, logins or cloud sync.
 */
class LocalProfileRepository(private val context: Context) {

    private object Keys {
        val ID = stringPreferencesKey("id")
        val NAME = stringPreferencesKey("name")
        val AVATAR = stringPreferencesKey("avatar")
        val CREATED_AT = longPreferencesKey("created_at")
    }

    val profile: Flow<LocalProfile?> = context.profileDataStore.data.map { prefs ->
        val id = prefs[Keys.ID] ?: return@map null
        LocalProfile(
            id = id,
            name = prefs[Keys.NAME] ?: "You",
            avatar = prefs[Keys.AVATAR],
            createdAt = prefs[Keys.CREATED_AT] ?: System.currentTimeMillis()
        )
    }

    suspend fun getOrCreate(): LocalProfile {
        profile.first()?.let { return it }

        val newProfile = LocalProfile(
            id = "local_" + UUID.randomUUID().toString(),
            name = "You"
        )
        save(newProfile)
        return newProfile
    }

    suspend fun updateName(name: String) {
        val current = getOrCreate()
        save(current.copy(name = name.ifBlank { "You" }))
    }

    suspend fun updateAvatar(avatar: String?) {
        val current = getOrCreate()
        save(current.copy(avatar = avatar))
    }

    private suspend fun save(profile: LocalProfile) {
        context.profileDataStore.edit { prefs ->
            prefs[Keys.ID] = profile.id
            prefs[Keys.NAME] = profile.name
            prefs[Keys.CREATED_AT] = profile.createdAt
            val avatar = profile.avatar
            if (avatar != null) {
                prefs[Keys.AVATAR] = avatar
            } else {
                prefs.remove(Keys.AVATAR)
            }
        }
    }
}
