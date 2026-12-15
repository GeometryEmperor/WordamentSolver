package com.georgekyvelidis.wordamentsolver.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.georgekyvelidis.wordamentsolver.model.Tile
import com.georgekyvelidis.wordamentsolver.ui.theme.AppColors

@Composable
fun WordamentGrid(
    board: List<List<Tile>>,
    onCellChange: (row: Int, col: Int, value: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequesters = remember { List(16) { FocusRequester() } }
    val cellSize = 56.dp
    val spacing = 6.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(spacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        for (row in 0 until 4) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                for (col in 0 until 4) {
                    val index = row * 4 + col
                    val tile = board[row][col]

                    CellTile(
                        rawValue = tile.raw,
                        onValueChange = { newValue ->
                            onCellChange(row, col, newValue)
                            // Advance only for single-letter entries.
                            // Multi-char (digram/either-or) stays in the same cell.
                            if (newValue.length == 1 && newValue[0].isLetter() && index < 15) {
                                focusRequesters[index + 1].requestFocus()
                            }
                        },
                        onBackspaceOnEmpty = {
                            if (index > 0) focusRequesters[index - 1].requestFocus()
                        },
                        modifier = Modifier
                            .size(cellSize)
                            .focusRequester(focusRequesters[index])
                    )
                }
            }
        }
    }
}

@Composable
private fun CellTile(
    rawValue: String,
    onValueChange: (String) -> Unit,
    onBackspaceOnEmpty: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(rawValue, selection = TextRange(rawValue.length)))
    }

    // Sync when the model changes externally (e.g. Clear button, invalid input rejected)
    LaunchedEffect(rawValue) {
        if (fieldValue.text != rawValue) {
            fieldValue = TextFieldValue(rawValue, selection = TextRange(rawValue.length))
        }
    }

    val isEmpty = rawValue.isEmpty()
    val bg = if (isEmpty) AppColors.cellWhite else AppColors.cellBorder
    val border = AppColors.cellBorder
    val textColor = if (isEmpty) AppColors.cellBorder else AppColors.cellWhite
    val cursorColor = AppColors.gridFrame

    // Shrink the font for multi-character tiles so they don't clip.
    val fontSize = when (rawValue.length) {
        0, 1 -> 22.sp
        2    -> 16.sp
        3    -> 14.sp
        4, 5 -> 11.sp
        else -> 10.sp
    }

    Box(
        modifier = modifier
            .background(color = bg, shape = RoundedCornerShape(6.dp))
            .border(width = 1.dp, color = border, shape = RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = fieldValue,
            onValueChange = { new ->
                if (new.text.isEmpty() && fieldValue.text.isEmpty()) {
                    onBackspaceOnEmpty()
                } else {
                    // Cap at 3 chars to cover "E/N"
                    val capped = new.copy(text = new.text.take(6))
                    fieldValue = capped
                    onValueChange(capped.text)
                }
            },
            modifier = Modifier.fillMaxSize(),
            singleLine = true,
            textStyle = TextStyle(
                textAlign = TextAlign.Center,
                fontSize = fontSize,
                color = textColor
            ),
            cursorBrush = SolidColor(cursorColor),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { /* handled in onValueChange */ }),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center) { inner() }
            }
        )
    }
}