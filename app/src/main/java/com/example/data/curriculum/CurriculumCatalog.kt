package com.example.data.curriculum

// Re-export facade keeping file sizes modular and under 500 lines.
object CurriculumCatalog {
    val steps: List<FlowchartStep> get() = ToolsAndLabsData.allSteps
    val lessons: List<LessonItem> get() = ToolsAndLabsData.allLessons
    val tools: List<ReconTool> get() = ToolsAndLabsData.tools
    val quizzes: List<QuizQuestion> get() = ToolsAndLabsData.quizzes
    val labs: List<PracticeLab> get() = ToolsAndLabsData.labs

    fun lessonsByDifficulty(level: DifficultyLevel?): List<LessonItem> =
        if (level == null) lessons else lessons.filter { it.difficulty == level }

    fun findLesson(lessonId: String): LessonItem? =
        lessons.firstOrNull { it.id == lessonId }

    fun findStep(stepId: String): FlowchartStep? =
        steps.firstOrNull { it.id == stepId }
}
