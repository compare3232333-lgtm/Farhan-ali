package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.utils.UILocalizer
import com.example.ui.viewmodel.LanguageViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: LanguageViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val srcLang by viewModel.activeSourceLanguage.collectAsState()
    val targetLang by viewModel.activeTargetLanguage.collectAsState()
    val state by viewModel.quizState.collectAsState()

    if (!state.isActive) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(UILocalizer.translate("quiz_title", srcLang), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            viewModel.closeQuiz()
                            onNavigateBack()
                        },
                        modifier = Modifier.testTag("quiz_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Quiz")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.isFinished) {
                // Celebration Completion Panel
                QuizCompletionView(
                    correctCount = state.correctAnswersCount,
                    totalQuestions = state.questions.size,
                    starsEarned = state.earnedStars,
                    onFinish = {
                        viewModel.closeQuiz()
                        onNavigateBack()
                    },
                    celebrationText = getCelebrationHeader(state.correctAnswersCount, viewModel.activeSourceLanguage.value)
                )
            } else {
                val question = state.questions[state.currentQuestionIndex]

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Question Count Progress Tracker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Question ${state.currentQuestionIndex + 1} of ${state.questions.size}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "⭐ Score: ${state.correctAnswersCount * 5}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Linear slider progress bar
                    val progressValue = (state.currentQuestionIndex + 1).toFloat() / state.questions.size
                    LinearProgressIndicator(
                        progress = { progressValue },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = Color(0xFFE6E0E9)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Centralized Question prompt
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp)
                            .testTag("quiz_question_card")
                    ) {
                        Text(
                            text = question.questionText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Options answers layout
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        question.options.forEachIndexed { index, option ->
                            val isSelected = state.selectedOptionIndex == index
                            val isCorrectAnswer = option == question.correctAnswer
                            
                            val containerColor = when {
                                state.hasAnswered && isCorrectAnswer -> Color(0xFFE6F4EA) // Lush soft green
                                isSelected && state.hasAnswered && !isCorrectAnswer -> Color(0xFFFCE8E6) // Soft error red
                                isSelected && !state.hasAnswered -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.surface
                            }

                            val borderStrokeColor = when {
                                state.hasAnswered && isCorrectAnswer -> Color(0xFF137333) // Emerald green outline
                                isSelected && state.hasAnswered && !isCorrectAnswer -> Color(0xFFC5221F) // Deep crimson outline
                                isSelected && !state.hasAnswered -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline
                            }

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = containerColor),
                                border = BorderStroke(if (isSelected || (state.hasAnswered && isCorrectAnswer)) 2.dp else 1.dp, borderStrokeColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (!state.hasAnswered) {
                                            viewModel.submitAnswer(index)
                                        }
                                    }
                                    .testTag("quiz_option_$index")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Circular letter badge (ABCD)
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    state.hasAnswered && isCorrectAnswer -> Color(0xFF137333)
                                                    isSelected && state.hasAnswered && !isCorrectAnswer -> Color(0xFFC5221F)
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                                }
                                            )
                                    ) {
                                        Text(
                                            text = ('A'.code + index).toChar().toString(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color.White
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Text(
                                        text = option,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (state.hasAnswered && isCorrectAnswer) Color(0xFF137333) else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (state.hasAnswered && isCorrectAnswer) {
                                        Text("✅", fontSize = 16.sp)
                                    } else if (isSelected && state.hasAnswered && !isCorrectAnswer) {
                                        Text("❌", fontSize = 16.sp)
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Navigation button triggers only when answered
                    if (state.hasAnswered) {
                        Button(
                            onClick = { viewModel.nextQuestion() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("quiz_next_button"),
                            shape = RoundedCornerShape(27.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(
                                text = UILocalizer.translate("next", srcLang),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizCompletionView(
    correctCount: Int,
    totalQuestions: Int,
    starsEarned: Int,
    celebrationText: String,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // High fidelity Trophy generated via Compose Canva drawing
        TrophyCartoonDrawing(modifier = Modifier.size(140.dp))

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = celebrationText,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "You passed the quiz!",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Quiz score display card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$correctCount / $totalQuestions",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Correct Answers",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(1.dp, 40.dp)
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "+$starsEarned",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = "Stars Earned",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = onFinish,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("quiz_completion_finish_button"),
            shape = RoundedCornerShape(27.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = "Close",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TrophyCartoonDrawing(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Circle halo soft background
        drawCircle(
            color = Color(0xFFFEF3C7),
            radius = w * 0.45f,
            center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.5f)
        )

        // Trophy base pedestal
        drawRoundRect(
            color = Color(0xFF78350F),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.72f),
            size = androidx.compose.ui.geometry.Size(w * 0.4f, h * 0.1f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )

        // Trophy pedestal neck
        drawRect(
            color = Color(0xFFD97706),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.46f, h * 0.6f),
            size = androidx.compose.ui.geometry.Size(w * 0.08f, h * 0.12f)
        )

        // Trophy Golden cup bowl
        drawArc(
            color = Color(0xFFF59E0B),
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.25f),
            size = androidx.compose.ui.geometry.Size(w * 0.5f, h * 0.4f)
        )
        
        // Trophy Top lip
        drawRoundRect(
            color = Color(0xFFF59E0B),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.22f),
            size = androidx.compose.ui.geometry.Size(w * 0.5f, h * 0.06f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )

        // Handles (Left & Right arches)
        drawCircle(
            color = Color(0xFFF59E0B),
            radius = w * 0.1f,
            center = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.38f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFF59E0B),
            radius = w * 0.1f,
            center = androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.38f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8.dp.toPx())
        )
    }
}

private fun getCelebrationHeader(correct: Int, sourceLang: com.example.data.model.SourceLanguage): String {
    val isPerfect = correct >= 4
    return when (sourceLang) {
        com.example.data.model.SourceLanguage.URDU -> if (isPerfect) "بہت اعلیٰ! 🌟" else "شاندار کوشش! 👍"
        com.example.data.model.SourceLanguage.BALOCHI -> if (isPerfect) "سک شر! 🌟" else "جوانیں کوشست! 👍"
        com.example.data.model.SourceLanguage.SINDHI -> if (isPerfect) "تمام بهترين! 🌟" else "سٺي ڪوشش! 👍"
        com.example.data.model.SourceLanguage.PASHTO -> if (isPerfect) "ډېر ښه! 🌟" else "ښه هڅه! 👍"
        com.example.data.model.SourceLanguage.PUNJABI_SHAHMUKHI -> if (isPerfect) "شاباش بیلی! 🌟" else "چنگی کوشش اے! 👍"
    }
}
