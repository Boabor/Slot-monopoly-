package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.GameScreenState
import com.example.ui.screens.GameScreen
import com.example.ui.screens.LobbyScreen
import com.example.ui.theme.MonopolySlotTheme
import com.example.viewmodel.MonopolyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            MonopolySlotTheme {
                val viewModel: MonopolyViewModel = viewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                when (state.screen) {
                    GameScreenState.LOBBY -> LobbyScreen(
                        state = state,
                        onLanguageSelected = { viewModel.setLanguage(it) },
                        onPlayerCountSelected = { viewModel.setLobbyPlayerCount(it) },
                        onToggleSlotBot = { viewModel.toggleLobbySlotBot(it) },
                        onStartGame = { viewModel.startGame() },
                        onShowRules = { viewModel.setShowRulesDialog(it) }
                    )

                    GameScreenState.PLAYING -> GameScreen(
                        state = state,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}
