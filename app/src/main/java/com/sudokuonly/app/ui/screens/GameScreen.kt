package com.sudokuonly.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudokuonly.app.ui.i18n.LocalAppStrings
import com.sudokuonly.app.ui.theme.LocalSudokuBoardColors
import com.sudokuonly.app.viewmodel.formatDuration
import com.sudokuonly.core.model.Cell
import com.sudokuonly.core.model.GameSettings
import com.sudokuonly.core.model.GameState
import com.sudokuonly.core.model.GameStatus
import com.sudokuonly.core.model.Hint
import com.sudokuonly.core.model.Position

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    gameState: GameState,
    settings: GameSettings,
    remainingCounts: Map<Int, Int>,
    activeHint: Hint?,
    onSelectCell: (Position) -> Unit,
    onInputNumber: (Int) -> Unit,
    onErase: () -> Unit,
    onToggleNotes: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onRequestHint: () -> Unit,
    onApplyHint: () -> Unit,
    onDismissHint: () -> Unit,
    onTogglePause: () -> Unit,
    onContinueWithoutLimit: () -> Unit,
    onNewGameSameDifficulty: () -> Unit,
    onOpenSettings: () -> Unit,
    onBackHome: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current

    fun performHaptic() {
        if (settings.hapticFeedback) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.difficultyName(gameState.difficulty),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackHome) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                },
                actions = {
                    IconButton(onClick = onTogglePause) {
                        Icon(
                            imageVector = if (gameState.status == GameStatus.PAUSED) {
                                Icons.Default.PlayArrow
                            } else {
                                Icons.Default.Pause
                            },
                            contentDescription = strings.pause,
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Default.Settings, contentDescription = strings.settings)
                    }
                },
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Status row: Mistakes & Timer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val mistakeText = if (settings.mistakeLimitEnabled) {
                    "${strings.mistakes}: ${gameState.mistakes}/${settings.maxMistakes}"
                } else {
                    "${strings.mistakes}: ${gameState.mistakes}"
                }
                Text(
                    text = mistakeText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (gameState.mistakes > 0) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    },
                    fontWeight = FontWeight.Medium,
                )

                if (settings.showTimer) {
                    Text(
                        text = formatDuration(gameState.elapsedSeconds),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    )
                }
            }

            // 9x9 Sudoku Board (or Paused Overlay)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (gameState.status == GameStatus.PAUSED) {
                    PausedBoardPlaceholder(onResume = onTogglePause)
                } else {
                    SudokuBoardGrid(
                        gameState = gameState,
                        settings = settings,
                        activeHint = activeHint,
                        onSelectCell = { pos ->
                            performHaptic()
                            onSelectCell(pos)
                        },
                    )
                }
            }

            // Hint Banner (if active)
            if (activeHint != null) {
                HintBanner(
                    hint = activeHint,
                    onApply = {
                        performHaptic()
                        onApplyHint()
                    },
                    onDismiss = onDismissHint,
                )
            } else {
                Spacer(Modifier.height(4.dp))
            }

            // Action Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ToolButton(
                    icon = Icons.AutoMirrored.Filled.Undo,
                    label = strings.undo,
                    enabled = gameState.canUndo && gameState.status == GameStatus.IN_PROGRESS,
                    onClick = {
                        performHaptic()
                        onUndo()
                    },
                )
                ToolButton(
                    icon = Icons.AutoMirrored.Filled.Redo,
                    label = strings.redo,
                    enabled = gameState.canRedo && gameState.status == GameStatus.IN_PROGRESS,
                    onClick = {
                        performHaptic()
                        onRedo()
                    },
                )
                ToolButton(
                    icon = Icons.Default.Backspace,
                    label = strings.erase,
                    enabled = gameState.status == GameStatus.IN_PROGRESS,
                    onClick = {
                        performHaptic()
                        onErase()
                    },
                )
                NotesToolButton(
                    isActive = gameState.notesMode,
                    enabled = gameState.status == GameStatus.IN_PROGRESS,
                    onClick = {
                        performHaptic()
                        onToggleNotes()
                    },
                )
                ToolButton(
                    icon = Icons.Default.Lightbulb,
                    label = strings.hint,
                    enabled = gameState.status == GameStatus.IN_PROGRESS,
                    onClick = {
                        performHaptic()
                        onRequestHint()
                    },
                )
            }

            // Number Pad 1-9
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (digit in 1..9) {
                    val remaining = remainingCounts[digit] ?: 0
                    val isCompleted = remaining == 0 && settings.hideCompletedNumbers
                    NumberKeyButton(
                        digit = digit,
                        remaining = remaining,
                        dimmed = isCompleted,
                        enabled = gameState.status == GameStatus.IN_PROGRESS && !isCompleted,
                        onClick = {
                            performHaptic()
                            onInputNumber(digit)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    // Victory Dialog
    if (gameState.status == GameStatus.WON) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(strings.victoryTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(strings.victoryMessage)
                    Spacer(Modifier.height(4.dp))
                    Text("${strings.time}: ${formatDuration(gameState.elapsedSeconds)}")
                    Text("${strings.mistakes}: ${gameState.mistakes}")
                    Text("${strings.hintsUsed}: ${gameState.hintsUsed}")
                }
            },
            confirmButton = {
                Button(onClick = onNewGameSameDifficulty) {
                    Text(strings.playAgain)
                }
            },
            dismissButton = {
                TextButton(onClick = onBackHome) {
                    Text(strings.mainMenu)
                }
            },
        )
    }

    // Game Over Dialog (Mistake limit reached)
    if (gameState.status == GameStatus.LOST) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(strings.gameOverTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.gameOverMessage) },
            confirmButton = {
                Button(onClick = onContinueWithoutLimit) {
                    Text(strings.continueWithoutLimit)
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = onBackHome) {
                        Text(strings.mainMenu)
                    }
                    TextButton(onClick = onNewGameSameDifficulty) {
                        Text(strings.playAgain)
                    }
                }
            },
        )
    }
}

@Composable
private fun SudokuBoardGrid(
    gameState: GameState,
    settings: GameSettings,
    activeHint: Hint?,
    onSelectCell: (Position) -> Unit,
) {
    val boardColors = LocalSudokuBoardColors.current
    val selected = gameState.selectedPosition
    val selectedValue = selected?.let { gameState.board[it].value }?.takeIf { it != 0 }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .background(boardColors.boardBackground),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            for (r in 0..8) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    for (c in 0..8) {
                        val pos = Position(r, c)
                        val cell = gameState.board[pos]
                        val isSelected = selected == pos
                        val isRelated = settings.highlightRelatedCells && selected != null && !isSelected &&
                            (selected.row == r || selected.col == c || selected.boxIndex == pos.boxIndex)
                        val isSameNumber = settings.highlightSameNumbers && selectedValue != null &&
                            !isSelected && cell.value == selectedValue
                        val isMistake = settings.highlightMistakes && cell.isFilled && !cell.isGiven &&
                            cell.value != gameState.solution[pos].value
                        val isHintTarget = activeHint?.position == pos
                        val isHintRelated = activeHint != null && pos in activeHint.relatedPositions

                        val bgColor = when {
                            isMistake -> boardColors.errorCell
                            isHintTarget -> boardColors.hintCell
                            isSelected -> boardColors.selectedCell
                            isHintRelated -> boardColors.hintRelatedCell
                            isSameNumber -> boardColors.sameNumberCell
                            isRelated -> boardColors.relatedCell
                            else -> Color.Transparent
                        }

                        SudokuCellView(
                            cell = cell,
                            backgroundColor = bgColor,
                            isMistake = isMistake,
                            onClick = { onSelectCell(pos) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }
        }

        // Crisp 9x9 Grid Lines overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = size.width / 9f
            val cellH = size.height / 9f
            val thinStroke = 1.dp.toPx()
            val thickStroke = 2.5.dp.toPx()

            for (i in 0..9) {
                val isThick = i % 3 == 0
                val stroke = if (isThick) thickStroke else thinStroke
                val color = if (isThick) boardColors.thickGridLine else boardColors.thinGridLine

                val x = i * cellW
                drawLine(
                    color = color,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = stroke,
                )

                val y = i * cellH
                drawLine(
                    color = color,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = stroke,
                )
            }
        }
    }
}

@Composable
private fun SudokuCellView(
    cell: Cell,
    backgroundColor: Color,
    isMistake: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val boardColors = LocalSudokuBoardColors.current

    Box(
        modifier = modifier
            .background(backgroundColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (cell.isFilled) {
            Text(
                text = cell.value.toString(),
                fontSize = 22.sp,
                fontWeight = if (cell.isGiven) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    isMistake -> boardColors.errorText
                    cell.isGiven -> boardColors.givenText
                    else -> boardColors.userText
                },
            )
        } else if (cell.notes.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp),
            ) {
                for (nr in 0..2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        for (nc in 0..2) {
                            val digit = nr * 3 + nc + 1
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (digit in cell.notes) {
                                    Text(
                                        text = digit.toString(),
                                        fontSize = 9.sp,
                                        lineHeight = 9.sp,
                                        color = boardColors.notesText,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PausedBoardPlaceholder(onResume: () -> Unit) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = strings.gamePaused,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.gamePausedHint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Button(onClick = onResume) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(strings.resume)
            }
        }
    }
}

@Composable
private fun HintBanner(
    hint: Hint,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = strings.hintTitle(hint.type),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = strings.hintBody(hint.type, hint.value),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(strings.hintDismiss)
                }
                Spacer(Modifier.width(4.dp))
                Button(
                    onClick = onApply,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                ) {
                    Text("${strings.hintApply} (${hint.value})")
                }
            }
        }
    }
}

@Composable
private fun ToolButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .alpha(if (enabled) 1f else 0.38f),
    ) {
        Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(2.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun NotesToolButton(
    isActive: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val strings = LocalAppStrings.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .alpha(if (enabled) 1f else 0.38f),
    ) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = if (isActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = if (isActive) strings.notesOn else strings.notesOff,
                        fontSize = 8.sp,
                    )
                }
            }
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = strings.notes,
                tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = strings.notes,
            style = MaterialTheme.typography.labelSmall,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun NumberKeyButton(
    digit: Int,
    remaining: Int,
    dimmed: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(58.dp)
            .alpha(if (dimmed) 0.25f else 1f),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 0.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = digit.toString(),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = remaining.toString(),
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            )
        }
    }
}
