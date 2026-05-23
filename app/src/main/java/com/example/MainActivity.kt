package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguageDetailScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LanguageViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: LanguageViewModel = viewModel()
                    var currentScreen by remember { mutableStateOf("home") }

                    // Intercepting Android structural hardware back button
                    when (currentScreen) {
                        "detail" -> BackHandler { currentScreen = "home" }
                        "quiz" -> BackHandler { 
                            viewModel.closeQuiz()
                            currentScreen = "detail" 
                        }
                    }

                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        Box(modifier = Modifier.padding(innerPadding)) {
                            when (currentScreen) {
                                "home" -> {
                                    HomeScreen(
                                        viewModel = viewModel,
                                        onNavigateToDetail = { currentScreen = "detail" }
                                    )
                                }
                                "detail" -> {
                                    LanguageDetailScreen(
                                        viewModel = viewModel,
                                        onNavigateBack = { currentScreen = "home" },
                                        onNavigateToQuiz = { currentScreen = "quiz" }
                                    )
                                }
                                "quiz" -> {
                                    QuizScreen(
                                        viewModel = viewModel,
                                        onNavigateBack = { currentScreen = "detail" }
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
