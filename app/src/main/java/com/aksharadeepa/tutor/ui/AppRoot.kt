package com.aksharadeepa.tutor.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.aksharadeepa.tutor.data.repository.AppContainer
import com.aksharadeepa.tutor.ui.screens.AnalyticsScreen
import com.aksharadeepa.tutor.ui.screens.HomeScreen
import com.aksharadeepa.tutor.ui.screens.QuizScreen
import com.aksharadeepa.tutor.ui.screens.ReviewScreen
import com.aksharadeepa.tutor.ui.screens.SettingsScreen
import com.aksharadeepa.tutor.ui.screens.SyllabusScreen
import com.aksharadeepa.tutor.viewmodel.AppViewModel

val LocalAppContainer = compositionLocalOf<AppContainer> { error("AppContainer missing") }

@Composable
fun AksharaDeepaAppRoot(viewModel: AppViewModel) {
    val nav = rememberNavController()
    val dashboard by viewModel.dashboard.collectAsState()
    val chapters by viewModel.chapters.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val quiz by viewModel.quiz.collectAsState()
    val backStackEntry by nav.currentBackStackEntryAsState()

    LaunchedEffect(quiz.submitted, backStackEntry?.destination?.route) {
        if (quiz.submitted && backStackEntry?.destination?.route == "quiz") {
            nav.navigate("review")
        }
    }

    NavHost(navController = nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                state = dashboard,
                chapters = chapters,
                onSyllabus = { nav.navigate("syllabus") },
                onSettings = { nav.navigate("settings") },
                onAnalytics = { nav.navigate("analytics") },
                onQuiz = { chapterId ->
                    viewModel.startQuiz(chapterId)
                    nav.navigate("quiz")
                }
            )
        }
        composable("syllabus") {
            SyllabusScreen(
                chapters = chapters,
                onBack = { nav.popBackStack() },
                onToggle = viewModel::toggleChapter,
                onDashboard = { nav.navigate("home") },
                onTests = {
                    chapters.firstOrNull()?.let { viewModel.startQuiz(it.id) }
                    nav.navigate("quiz")
                },
                onAnalytics = { nav.navigate("analytics") },
                onProfile = { nav.navigate("settings") },
                onQuiz = { chapterId ->
                    viewModel.startQuiz(chapterId)
                    nav.navigate("quiz")
                }
            )
        }
        composable("quiz") {
            QuizScreen(
                state = quiz,
                onBack = { nav.popBackStack() },
                onSelect = viewModel::selectAnswer,
                onPrevious = viewModel::previousQuestion,
                onNext = viewModel::nextQuestion,
                onSubmit = {
                    viewModel.submitQuiz()
                }
            )
        }
        composable("review") {
            ReviewScreen(
                state = quiz,
                onHome = { nav.navigate("syllabus") { popUpTo("home") } },
                onRetake = {
                    viewModel.startQuiz(quiz.chapterId)
                    nav.navigate("quiz")
                }
            )
        }
        composable("settings") {
            SettingsScreen(
                settings = settings,
                dashboard = dashboard,
                onBack = { nav.popBackStack() },
                onDashboard = { nav.navigate("home") },
                onSyllabus = { nav.navigate("syllabus") },
                onTests = {
                    chapters.firstOrNull()?.let { viewModel.startQuiz(it.id) }
                    nav.navigate("quiz")
                },
                onAnalytics = { nav.navigate("analytics") },
                onSave = viewModel::saveSettings,
                onReset = viewModel::resetProgress
            )
        }
        composable("analytics") {
            AnalyticsScreen(
                dashboard = dashboard,
                chapters = chapters,
                onBack = { nav.popBackStack() },
                onDashboard = { nav.navigate("home") },
                onSyllabus = { nav.navigate("syllabus") },
                onTests = {
                    chapters.firstOrNull()?.let { viewModel.startQuiz(it.id) }
                    nav.navigate("quiz")
                },
                onProfile = { nav.navigate("settings") }
            )
        }
    }
}
