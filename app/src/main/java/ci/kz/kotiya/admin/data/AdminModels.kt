package ci.kz.kotiya.admin.data

import org.json.JSONArray
import org.json.JSONObject

data class GuestMessage(
    val id: Int,
    val name: String,
    val text: String,
    val createdAt: String,
) {
    val displayName: String
        get() = name.trim().ifEmpty { "路过的人" }

    val formattedTime: String
        get() = formatIsoTime(createdAt)
}

enum class ThemeMode(val key: String, val label: String) {
    SYSTEM("system", "跟随系统"),
    DARK("dark", "深色"),
    LIGHT("light", "浅色");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class AdminTab(val label: String) {
    MESSAGES("留言"),
    ANNOUNCEMENT("公告"),
    SETTINGS("设置"),
}

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data object Unauthorized : ApiResult<Nothing>
    data class Error(val message: String, val code: Int = -1) : ApiResult<Nothing>
}

object AdminDataParser {
    const val MAX_ANNOUNCEMENT_LENGTH = 200

    fun parseMessages(json: String): List<GuestMessage> {
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val obj = array.getJSONObject(index)
            GuestMessage(
                id = obj.optInt("id"),
                name = obj.optString("name", ""),
                text = obj.optString("text", ""),
                createdAt = obj.optString("created_at", ""),
            )
        }
    }

    fun parseAnnouncement(json: String): String {
        val array = JSONArray(json)
        if (array.length() == 0) return ""
        return array.getJSONObject(0).optString("value", "")
    }

    fun parseAccessToken(json: String): String? {
        val token = JSONObject(json).optString("access_token", "").trim()
        return token.ifEmpty { null }
    }

    fun filterMessages(messages: List<GuestMessage>, query: String): List<GuestMessage> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return messages
        return messages.filter { msg ->
            msg.displayName.contains(trimmed, ignoreCase = true) ||
                msg.text.contains(trimmed, ignoreCase = true)
        }
    }

    fun sanitizeAnnouncement(input: String): String =
        input.trim().take(MAX_ANNOUNCEMENT_LENGTH)

    fun countTodayMessages(messages: List<GuestMessage>, todayDatePrefix: String): Int {
        if (todayDatePrefix.isBlank()) return 0
        return messages.count { it.createdAt.startsWith(todayDatePrefix) }
    }
}

internal fun formatIsoTime(raw: String): String {
    if (raw.length < 16) return raw
    return raw.replace('T', ' ').take(16)
}
