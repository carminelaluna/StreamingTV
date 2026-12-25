package dev.vixclient

import dev.vixclient.data.remote.Scraper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScraperTest {

    @Test
    fun estrae_embed_da_iframe() {
        val html = """<div src="https://vixcloud.cc/embed/804505?token=abc&amp;expires=1" />"""
        assertEquals("https://vixcloud.cc/embed/804505?token=abc&expires=1", Scraper.embedUrl(html))
    }

    @Test
    fun embed_assente_restituisce_null() {
        assertNull(Scraper.embedUrl("<html></html>"))
    }

    @Test
    fun estrae_parametri_master() {
        val html = "params: { 'token': 'a5b01933f7b6546615ec67af851c1d26', 'expires': '1803394028' }"
        val (token, expires) = Scraper.masterParams(html)!!
        assertEquals("a5b01933f7b6546615ec67af851c1d26", token)
        assertEquals("1803394028", expires)
    }

    @Test
    fun estrae_server() {
        val html = """window.streams = [{"name":"Server1","url":"https://vixcloud.cc/playlist/1?cf=1"}];"""
        assertEquals(1, Scraper.servers(html).size)
        assertEquals("Server1", Scraper.servers(html)[0].name)
    }

    @Test
    fun estrae_card() {
        val html = """<a href="/it/titles/66818-frisco-king"><div><img src="https://cdn.x/y.webp" class="c" alt="Frisco King"></div></a>"""
        val cards = Scraper.cards(html, "https://x")
        assertEquals(1, cards.size)
        assertEquals(66818L, cards[0].id)
        assertEquals("Frisco King", cards[0].name)
    }
}