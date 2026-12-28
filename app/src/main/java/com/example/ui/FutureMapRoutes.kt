package com.example.ui

enum class BottomTab(val route: String) {
    HOME("home"),
    EXPLORE("explore"),
    PLANS("plans"),
    REPORTS("reports"),
    PROFILE("profile")
}

enum class SubScreen {
    NONE,
    TENTH_PLANNING,
    EDUCATION_SELECTION,
    CAREER_SELECTION,
    QUESTIONS_40,
    DREAM_LIFESTYLE,
    FINANCIAL_GOALS,
    FUTURE_TIMELINE,
    SETTINGS,
    EDIT_PROFILE
}
