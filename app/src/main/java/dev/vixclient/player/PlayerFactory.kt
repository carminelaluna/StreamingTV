package dev.vixclient.player

import android.content.Context
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.MediaSource as ExoMediaSource
import androidx.media3.common.MediaItem
import dev.vixclient.data.remote.SiteProfile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayerFactory @Inject constructor() {

    private fun source(url: String): ExoMediaSource {
        val ds = DefaultHttpDataSource.Factory()
            .setDefaultRequestProperties(
                mapOf(
                    "Referer" to SiteProfile.REFERER,
                    "Origin" to "https://vixcloud.cc",
                    "User-Agent" to SiteProfile.UA
                )
            )
            .setAllowCrossProtocolRedirects(true)
        return HlsMediaSource.Factory(ds).createMediaSource(MediaItem.fromUri(url))
    }

    fun build(ctx: Context, url: String, startMs: Long): ExoPlayer =
        ExoPlayer.Builder(ctx).build().apply {
            setMediaSource(source(url))
            prepare()
            if (startMs > 0) seekTo(startMs)
        }
}
