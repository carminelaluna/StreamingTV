package dev.vixclient.domain

data class Title(val id: Long, val slug: String, val name: String, val image: String)
data class Row(val label: String, val titles: List<Title>)
data class Episode(val id: Long, val label: String)
data class ServerOption(val name: String, val url: String)

data class StreamHandle(
    val masterUrl: String,
    val servers: List<ServerOption>,
    val thumbnails: String?
)

class DomainUnavailable : Exception("Nessun dominio raggiungibile")
class ResolveError(msg: String) : Exception(msg)