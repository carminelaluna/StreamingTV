package dev.vixclient.data

import dev.vixclient.data.local.ProgressDao
import dev.vixclient.data.local.ProgressEntity
import dev.vixclient.domain.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CatalogRepository @Inject constructor(
    private val source: MediaSource,
    private val progress: ProgressDao
) {
    suspend fun home(): List<Row> = source.home()
    suspend fun search(q: String): List<Title> = source.search(q)
    suspend fun episodes(id: Long): List<Episode> = source.episodes(id)

    /** 3 tentativi con backoff: il token scade e il referer viene rivalutato. */
    suspend fun resolve(titleId: Long, episodeId: Long?): StreamHandle {
        var delayMs = 800L
        repeat(3) { attempt ->
            runCatching { return source.resolve(titleId, episodeId) }
                .onFailure {
                    if (attempt == 2) throw it
                    Thread.sleep(delayMs)
                    delayMs *= 2
                }
        }
        throw ResolveError("Risoluzione fallita")
    }

    fun observeProgress(): Flow<List<ProgressEntity>> = progress.observeAll()
    suspend fun progress(key: String): ProgressEntity? = progress.get(key)
    suspend fun saveProgress(p: ProgressEntity) = progress.put(p)
    suspend fun clearProgress(key: String) = progress.delete(key)
}