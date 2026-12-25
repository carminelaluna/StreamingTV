package dev.vixclient.data.remote

object SiteProfile {
    const val LANG = "it"
    const val PATH_IFRAME = "/$LANG/iframe/{id}"
    const val PATH_WATCH = "/$LANG/watch/{id}"
    const val PATH_TITLE = "/$LANG/titles/{id}"
    const val PATH_SEARCH = "/$LANG/search"
    const val REFERER = "https://vixcloud.cc/"
    const val EMBED_HOST = "https://vixcloud.cc"

    const val UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
        "(KHTML, like Gecko) Chrome/125.0.0.0 Safari/537.36"

    fun imageHost(base: String) = "https://cdn." + base.substringAfter("://")
    fun iframe(base: String, id: Long, ep: Long?): String {
        val u = base + PATH_IFRAME.replace("{id}", id.toString())
        return if (ep != null) "$u?episode_id=$ep" else u
    }
    fun watch(base: String, id: Long, ep: Long?): String {
        val u = base + PATH_WATCH.replace("{id}", id.toString())
        return if (ep != null) "$u?episode_id=$ep" else u
    }
}