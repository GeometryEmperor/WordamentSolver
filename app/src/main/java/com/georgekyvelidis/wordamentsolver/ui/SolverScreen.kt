package com.georgekyvelidis.wordamentsolver.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.georgekyvelidis.wordamentsolver.model.SolverUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolverScreen(viewModel: SolverViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isLandscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wordament Solver") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (isLandscape) {
            LandscapeContent(
                state = state,
                onCellChange = viewModel::updateCell,
                onSolve = viewModel::solveBoard,
                onClear = viewModel::clearBoard,
                onMinLengthChange = viewModel::setMinLengthFilter,
                onTextFilterChange = viewModel::setTextFilter,
                onClearFilters = viewModel::clearFilters,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        } else {
            PortraitContent(
                state = state,
                onCellChange = viewModel::updateCell,
                onSolve = viewModel::solveBoard,
                onClear = viewModel::clearBoard,
                onMinLengthChange = viewModel::setMinLengthFilter,
                onTextFilterChange = viewModel::setTextFilter,
                onClearFilters = viewModel::clearFilters,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            )
        }
    }
}

/* ---------- Portrait ---------- */

@Composable
private fun PortraitContent(
    state: SolverUiState,
    onCellChange: (Int, Int, String) -> Unit,
    onSolve: () -> Unit,
    onClear: () -> Unit,
    onMinLengthChange: (Int) -> Unit,
    onTextFilterChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            WordamentGrid(
                board = state.board,
                onCellChange = onCellChange
            )
        }

        ActionButtons(
            isSolving = state.isSolving,
            onSolve = onSolve,
            onClear = onClear
        )

        if (state.isSolving) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.errorMessage?.let { ErrorText(it) }

        HorizontalDivider()

        ResultsSection(
            state = state,
            onMinLengthChange = onMinLengthChange,
            onTextFilterChange = onTextFilterChange,
            onClearFilters = onClearFilters,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
    }
}

/* ---------- Landscape ---------- */

@Composable
private fun LandscapeContent(
    state: SolverUiState,
    onCellChange: (Int, Int, String) -> Unit,
    onSolve: () -> Unit,
    onClear: () -> Unit,
    onMinLengthChange: (Int) -> Unit,
    onTextFilterChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Left: grid
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(top = 8.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            WordamentGrid(
                board = state.board,
                onCellChange = onCellChange
            )
        }

        // Right: controls + results
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ActionButtons(
                isSolving = state.isSolving,
                onSolve = onSolve,
                onClear = onClear
            )

            if (state.isSolving) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            state.errorMessage?.let { ErrorText(it) }

            HorizontalDivider()

            ResultsSection(
                state = state,
                onMinLengthChange = onMinLengthChange,
                onTextFilterChange = onTextFilterChange,
                onClearFilters = onClearFilters,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }
}

/* ---------- Shared pieces ---------- */

@Composable
private fun ActionButtons(
    isSolving: Boolean,
    onSolve: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onSolve,
            modifier = Modifier.weight(1f),
            enabled = !isSolving,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(if (isSolving) "Solving..." else "Solve")
        }
        OutlinedButton(
            onClick = onClear,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Text("Clear")
        }
    }
}

@Composable
private fun ErrorText(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun ResultsSection(
    state: SolverUiState,
    onMinLengthChange: (Int) -> Unit,
    onTextFilterChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        val headerText = buildString {
            append("Found ${state.foundWords.size} words")
            if (state.visibleWords.size != state.foundWords.size) {
                append(" (showing ${state.visibleWords.size})")
            }
        }
        Text(
            text = headerText,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        FilterBar(
            minLength = state.minLengthFilter,
            textFilter = state.textFilter,
            onMinLengthChange = onMinLengthChange,
            onTextFilterChange = onTextFilterChange,
            onClearFilters = onClearFilters
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(state.visibleWords) { word ->
                Text(
                    text = word,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun FilterBar(
    minLength: Int,
    textFilter: String,
    onMinLengthChange: (Int) -> Unit,
    onTextFilterChange: (String) -> Unit,
    onClearFilters: () -> Unit
) {
    var minLengthRaw by remember(minLength) {
        mutableStateOf(if (minLength == 0) "" else minLength.toString())
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = textFilter,
            onValueChange = onTextFilterChange,
            modifier = Modifier.weight(1f),
            label = { Text("Filter text") },         // new
            singleLine = true
        )

        OutlinedTextField(
            value = minLengthRaw,
            onValueChange = { raw ->
                val digits = raw.filter { it.isDigit() }.take(2)
                minLengthRaw = digits
                onMinLengthChange(digits.toIntOrNull() ?: 0)
            },
            modifier = Modifier.width(88.dp),
            label = { Text("Min len") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            )
        )

        if (textFilter.isNotEmpty() || minLength != 0) {
            TextButton(onClick = onClearFilters) {
                Text("Clear")
            }
        }
    }
}