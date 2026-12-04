package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class CharacterLookupResult(
    val source: LookupSource,
    val characterName: String,
    val level: Int? = null,
    val profession: String? = null,
    val outpost: String? = null,
    val clan: String? = null,
    val primaryWeapon: String? = null,
    val armour: String? = null,
    val weeklyTs: Long? = null,
    val profileUrl: String? = null,
    val statusNote: String = ""
)

enum class LookupSource(val label: String) {
    COMMUNITY_DIRECTORY("Directorio de Comunidad (Tiempo Real)"),
    OFFICIAL_WEB("Perfil Público Dead Frontier"),
    NOT_FOUND("Sin resultados")
}

class CharacterLookupService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()
) {
    /**
     * Attempts a real HTTP lookup against Dead Frontier's public profiler endpoint.
     * Dead Frontier frequently protects web pages with session cookies or anti-bot gates,
     * so failures return null cleanly instead of fabricating mock stats.
     */
    suspend fun fetchPublicWebProfile(characterName: String): CharacterLookupResult? = withContext(Dispatchers.IO) {
        val clean = characterName.trim()
        if (clean.length < 2) return@withContext null
        val encoded = URLEncoder.encode(clean, "UTF-8")
        val url = "https://www.dfprofiler.com/profile/view?username=$encoded"
        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "DFTacticalAndroid/1.0")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val html = response.body?.string().orEmpty()
                if (html.isBlank() || html.contains("Not Found", ignoreCase = true) ||
                    html.contains("Just a moment", ignoreCase = true)
                ) {
                    return@withContext null
                }
                val level = Regex("""Level\s*[:<>/a-zA-Z0-9="'\s]*?(\d{1,3})""", RegexOption.IGNORE_CASE)
                    .find(html)?.groupValues?.getOrNull(1)?.toIntOrNull()?.takeIf { it in 1..415 }
                val profession = Regex("""Profession\s*[:<>/a-zA-Z0-9="'\s]*?([A-Za-z ]{3,25})""", RegexOption.IGNORE_CASE)
                    .find(html)?.groupValues?.getOrNull(1)?.trim()
                val clan = Regex("""Clan\s*[:<>/a-zA-Z0-9="'\s]*?([A-Za-z0-9 _\-]{2,30})""", RegexOption.IGNORE_CASE)
                    .find(html)?.groupValues?.getOrNull(1)?.trim()

                if (level == null && profession == null) return@withContext null
                CharacterLookupResult(
                    source = LookupSource.OFFICIAL_WEB,
                    characterName = clean,
                    level = level,
                    profession = profession,
                    clan = clan,
                    profileUrl = url,
                    statusNote = "Datos públicos obtenidos desde DFProfiler."
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
