package dev.vixclient.ui

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val TITLE = "title/{id}?name={name}"
    const val PLAYER = "player/{titleId}?episodeId={episodeId}&name={name}&image={image}"
    fun title(id: Long, name: String) = "title/$id?name=${name.encode()}"
    fun player(titleId: Long, episodeId: Long?, name: String, image: String) =
        "player/$titleId?episodeId=${episodeId ?: 0}&name=${name.encode()}&image=${image.encode()}"
}

private fun String.encode() = java.net.URLEncoder.encode(this, "UTF-8")

@Composable
fun Root() {
    val nav: NavHostController = rememberNavController()
    NavHost(nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenTitle = { nav.navigate(Routes.title(it.id, it.name)) },
                onOpenResume = { p ->
                    nav.navigate(Routes.player(p.titleId, p.episodeId, p.name, p.image))
                },
                onSettings = { nav.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.SETTINGS) { SettingsScreen(onBack = { nav.popBackStack() }) }
        composable(Routes.TITLE) { backStack ->
            TitleScreen(
                titleId = backStack.arguments?.getString("id")?.toLongOrNull() ?: 0L,
                titleName = backStack.arguments?.getString("name").orEmpty(),
                onPlay = { ep, name, img -> nav.navigate(Routes.player(backStack.arguments?.getString("id")!!.toLong(), ep, name, img)) },
                onBack = { nav.popBackStack() }
            )
        }
        composable(Routes.PLAYER) { backStack ->
            PlayerScreen(
                titleId = backStack.arguments?.getString("titleId")?.toLongOrNull() ?: 0L,
                episodeId = backStack.arguments?.getString("episodeId")?.toLongOrNull()?.takeIf { it > 0 },
                name = backStack.arguments?.getString("name").orEmpty(),
                image = backStack.arguments?.getString("image").orEmpty(),
                onBack = { nav.popBackStack() }
            )
        }
    }
}
