package dev.vixclient.data.remote

import dev.vixclient.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VixCloudDataSource @Inject constructor(
    private val client: OkHttpClient,
    private val resolver: DomainResolver
) : MediaSource {

    private suspend fun base(): String = resolver.baseUrl() ?: throw DomainUnavailable()

    private suspend fun get(url: String): String = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(url).build()
        client.newCall(req).execute().use { r ->
            if (!r.isSuccessful) {
                resolver.noteFailure()
                throw ResolveError("HTTP ${r.code} su $url")
            }
            r.body?.string().orEmpty()
        }
    }

    override suspend fun home(): List<Row> = withContext(Dispatchers.IO) {
        val b = base()
        val html = get("$b/${SiteProfile.LANG}")
        val titles = Scraper.cards(html, b)
        if (titles.isEmpty()) emptyList() else listOf(Row("In evidenza", titles))
    }

    override suspend fun search(query: String): List<Title> = withContext(Dispatchers.IO) {
        val b = base()
        Scraper.cards(get("$b${SiteProfile.PATH_SEARCH}?q=$query"), b)
    }

override suspend fun episodes(titleId: Long): List<Episode> = withContext(Dispatchers.IO) {
        val b = base()
        val path = SiteProfile.PATH_TITLE.replace("{id}", titleId.toString())
        // la rotta Laravel è {id}-{slug}: se senza slug non redirige, si riprova con uno slug fittizio
        val html = runCatching { get(b + path) }
            .getOrElse { get("$b$path-x") }
        Scraper.episodes(html)
    }

    private suspend fun iframeHtml(b: String, titleId: Long, episodeId: Long?): String {
        val candidates = buildList {
            if (episodeId != null) add(SiteProfile.iframe(b, titleId, episodeId))
            add(SiteProfile.iframe(b, titleId, null))
            if (episodeId != null) add(SiteProfile.watch(b, titleId, episodeId))
            add(SiteProfile.watch(b, titleId, null))
        }
        var lastError: Throwable? = null
        for (url in candidates) {
            val html = runCatching { get(url) }
                .getOrElse { lastError = it; "" }
            if (html.isNotEmpty() && Scraper.embedUrl(html) != null) return html
        }
        throw ResolveError("Nessun embed trovato (${lastError?.message ?: "HTML senza embed"})")
    }

    override suspend fun resolve(titleId: Long, episodeId: Long?): StreamHandle =
        withContext(Dispatchers.IO) {
            val b = base()
            val html = iframeHtml(b, titleId, episodeId)

            val embed = Scraper.embedUrl(html) ?: throw ResolveError("Embed non trovato")
            val embedHtml = get(embed)

            val videoId = Scraper.videoId(embedHtml) ?: throw ResolveError("videoId assente")
            val (token, expires) = Scraper.masterParams(embedHtml)
                ?: throw ResolveError("token assente")

            val master = "${SiteProfile.EMBED_HOST}/playlist/$videoId?token=$token&expires=$expires"
            val servers = Scraper.servers(embedHtml)
                .ifEmpty { listOf(ServerOption("Server1", master)) }

            StreamHandle(master, servers, Scraper.thumbnails(embedHtml))
        }
}
