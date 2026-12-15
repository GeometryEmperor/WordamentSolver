# WordamentSolver
A Wordament Solver made for Android built with Kotlin and Jetpack Compose.

# Requirements for installation
- Your device requires Android API 23 (Android 6.0 or later).
- Enable installing from unknown sources.

# Usage
1. Selecting any cell in the grid allows you to enter any letter on it.
2. The grid will immediately move to the next tile to enter a number. If you want to edit the previous one, reselect it.
3. You can put any letter on a tile, either a single one or even two letters together. Biletters work as two letters together for the purpose of the solver.
4. If you put one letter in a tile, and then follow it with a slash (/) and another letter, then the tile will count for words that use either letter individually.
5. If the tile starts with a dash (-), then the solver will show words with that tile used as a suffix. Conversely, if the tile ends with a dash, then the solver will show words with that tile used as a prefix.
6. After you have filled all the tiles, press "Solve" and all possible words are shown in a list from longest to shortest and alphabetically.
7. You can select filters to show words with a specific order of letters or words that have a specific number of letters.
8. By pressing "Clear", all tiles are emptied and the word filters are cleared.

# See also
[Sudoku Solver](https://github.com/GeometryEmperor/SudokuSolver)
