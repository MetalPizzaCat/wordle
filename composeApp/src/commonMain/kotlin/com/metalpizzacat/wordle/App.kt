package com.metalpizzacat.wordle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

import wordle.composeapp.generated.resources.Res


@Composable
@Preview
fun App(viewModel: WordsViewModel = viewModel { WordsViewModel() }) {
    MaterialTheme {
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LaunchedEffect(Unit) {
                viewModel.loadWords(Res.readBytes("files/words.txt").decodeToString().split("\n"))
            }
            WordGame()
        }
    }
}

@Composable
fun WordGame(viewModel: WordsViewModel = viewModel { WordsViewModel() }) {
    AnimatedVisibility(viewModel.currentWord == null || viewModel.endMessage != null) {
        Button({ viewModel.startNewGame() }) {
            Text("Start game")
        }
    }
    AnimatedVisibility(viewModel.currentWord != null) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Column(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                AnimatedVisibility(viewModel.isInvalidWord) {
                    Text("Unknown word", color = Color.Red)
                }
                Row {
                    WordGrid(
                        viewModel.currentEntry,
                        viewModel.previousGuesses,
                    )
                }
            }
            AnimatedVisibility(viewModel.endMessage != null) {
                if (viewModel.endMessage != null) {
                    Column {
                        Text(
                            viewModel.endMessage!!,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth().align(
                                Alignment.CenterHorizontally
                            )
                        )
                        Text(
                            "The word is: ${viewModel.currentWord ?: "Something went wrong"}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth().align(
                                Alignment.CenterHorizontally
                            )
                        )
                    }
                }
            }
            CharacterInputBoard { viewModel.addCharacter(it) }
        }
    }
}

@Composable
fun WordLine(entry: List<CharacterEntry>) {
    Row {
        for (i in 0..<5) {
            Box(
                Modifier.border(2.dp, color = Color.Black)
                    .background(
                        color = Color(
                            (entry.getOrElse(
                                i,
                                { CharacterEntry(' ', CharacterResultType.UNKNOWN) })).type.color
                        )
                    ).padding(5.dp)
            ) {
                Text(
                    entry.getOrNull(i)?.character?.toString() ?: "_",
                    modifier = Modifier.padding(10.dp),
                    fontSize = 24.sp
                )

            }
        }
    }
}

@Composable
fun CharacterInputBoard(
    viewModel: WordsViewModel = viewModel { WordsViewModel() },
    characterPressed: (Char) -> Unit = {}
) {


    Column(Modifier.fillMaxWidth()) {
        listOf("qwertyuiop", "asdfghjkl", "zxcvbnm").forEachIndexed { i, keyboardRow ->

            Row(Modifier.align(Alignment.CenterHorizontally)) {
                if (i == 2) {
                    Button(
                        onClick = { viewModel.submit() },
                        enabled = (viewModel.currentWord?.length ?: 0) == 5
                    ) {
                        Text("Go")
                    }
                }
                keyboardRow.forEach { ch ->
                    Button(
                        onClick = { characterPressed(ch) },
                        shape = RectangleShape,
                        colors = ButtonColors(
                            Color(viewModel.getCharacterInfo(ch).color),
                            contentColor = Color(viewModel.getCharacterInfo(ch).textColor),
                            disabledContentColor = Color.Gray,
                            disabledContainerColor = Color.Blue
                        ),
                        contentPadding = PaddingValues(
                            top = 3.dp,
                            bottom = 3.dp,
                            start = 1.dp,
                            end = 1.dp
                        ),
                        modifier = Modifier.padding(1.dp).weight(0.1f, fill = false)
                    ) {
                        Text("$ch", fontSize = 24.sp)
                    }
                }
                if (i == 2) {
                    Button(onClick = { viewModel.removeCharacter() }) {
                        Text("<-")
                    }
                }
            }


        }
    }
}

@Composable
fun WordGrid(
    current: String,
    previous: List<List<CharacterEntry>>,
) {
    Column {
        previous.forEach { e -> WordLine(e) }
        WordLine(current.map { ch -> CharacterEntry(ch, CharacterResultType.UNKNOWN) })
        for (i in 0..<(4 - previous.size)) {
            WordLine(List(4, { CharacterEntry('_', CharacterResultType.UNKNOWN) }))
        }
    }
}

@Preview
@Composable
fun GuessPreview() {
    WordLine(
        listOf(
            CharacterEntry('W', CharacterResultType.WRONG_POSITION),
            CharacterEntry('H', CharacterResultType.CORRECT),
            CharacterEntry('E', CharacterResultType.INCORRECT),
            CharacterEntry('A', CharacterResultType.INCORRECT),
            CharacterEntry('T', CharacterResultType.UNKNOWN)
        )
    )
}