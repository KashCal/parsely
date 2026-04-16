package org.onekash.parsely

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Verifies that only the intended public API surface is exposed.
 * Only QuickAddParser, QuickAddResult, and ParseConfidence should be public.
 */
class PublicApiSurfaceTest {

    private val expectedPublicTypes = setOf(
        "QuickAddParser",
        "QuickAddResult",
        "ParseConfidence"
    )

    @Test
    fun `only expected types are non-internal in root package`() {
        // Scan the root package source directory for .kt files without 'internal' modifier.
        // This catches accidentally public types that a hardcoded list would miss.
        val rootPkgDir = File("src/main/kotlin/org/onekash/parsely")
        assertTrue("Source directory should exist", rootPkgDir.isDirectory)

        val rootKtFiles = rootPkgDir.listFiles { f -> f.extension == "kt" && f.isFile } ?: emptyArray()

        val publicTypes = rootKtFiles
            .filter { file ->
                val content = file.readText()
                // A type is public if its declaration line does NOT start with 'internal'
                content.lines().any { line ->
                    val trimmed = line.trim()
                    (trimmed.startsWith("object ") ||
                        trimmed.startsWith("class ") ||
                        trimmed.startsWith("data class ") ||
                        trimmed.startsWith("enum class ") ||
                        trimmed.startsWith("fun interface ") ||
                        trimmed.startsWith("interface ") ||
                        trimmed.startsWith("sealed "))
                }
            }
            .map { it.nameWithoutExtension }
            .toSet()

        assertEquals(
            "Only QuickAddParser, QuickAddResult, and ParseConfidence should be public in root package",
            expectedPublicTypes,
            publicTypes
        )
    }

    @Test
    fun `all types in sub-packages are internal`() {
        // Scan all sub-package source directories and verify every type declaration is 'internal'
        val rootDir = File("src/main/kotlin/org/onekash/parsely")
        val subDirs = rootDir.listFiles { f -> f.isDirectory } ?: emptyArray()

        val violations = mutableListOf<String>()
        for (dir in subDirs) {
            val ktFiles = dir.walkTopLevel().filter { it.extension == "kt" }
            for (file in ktFiles) {
                val content = file.readText()
                content.lines().forEachIndexed { lineNum, line ->
                    // Only check top-level declarations (no leading whitespace).
                    // Nested/private classes inside internal objects are fine.
                    if (line.isNotEmpty() && !line[0].isWhitespace()) {
                        val isTypeDecl = line.startsWith("object ") ||
                            line.startsWith("class ") ||
                            line.startsWith("data class ") ||
                            line.startsWith("enum class ") ||
                            line.startsWith("fun interface ") ||
                            line.startsWith("interface ") ||
                            line.startsWith("sealed ")
                        if (isTypeDecl) {
                            violations.add("${file.name}:${lineNum + 1}: $line")
                        }
                    }
                }
            }
        }

        assertTrue(
            "All types in sub-packages should be internal, but found public: $violations",
            violations.isEmpty()
        )
    }

    private fun File.walkTopLevel() = (listFiles() ?: emptyArray()).asSequence()

    @Test
    fun `QuickAddParser has parse method`() {
        val parseMethod = QuickAddParser::class.java.methods.find { it.name == "parse" }
        assertTrue("QuickAddParser should have a public parse method", parseMethod != null)
    }

    @Test
    fun `QuickAddResult fields are accessible`() {
        val methods = QuickAddResult::class.java.methods.map { it.name }

        assertTrue("title getter", methods.contains("getTitle"))
        assertTrue("startDate getter", methods.contains("getStartDate"))
        assertTrue("startTime getter", methods.contains("getStartTime"))
        assertTrue("endTime getter", methods.contains("getEndTime"))
        assertTrue("location getter", methods.contains("getLocation"))
        assertTrue("rrule getter", methods.contains("getRrule"))
        assertTrue("emoji getter", methods.contains("getEmoji"))
        assertTrue("isAllDay getter", methods.any { it == "isAllDay" || it == "getAllDay" })
        assertTrue("confidence getter", methods.contains("getConfidence"))
    }

    @Test
    fun `ParseConfidence has expected values`() {
        val values = ParseConfidence.values()
        assertEquals(3, values.size)
        assertEquals(ParseConfidence.HIGH, values[0])
        assertEquals(ParseConfidence.MEDIUM, values[1])
        assertEquals(ParseConfidence.LOW, values[2])
    }
}
