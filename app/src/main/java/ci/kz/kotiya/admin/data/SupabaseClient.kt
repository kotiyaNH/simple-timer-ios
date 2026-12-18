package ci.kz.kotiya.admin.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class AdminPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("admin", Context.MODE_PRIVATE)

    var token: String?
        get() = prefs.getString("token", null)?.takeIf { it.isNotBlank() }
        set(value) {
            prefs.edit().apply {
                if (value.isNullOrBlank()) remove("token") else putString("token", value)
            }.apply()
        }

    var email: String
        get() = prefs.getString("email", "") ?: ""
        set(value) {
            prefs.edit().putString("email", value.trim()).apply()
        }

    var themeMode: ThemeMode
        get() = ThemeMode.fromKey(prefs.getString("theme_mode", ThemeMode.SYSTEM.key))
        set(value) {
            prefs.edit().putString("theme_mode", value.key).apply()
        }

    fun clearSession() {
        prefs.edit().remove("token").apply()
    }
}

class SupabaseClient(private val prefs: AdminPrefs) {
    companion object {
        // Public Supabase publishable key, guarded by Row Level Security on the server.
        const val BASE_URL = "https://zfiadjblxybzfgqmdsby.supabase.co"
        private const val ANON_KEY = "sb_publishable_N9uKbceVZGmv79sWJAgISA_mEmyIrzm"
    }

    private suspend fun request(
        path: String,
        method: String = "GET",
        body: JSONObject? = null,
        useAuth: Boolean = false,
        prefer: String? = null,
    ): Pair<Int, String> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(BASE_URL + path).openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15_000
                readTimeout = 15_000
                setRequestProperty("apikey", ANON_KEY)
                setRequestProperty("Content-Type", "application/json")
                if (prefer != null) setRequestProperty("Prefer", prefer)
                val bearer = if (useAuth && prefs.token != null) prefs.token!! else ANON_KEY
                setRequestProperty("Authorization", "Bearer $bearer")
                if (body != null) {
                    doOutput = true
                    outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            code to text
        } catch (e: Exception) {
            -1 to (e.message ?: "网络请求失败")
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun login(email: String, password: String): ApiResult<String> {
        val payload = JSONObject()
            .put("email", email.trim())
            .put("password", password)
        val (code, out) = request(
            path = "/auth/v1/token?grant_type=password",
            method = "POST",
            body = payload,
            useAuth = false,
        )
        if (code in 200..299) {
            val token = runCatching { AdminDataParser.parseAccessToken(out) }.getOrNull()
            if (token != null) {
                prefs.token = token
                prefs.email = email.trim()
                return ApiResult.Success(token)
            }
            return ApiResult.Error("登录返回缺少访问令牌", code)
        }
        return ApiResult.Error("登录失败，请检查邮箱和密码", code)
    }

    suspend fun fetchMessages(): ApiResult<List<GuestMessage>> {
        val (code, out) = request(
            path = "/rest/v1/guestbook?select=id,name,text,created_at&order=created_at.desc&limit=200",
            method = "GET",
            useAuth = true,
        )
        return when {
            code == 401 -> ApiResult.Unauthorized
            code in 200..299 -> runCatching {
                ApiResult.Success(AdminDataParser.parseMessages(out))
            }.getOrElse {
                ApiResult.Error("留言解析失败", code)
            }
            else -> ApiResult.Error("留言加载失败（$code）", code)
        }
    }

    suspend fun deleteMessage(id: Int): ApiResult<Unit> {
        val (code, _) = request(
            path = "/rest/v1/guestbook?id=eq.$id",
            method = "DELETE",
            useAuth = true,
        )
        return when {
            code == 401 -> ApiResult.Unauthorized
            code in 200..299 -> ApiResult.Success(Unit)
            else -> ApiResult.Error("删除失败（$code）", code)
        }
    }

    suspend fun fetchAnnouncement(): ApiResult<String> {
        val (code, out) = request(
            path = "/rest/v1/site_config?select=value&key=eq.announcement",
            method = "GET",
            useAuth = true,
        )
        return when {
            code == 401 -> ApiResult.Unauthorized
            code in 200..299 -> runCatching {
                ApiResult.Success(AdminDataParser.parseAnnouncement(out))
            }.getOrElse {
                ApiResult.Error("公告解析失败", code)
            }
            else -> ApiResult.Error("公告读取失败（$code）", code)
        }
    }

    suspend fun publishAnnouncement(rawText: String): ApiResult<String> {
        val clean = AdminDataParser.sanitizeAnnouncement(rawText)
        val payload = JSONObject()
            .put("key", "announcement")
            .put("value", clean)
        val (code, _) = request(
            path = "/rest/v1/site_config",
            method = "POST",
            body = payload,
            useAuth = true,
            prefer = "resolution=merge-duplicates",
        )
        return when {
            code == 401 -> ApiResult.Unauthorized
            code in 200..299 -> ApiResult.Success(clean)
            else -> ApiResult.Error("公告发布失败（$code）", code)
        }
    }
}
