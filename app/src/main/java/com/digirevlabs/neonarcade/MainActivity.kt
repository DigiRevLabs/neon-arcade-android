package com.digirevlabs.neonarcade

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewAssetLoader
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

data class ArcadeGame(
    val slug: String,
    val title: String,
    val genre: String,
    val accentHex: Long
)

private val ARCADE_GAMES = listOf(
    ArcadeGame("neon-snake", "Neon Snake", "Arcade", 0xFF00E5FF),
    ArcadeGame("neon-drop", "Neon Drop", "Puzzle", 0xFFA855F7),
    ArcadeGame("neon-2048", "Neon 2048", "Puzzle", 0xFF00E5FF),
    ArcadeGame("neon-word", "Neon Word", "Word", 0xFF10B981),
    ArcadeGame("neon-breakout", "Neon Breakout", "Arcade", 0xFFFFEA00),
    ArcadeGame("neon-pong", "Neon Pong", "Classic", 0xFFA855F7),
    ArcadeGame("neon-chomp", "Neon Chomp", "Maze", 0xFFFFEA00),
    ArcadeGame("neon-flap", "Neon Flap", "Arcade", 0xFF00E5FF),
    ArcadeGame("neon-mines", "Neon Mines", "Logic", 0xFFF59E0B),
    ArcadeGame("neon-asteroids", "Neon Asteroids", "Shooter", 0xFF00E5FF),
    ArcadeGame("neon-hopper", "Neon Hopper", "Classic", 0xFF10B981),
    ArcadeGame("neon-run", "Neon Run", "Runner", 0xFFEC4899),
    ArcadeGame("neon-defender", "Neon Defender", "Shooter", 0xFFEF4444),
    ArcadeGame("neon-strike", "Neon Strike", "Shooter", 0xFFA855F7)
)

private val BgObsidian = Color(0xFF0B0E14)
private val SurfaceCard = Color(0xFF141923)
private val BorderSubtle = Color(0x18FFFFFF)
private val TextPrimary = Color(0xFFF2F5FA)
private val TextMuted = Color(0xFF919EB4)
private val Cyan = Color(0xFF00E5FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = BgObsidian) {
                NeonArcadeApp()
            }
        }
    }
}

@Composable
fun NeonArcadeApp() {
    var activeGame by remember { mutableStateOf<ArcadeGame?>(null) }

    if (activeGame == null) {
        ArcadeHomeScreen(onSelectGame = { activeGame = it })
    } else {
        BackHandler { activeGame = null }
        GamePlayerScreen(
            game = activeGame!!,
            onBack = { activeGame = null }
        )
    }
}

@Composable
private fun ArcadeHomeScreen(onSelectGame: (ArcadeGame) -> Unit) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.clickable { uriHandler.openUri("https://digirevlabs.com/arcade") }) {
                Text(
                    text = "Neon Arcade",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "by DigiRevLabs • digirevlabs.com",
                    color = Cyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = "14 GAMES • OFFLINE",
                color = TextMuted,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(ARCADE_GAMES, key = { it.slug }) { game ->
                val accent = Color(game.accentHex)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCard)
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .clickable { onSelectGame(game) }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = game.genre.uppercase(),
                        color = accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.4.sp
                    )
                    Text(
                        text = game.title,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tap to play →",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun GamePlayerScreen(game: ArcadeGame, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .systemBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCard)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "← Arcade",
                color = Cyan,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onBack() }
            )
            Text(
                text = game.title,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "OFFLINE",
                color = TextMuted,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { context ->
                val assetLoader = WebViewAssetLoader.Builder()
                    .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(context))
                    .build()

                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(android.graphics.Color.parseColor("#0B0E14"))
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            val uri = request?.url ?: return null
                            if (uri.host == WebViewAssetLoader.DEFAULT_DOMAIN) {
                                return assetLoader.shouldInterceptRequest(uri)
                            }
                            // Block any external requests (e.g. Google Fonts) cleanly offline
                            return WebResourceResponse("text/plain", "utf-8", null)
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val url = request?.url?.toString() ?: return true
                            return !url.startsWith("https://${WebViewAssetLoader.DEFAULT_DOMAIN}/assets/games/")
                        }
                    }
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.cacheMode = WebSettings.LOAD_NO_CACHE
                    settings.mediaPlaybackRequiresUserGesture = false
                    loadUrl("https://${WebViewAssetLoader.DEFAULT_DOMAIN}/assets/games/${game.slug}.html")
                }
            },
            onRelease = { webView ->
                webView.stopLoading()
                webView.destroy()
            }
        )
    }
}

