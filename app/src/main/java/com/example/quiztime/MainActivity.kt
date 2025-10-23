package com.example.quiztime
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
data class Question(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswer: Int
)
val questionList = listOf(
    Question(1, "What is the capital of France?",
        listOf("Berlin", "Madrid", "Paris", "Rome"), 2),
    Question(2, "Which programming language is used for Android development?",
        listOf("Python", "Kotlin", "Swift", "C#"), 1),
    Question(3, "Who developed the theory of relativity?",
        listOf("Newton", "Einstein", "Tesla", "Bohr"), 1),
    Question(4, "Which planet is known as the Red Planet?",
        listOf("Venus", "Mars", "Jupiter", "Saturn"), 1),
    Question(5, "Which data structure uses LIFO?",
        listOf("Queue", "Array", "Stack", "Tree"), 2)
)

class QuizState {
    var currentIndex by mutableStateOf(0)
    var score by mutableStateOf(0)

    fun currentQuestion() = questionList[currentIndex]
    fun checkAnswer(selectedIndex: Int) {
        if (selectedIndex == currentQuestion().correctAnswer) score++
        currentIndex++
    }
    fun hasNextQuestion(): Boolean = currentIndex < questionList.size
    fun reset() {
        currentIndex = 0
        score = 0
    }
}
@Composable
fun OptionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(text)
    }
}
@Composable
fun StartScreen(onStartClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🧠 QuizTime", fontSize = 30.sp)
        Spacer(Modifier.height(16.dp))
        Text("Test your general knowledge!", fontSize = 18.sp)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onStartClick) {
            Text("Start Quiz")
        }
    }
}

@Composable
fun QuizScreen(state: QuizState, onQuizFinish: () -> Unit) {
    val question = state.currentQuestion()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text("Question ${state.currentIndex + 1} / ${questionList.size}", fontSize = 20.sp)
        Text(question.question, fontSize = 22.sp)

        question.options.forEachIndexed { index, option ->
            OptionButton(option) {
                state.checkAnswer(index)
                if (!state.hasNextQuestion()) {
                    onQuizFinish()
                }
            }
        }
    }
}

@Composable
fun ResultScreen(score: Int, total: Int, onRestart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎉 Quiz Completed!", fontSize = 28.sp)
        Spacer(Modifier.height(16.dp))
        Text("Your Score: $score / $total", fontSize = 22.sp)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRestart) {
            Text("Restart Quiz")
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val state = remember { QuizState() }
                var currentScreen by remember { mutableStateOf("start") }

                when (currentScreen) {
                    "start" -> StartScreen {
                        state.reset()
                        currentScreen = "quiz"
                    }

                    "quiz" -> QuizScreen(state) {
                        currentScreen = "result"
                    }

                    "result" -> ResultScreen(
                        score = state.score,
                        total = questionList.size
                    ) {
                        state.reset()
                        currentScreen = "start"
                    }
                }
            }
        }
    }
}
