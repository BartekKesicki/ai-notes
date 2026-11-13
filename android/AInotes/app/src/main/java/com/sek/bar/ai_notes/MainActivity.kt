
package com.sek.bar.ai_notes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sek.bar.ai_notes.presentation.notes.AiSummaryUiState
import com.sek.bar.ai_notes.presentation.notes.NotesUiEvent
import com.sek.bar.ai_notes.presentation.notes.NotesUiState
import com.sek.bar.ai_notes.presentation.notes.NotesViewModel
import com.sek.bar.ai_notes.ui.theme.AInotesTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AInotesTheme {
                val viewModel: NotesViewModel = hiltViewModel()
                val uiState by viewModel.uiState.collectAsState()
                val aiSummaryStates by viewModel.aiSummaryStates.collectAsStateWithLifecycle()

                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                val snackbarHostState = remember {
                    SnackbarHostState()
                }

                LaunchedEffect(viewModel) {
                    viewModel.events.collect { event ->
                        when (event) {
                            is NotesUiEvent.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(event.message)
                            }
                        }
                    }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet {
                            Text(
                                text = "Menu",
                                modifier = Modifier.padding(16.dp)
                            )

                            NavigationDrawerItem(
                                label = { Text("Sync now") },
                                selected = false,
                                onClick = {
                                    scope.launch {
                                        drawerState.close()
                                        viewModel.syncPendingNotes()
                                    }
                                }
                            )
                        }
                    }
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState)
                        },
                        topBar = {
                            TopAppBar(
                                title = { Text("AI Notes") },
                                navigationIcon = {
                                    TextButton(
                                        onClick = {
                                            scope.launch {
                                                drawerState.open()
                                            }
                                        }
                                    ) {
                                        Text("☰")
                                    }
                                }
                            )
                        }
                    ) { innerPadding ->
                        NotesScreen(
                            uiState = uiState,
                            onCreateNote = viewModel::createNote,
                            onLoadNotes = viewModel::refreshRemoteNotes,
                            onClearSaveFeedback = viewModel::clearSaveFeedback,
                            summaryStates = aiSummaryStates,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}


@Composable
fun NotesScreen(
    uiState: NotesUiState,
    onCreateNote: (String, String) -> Unit,
    onLoadNotes: () -> Unit,
    onClearSaveFeedback: () -> Unit,
    summaryStates: Map<Long, AiSummaryUiState>,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(Unit) {
        onLoadNotes.invoke()
    }

    LaunchedEffect(uiState.notes.firstOrNull()?.localId) {
        if (uiState.notes.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "AI Notes",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                onClearSaveFeedback()
            },
            label = { Text("Title") },
            singleLine = true,
            enabled = !uiState.isSaving,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = content,
            onValueChange = {
                content = it
                onClearSaveFeedback()
            },
            label = { Text("Content") },
            minLines = 3,
            enabled = !uiState.isSaving,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                onCreateNote(title, content)
            },
            enabled = !uiState.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator()
            } else {
                Text("Save note")
            }
        }

        uiState.saveError?.let {
            Text(
                text = "Save note failed: $it",
                color = MaterialTheme.colorScheme.error
            )
        }

        uiState.saveMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.tertiary
            )
        }

        uiState.refreshError?.let {
            Text(
                text = "Note refresh failed: $it",
                color = MaterialTheme.colorScheme.error
            )
        }

        Text(
            text = "Your notes",
            style = MaterialTheme.typography.titleLarge
        )

        if (uiState.isLoading && uiState.notes.isEmpty()) {
            CircularProgressIndicator()
        } else if (uiState.notes.isEmpty()) {
            Text("No notes")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                state = listState,
            ) {
                items(
                    items = uiState.notes,
                    key = { note -> note.localId }
                ) { note ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = note.title,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(note.content)
                            Box(
                                modifier = Modifier.height(12.dp)
                            )
                            NotesItemAiSection(
                                noteId = note.localId,
                                summaryStates = summaryStates
                            )

                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotesItemAiSection(
    noteId: Long,
    summaryStates: Map<Long, AiSummaryUiState>
) {
    Column{
        Text("AI content:", fontWeight = FontWeight.Bold)
        when (val summaryState = summaryStates[noteId] ?: AiSummaryUiState.Idle) {
            AiSummaryUiState.Idle ->
                Text("No AI summary")

            AiSummaryUiState.Pending ->
                Text("Waiting for AI...")

            AiSummaryUiState.Processing ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                    Text("Generating AI summary...")
                }

            is AiSummaryUiState.Completed ->
                Text(summaryState.text)

            is AiSummaryUiState.Failed ->
                Text("Error: ${summaryState.message}")

            AiSummaryUiState.TimeOut ->
                Text("AI generation is taking too long")
        }
    }
}

