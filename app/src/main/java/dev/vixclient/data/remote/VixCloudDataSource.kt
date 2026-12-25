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
        Scraper.episodes(get(SiteProfile.watch(b, titleId, null)))
    }

    override suspend fun resolve(titleId: Long, episodeId: Long?): StreamHandle =
        withContext(Dispatchers.IO) {
            val b = base()

            // 1. pagina iframe, fallback pagina watch
            val iframeHtml = runCatching { get(SiteProfile.iframe(b, titleId, episodeId)) }
                .getOrElse { get(SiteProfile.watch(b, titleId, episodeId)) }

            val embed = Scraper.embedUrl(iframeHtml)
                ?: throw ResolveError("Embed non trovato")

            // 2. embed (il Referer lo aggiunge l'interceptor)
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