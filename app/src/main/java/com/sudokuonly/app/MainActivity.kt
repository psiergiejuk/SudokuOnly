package com.sudokuonly.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sudokuonly.app.ui.i18n.LocalAppStrings
import com.sudokuonly.app.ui.i18n.stringsFor
import com.sudokuonly.app.ui.screens.GameScreen
import com.sudokuonly.app.ui.screens.HomeScreen
import com.sudokuonly.app.ui.screens.SettingsScreen
import com.sudokuonly.app.ui.screens.StatsScreen
import com.sudokuonly.app.ui.theme.SudokuOnlyTheme
import com.sudokuonly.app.viewmodel.Screen
import com.sudokuonly.app.viewmodel.SudokuViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SudokuOnlyApp()
        }
    }
}

@Composable
fun SudokuOnlyApp(viewModel: SudokuViewModel = viewModel()) {
    val settings by viewModel.settings.collectAsState()
    val savedGame by viewModel.savedGame.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val screen by viewModel.currentScreen.collectAsState()
    val gameState by viewModel.gameState.collectAsState()
    val remainingCounts by viewModel.remainingCounts.collectAsState()
    val activeHint by viewModel.activeHint.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = screen != Screen.HOME) {
        viewModel.navigateBack()
    }

    val strings = stringsFor(settings.language)

    CompositionLocalProvider(LocalAppStrings provides strings) {
        SudokuOnlyTheme(appTheme = settings.theme) {
            when (screen) {
                Screen.HOME -> HomeScreen(
                    savedGame = savedGame,
                    isGenerating = isGenerating,
                    onContinue = viewModel::continueSavedGame,
                    onStartNewGame = viewModel::startNewGame,
                    onOpenStats = { viewModel.navigateTo(Screen.STATS) },
                    onOpenSettings = { viewModel.navigateTo(Screen.SETTINGS) },
                )

                Screen.GAME -> {
                    val state = gameState
                    if (state != null) {
                        GameScreen(
                            gameState = state,
                            settings = settings,
                            remainingCounts = remainingCounts,
                            activeHint = activeHint,
                            onSelectCell = viewModel::selectCell,
                            onInputNumber = viewModel::inputNumber,
                            onErase = viewModel::eraseSelected,
                            onToggleNotes = viewModel::toggleNotesMode,
                            onUndo = viewModel::undo,
                            onRedo = viewModel::redo,
                            onRequestHint = viewModel::requestHint,
                            onApplyHint = viewModel::applyActiveHint,
                            onDismissHint = viewModel::dismissHint,
                            onTogglePause = viewModel::togglePause,
                            onContinueWithoutLimit = viewModel::continueWithoutMistakeLimit,
                            onNewGameSameDifficulty = { viewModel.startNewGame(state.difficulty) },
                            onOpenSettings = { viewModel.navigateTo(Screen.SETTINGS) },
                            onBackHome = viewModel::navigateBack,
                        )
                    } else {
                        viewModel.navigateBack()
                    }
                }

                Screen.SETTINGS -> SettingsScreen(
                    settings = settings,
                    onUpdateSettings = viewModel::updateSettings,
                    onBack = viewModel::navigateBack,
                )

                Screen.STATS -> StatsScreen(
                    stats = stats,
                    onResetStats = viewModel::resetStats,
                    onBack = viewModel::navigateBack,
                )
            }
        }
    }
}
