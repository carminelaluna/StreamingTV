package dev.vixclient.data.remote

import dev.vixclient.domain.Episode
import dev.vixclient.domain.ServerOption
import dev.vixclient.domain.Title
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

/**
 * Parsing puro: nessun I/O, così è testabile.
 * Tutti i selettori sono deliberatamente tolleranti: il markup cambia.
 */
object Scraper {

    private val EMBED = Regex("""https://vixcloud\.cc/embed/[^"'\s<>]+""")

    /**
     * Aggancia la card intera dall'anchor: id e slug vengono dall'href,
     * l'immagine dal primo <img> interno, il nome dall'alt se presente.
     * L'ordine degli attributi è irrilevante.
     */
    private val CARD = Regex("""<a[^>]+href="[^"]*?/titles/(\d+)-([^"#?]*)"[^>]*>([\s\S]{0,600}?)</a>""")
    private val IMG_SRC = Regex("""(?:data-src|srcset|src)="\s*(https?://[^"\s,]+)""")
    private val IMG_ALT = Regex("""alt="([^"]*)"""")

    private val EPISODE_NUM = Regex("""class="number"[^>]*>\s*(\d+)\s*<""")
    private val EPISODE_ID = Regex("""data-episode-id="(\d+)"|episode_id=(\d+)""")

    private val STREAMS = Regex("""window\.streams\s*=\s*(\[[\s\S]*?])\s*;""")
    private val TOKEN = Regex("""'token'\s*:\s*'([a-fA-F0-9]{16,64})'""")
    private val EXPIRES = Regex("""'expires'\s*:\s*'(\d+)'""")
    private val VIDEO_ID = Regex("""id:\s*'(\d+)'""")
    private val THUMBS = Regex("""window\.thumbnailsUrl\s*=\s*'([^']+)'""")

    @Serializable
    private data class StreamDto(val name: String = "Server", val url: String = "")

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private fun String.humanize() = replace('-', ' ').replaceFirstChar { it.uppercase() }

    fun embedUrl(html: String): String? =
        EMBED.find(html)?.value?.replace("&amp;", "&")

    fun cards(html: String, base: String): List<Title> =
        CARD.findAll(html).mapNotNull { m ->
            val id = m.groupValues[1].toLongOrNull() ?: return@mapNotNull null
            val slug = m.groupValues[2]
            val inner = m.groupValues[3]
            val img = IMG_SRC.find(inner)?.groupValues?.get(1) ?: return@mapNotNull null
            val alt = IMG_ALT.find(inner)?.groupValues?.get(1).orEmpty()
            Title(
                id = id,
                slug = slug,
                name = alt.ifBlank { slug.humanize() },
                image = img
            )
        }.distinctBy { it.id }.toList()

    fun episodes(html: String): List<Episode> =
        html.split("class=\"slider-item\"")
            .mapNotNull { chunk ->
                val num = EPISODE_NUM.find(chunk)?.groupValues?.get(1)?.toIntOrNull()
                    ?: return@mapNotNull null
                val real = EPISODE_ID.find(chunk)?.let { m ->
                    m.groupValues[1].ifBlank { m.groupValues[2] }.toLongOrNull()
                }
                Episode(real ?: num.toLong(), "Episodio $num")
            }
            .distinctBy { it.label }

    fun videoId(html: String): String? = VIDEO_ID.find(html)?.groupValues?.get(1)

    fun masterParams(html: String): Pair<String, String>? {
        val token = TOKEN.find(html)?.groupValues?.get(1) ?: return null
        val expires = EXPIRES.find(html)?.groupValues?.get(1) ?: return null
        return token to expires
    }

    fun servers(html: String): List<ServerOption> {
        val raw = STREAMS.find(html)?.groupValues?.get(1) ?: return emptyList()
        return runCatching {
            json.decodeFromString<List<StreamDto>>(raw)
                .filter { it.url.isNotBlank() }
                .map { ServerOption(it.name, it.url) }
        }.getOrDefault(emptyList())
    }

    fun thumbnails(html: String): String? = THUMBS.find(html)?.groupValues?.get(1)
}
