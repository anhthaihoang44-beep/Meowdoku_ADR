package com.catqueens.cat_queens.core.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class UserProfile(
    val id: String,
    val avatarIndex: Int = 0,
    val frameIndex: Int = 0,
    val catSkinIndex: Int = 0,
) {
    fun toJson(): String = MiniJson.encodeObject(
        mapOf(
            "id" to id,
            "avatarIndex" to avatarIndex,
            "frameIndex" to frameIndex,
            "catSkinIndex" to catSkinIndex,
        )
    )

    companion object {
        fun fromJson(raw: String): UserProfile {
            val map = MiniJson.parseObject(raw)
            return UserProfile(
                id = map["id"] as? String ?: "CAT001",
                avatarIndex = (map["avatarIndex"] as? Number)?.toInt() ?: 0,
                frameIndex = (map["frameIndex"] as? Number)?.toInt() ?: 0,
                catSkinIndex = (map["catSkinIndex"] as? Number)?.toInt() ?: 0,
            )
        }
    }
}

class ProfileRepository(
    private val storage: StorageService,
) {
    private val _profileFlow = MutableStateFlow(loadProfile())
    val profileFlow: StateFlow<UserProfile> = _profileFlow.asStateFlow()

    fun loadProfile(): UserProfile {
        val raw = storage.getString(BOX_NAME, KEY)
        if (raw != null) {
            try {
                return UserProfile.fromJson(raw)
            } catch (_: Exception) {
            }
        }
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val id = buildString {
            repeat(6) {
                append(chars[Random.nextInt(chars.length)])
            }
        }
        val profile = UserProfile(id = id)
        storage.putString(BOX_NAME, KEY, profile.toJson())
        return profile
    }

    fun saveProfile(profile: UserProfile) {
        storage.putString(BOX_NAME, KEY, profile.toJson())
        _profileFlow.value = profile
    }

    fun updateAvatar(index: Int) {
        val current = loadProfile()
        saveProfile(current.copy(avatarIndex = index))
    }

    fun updateFrame(index: Int) {
        val current = loadProfile()
        saveProfile(current.copy(frameIndex = index))
    }

    fun updateCatSkin(index: Int) {
        val current = loadProfile()
        saveProfile(current.copy(catSkinIndex = index))
    }

    companion object {
        private const val BOX_NAME = "profile_box"
        private const val KEY = "profile"
    }
}
