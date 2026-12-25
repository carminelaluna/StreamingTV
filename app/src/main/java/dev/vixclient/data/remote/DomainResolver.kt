package dev.vixclient.data.remote

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.serialization.decodeFromString

@Singleton
class DomainResolver @Inject constructor(
    private val client: OkHttpClient,
    @ApplicationContext private val ctx: Context
) {
    private val prefs = ctx.getSharedPreferences("domain", Context.MODE_PRIVATE)

    fun override(): String? = prefs.getString(KEY_OVERRIDE, null)
    fun setOverride(url: String?) {
        prefs.edit().apply {
            if (url.isNullOrBlank()) remove(KEY_OVERRIDE) else putString(KEY_OVERRIDE, url.trimEnd('/'))
        }.apply()
    }

    @Synchronized
    fun noteFailure() {
        val n = prefs.getInt(KEY_FAILS, 0) + 1
        prefs.edit().putInt(KEY_FAILS, n).apply()
        if (n >= 3) prefs.edit().remove(KEY_CACHED).putInt(KEY_FAILS, 0).apply()
    }

    suspend fun baseUrl(): String? = withContext(Dispatchers.IO) {
        override()?.let { return@withContext it }

        val cached = prefs.getString(KEY_CACHED, null)
        val at = prefs.getLong(KEY_AT, 0L)
        if (cached != null && System.currentTimeMillis() - at < TTL) return@withContext cached

        val candidates = runCatching {
            Json.decodeFromString<List<String>>(
                ctx.assets.open("domains.json").bufferedReader().use { it.readText() }
            )
        }.getOrDefault(emptyList())

        for (c in candidates) {
            val final = probe(c) ?: continue
            prefs.edit().putString(KEY_CACHED, final).putLong(KEY_AT, System.currentTimeMillis()).apply()
            return@withContext final
        }
        null
    }

    private fun probe(candidate: String): String? = try {
        val req = Request.Builder()
            .url("$candidate/${SiteProfile.LANG}")
            .header("User-Agent", SiteProfile.UA)
            .build()
        client.newCall(req).execute().use { r ->
            val finalHost = r.request.url.let { "${it.scheme}://${it.host}" }
            val body = r.body?.string().orEmpty()
            if (r.isSuccessful && (body.contains("StreamingCommunity") || body.contains("Ziggy"))) finalHost else null
        }
    } catch (e: Exception) {
        null
    }

    private companion object {
        const val KEY_CACHED = "cached"
        const val KEY_AT = "cached_at"
        const val KEY_OVERRIDE = "override"
        const val KEY_FAILS = "fails"
        const val TTL = 24 * 60 * 60 * 1000L
    }
}
