package dev.vixclient.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.vixclient.data.remote.SiteProfile
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetModule {

    /** Cookie jar in memoria: serve solo a superare il bootstrap XSRF. */
    private class MemoryCookieJar : CookieJar {
        private val store = ConcurrentHashMap<String, MutableList<Cookie>>()
        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            store.getOrPut(url.host) { mutableListOf() }.apply {
                cookies.forEach { c -> removeAll { it.name == c.name }; add(c) }
            }
        }
        override fun loadForRequest(url: HttpUrl): List<Cookie> = store[url.host].orEmpty()
    }

    @Provides
    @Singleton
    fun client(): OkHttpClient = OkHttpClient.Builder()
        .cookieJar(MemoryCookieJar())
        .followRedirects(true)
        .addInterceptor { chain ->
            val req = chain.request()
            val host = req.url.host
            val b = req.newBuilder().header("User-Agent", SiteProfile.UA)
            if (host == "vixcloud.cc" || host.endsWith("vix-content.net")) {
                b.header("Referer", SiteProfile.REFERER)
                b.header("Origin", "https://vixcloud.cc")
            }
            chain.proceed(b.build())
        }
        .build()
}