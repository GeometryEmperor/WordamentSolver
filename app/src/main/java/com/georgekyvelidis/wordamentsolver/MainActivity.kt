package com.georgekyvelidis.wordamentsolver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.georgekyvelidis.wordamentsolver.ui.SolverScreen
import com.georgekyvelidis.wordamentsolver.ui.theme.WordamentSolverTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WordamentSolverTheme {
                SolverScreen()
            }
        }
    }
}
