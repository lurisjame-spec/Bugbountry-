package com.example.data.curriculum

enum class DifficultyLevel(val labelEn: String, val labelMm: String) {
    BEGINNER("Beginner", "အခြေခံ"),
    INTERMEDIATE("Intermediate", "အလယ်အလတ်"),
    ADVANCED("Advanced", "အဆင့်မြင့်")
}

enum class ToolCategory(val labelEn: String, val labelMm: String) {
    VERTICAL_RECON("Vertical Recon", "Vertical Recon ကိရိယာများ"),
    HORIZONTAL_RECON("Horizontal Recon", "Horizontal Recon ကိရိယာများ"),
    PIPELINE("Pipeline & Probing", "Automation နှင့် Probing"),
    BURP_EXTENSION("Burp Extension", "Burp Suite Extensions")
}

data class LessonItem(
    val id: String,
    val stepNumber: Int,
    val titleEn: String,
    val titleMm: String,
    val difficulty: DifficultyLevel,
    val summaryMm: String,
    val detailedExplanationMm: String,
    val codeOrCommandExample: String = "",
    val authorizedLabExercise: String = "",
    val githubUrl: String = "",
    val learningTipMm: String = ""
)

data class FlowchartStep(
    val id: String,
    val stepNumber: Int,
    val branchLabel: String,
    val titleEn: String,
    val titleMm: String,
    val subtitleMm: String,
    val difficulty: DifficultyLevel,
    val lessons: List<LessonItem>
)

data class ReconTool(
    val id: String,
    val name: String,
    val category: ToolCategory,
    val difficulty: DifficultyLevel,
    val purposeMm: String,
    val installationCmd: String,
    val usageExample: String,
    val chainingNotesMm: String,
    val githubUrl: String
)

data class QuizQuestion(
    val id: String,
    val moduleId: String,
    val moduleLabel: String,
    val questionMm: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationMm: String
)

data class PracticeLab(
    val id: String,
    val titleEn: String,
    val titleMm: String,
    val category: String,
    val difficulty: DifficultyLevel,
    val scenarioMm: String,
    val targetSnippet: String,
    val taskPromptMm: String,
    val hintMm: String,
    val expectedTokens: List<String>,
    val solutionExplanationMm: String
)
