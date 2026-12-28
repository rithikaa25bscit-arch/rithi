package com.flasha.app.ui.navigation

sealed class Route(val path: String) {
    data object Splash : Route("splash")
    data object Onboarding : Route("onboarding")
    data object Login : Route("login")
    data object Register : Route("register")
    data object ForgotPassword : Route("forgot_password")
    data object GuestLogin : Route("guest_login")
    data object Home : Route("home")
    data object Categories : Route("categories")
    data object LearningModes : Route("learning_modes")
    data object SentenceBuilder : Route("sentence_builder")
    data object DailyChallenge : Route("daily_challenge")
    data object Favorites : Route("favorites")
    data object ProgressDashboard : Route("progress_dashboard")
    data object Achievements : Route("achievements")
    data object Settings : Route("settings")
    data object Flashcards : Route("flashcards")
    data object Dictionary : Route("dictionary")
    data object WordDetail : Route("word_detail/{wordId}") {
        const val ARG_WORD_ID = "wordId"
        fun create(wordId: Long): String = "word_detail/$wordId"
    }
    data object Quiz : Route("quiz")
    data object Profile : Route("profile")
}
