package dev.vixclient.domain

interface MediaSource {
    suspend fun home(): List<Row>
    suspend fun search(query: String): List<Title>
    suspend fun episodes(titleId: Long): List<Episode>
    suspend fun resolve(titleId: Long, episodeId: Long?): StreamHandle
}