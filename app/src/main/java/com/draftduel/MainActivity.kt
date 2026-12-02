package com.draftduel

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.draftduel.data.Db
import com.draftduel.data.Store
import com.draftduel.game.Game
import com.draftduel.game.Scr
import com.draftduel.ui.AchScreen
import com.draftduel.ui.AdminScreen
import com.draftduel.ui.AucSetupScreen
import com.draftduel.ui.AuctionScreen
import com.draftduel.ui.C
import com.draftduel.ui.DdTheme
import com.draftduel.ui.DraftScreen
import com.draftduel.ui.FormationScreen
import com.draftduel.ui.HistoryScreen
import com.draftduel.ui.HomeScreen
import com.draftduel.ui.MatchScreen
import com.draftduel.ui.ModesScreen
import com.draftduel.ui.ResultScreen
import com.draftduel.ui.SettingsScreen
import com.draftduel.ui.SoldScreen
import com.draftduel.ui.TeamsScreen
import com.draftduel.ui.ToastHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Store.init(this)
        Db.load(this)
        Game.load()
        setContent {
            DdTheme {
                Box(Modifier.fillMaxSize().background(C.bg)) {
                    DdApp()
                    ToastHost()
                }
            }
        }
    }
}

@Composable
fun DdApp() {
    BackHandler(enabled = Game.screen != Scr.HOME) {
        when (Game.screen) {
            Scr.DRAFT, Scr.MATCH, Scr.AUCTION -> Game.home()
            else -> Game.back()
        }
    }
    Crossfade(
        targetState = Game.screen,
        animationSpec = tween(230),
        label = "screen"
    ) { scr ->
    when (scr) {
        Scr.HOME -> HomeScreen()
        Scr.MODES -> ModesScreen()
        Scr.TEAMS -> TeamsScreen()
        Scr.FORMATION -> FormationScreen()
        Scr.DRAFT -> DraftScreen()
        Scr.AUC_SETUP -> AucSetupScreen()
        Scr.AUCTION -> AuctionScreen()
        Scr.SOLD -> SoldScreen()
        Scr.MATCH -> MatchScreen()
        Scr.RESULT -> ResultScreen()
        Scr.SETTINGS -> SettingsScreen()
        Scr.ACH -> AchScreen()
        Scr.HISTORY -> HistoryScreen()
        Scr.ADMIN -> AdminScreen()
    }
    }
}
