package com.example

import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.ToolCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumCatalogTest {

    @Test
    fun allTenFlowchartStepsArePresent() {
        val stepNumbers = CurriculumCatalog.steps.map { it.stepNumber }.toSet()
        assertEquals((1..10).toSet(), stepNumbers)
    }

    @Test
    fun verticalAndHorizontalReconToolsCoverFlowchartOrder() {
        val toolIds = CurriculumCatalog.tools.map { it.id }
        val vertical = CurriculumCatalog.tools.filter { it.category == ToolCategory.VERTICAL_RECON }.map { it.name }
        assertTrue(vertical.any { it.contains("Google", ignoreCase = true) })
        assertTrue(vertical.any { it.contains("Wayback", ignoreCase = true) })
        assertTrue(vertical.any { it.contains("gau", ignoreCase = true) })
        assertTrue(vertical.any { it.contains("hakrawler", ignoreCase = true) })

        val horizontal = CurriculumCatalog.tools.filter { it.category == ToolCategory.HORIZONTAL_RECON }.map { it.name }
        listOf("Censys", "Subfinder", "Knockpy", "Sublist3r", "Aquatone", "Findomain", "Assetfinder").forEach { req ->
            assertTrue("Missing horizontal recon tool: $req", horizontal.any { it.contains(req, ignoreCase = true) })
        }

        val burpPlugins = CurriculumCatalog.tools.filter { it.category == ToolCategory.BURP_EXTENSION }.map { it.name }
        listOf("JSON Beautifier", "Content-Type Converter", "Authorize", "Upload Scanner", "Reflector", "Param Miner").forEach { ext ->
            assertTrue("Missing Burp extension: $ext", burpPlugins.any { it.contains(ext, ignoreCase = true) })
        }
        assertTrue(toolIds.contains("tool_httprobe"))
    }

    @Test
    fun quizzesAndLabsHaveValidOptionsAndAnswers() {
        assertTrue(CurriculumCatalog.quizzes.size >= 12)
        CurriculumCatalog.quizzes.forEach { q ->
            assertTrue("Quiz ${q.id} has invalid correctIndex", q.correctIndex in q.options.indices)
            assertTrue(q.explanationMm.isNotBlank())
        }
        assertEquals(7, CurriculumCatalog.labs.size)
        CurriculumCatalog.labs.forEach { lab ->
            assertTrue(lab.expectedTokens.isNotEmpty())
        }
    }
}
