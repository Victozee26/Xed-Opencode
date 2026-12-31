package com.victozee.opencode.terminal

import com.victozee.opencode.config.AppConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkingDirectoryResolverTest {

    private val alwaysUsable: (String) -> Boolean = { true }

    // --- selection order ---

    @Test
    fun selectWorkingDirectory_prefersValidProjectRootOverFileParent() {
        val seen = mutableListOf<String>()
        val result = selectWorkingDirectory(
            projectRoot = "/storage/emulated/0/project",
            fileParent = "/storage/emulated/0/project/src",
            isUsableDirectory = { seen.add(it); true },
        )

        assertEquals("/storage/emulated/0/project", result)
        assertEquals(listOf("/storage/emulated/0/project"), seen)
    }

    @Test
    fun selectWorkingDirectory_usesFileParentWhenProjectRootIsNull() {
        val result = selectWorkingDirectory(
            projectRoot = null,
            fileParent = "/sdcard/project",
            isUsableDirectory = alwaysUsable,
        )

        assertEquals("/sdcard/project", result)
    }

    @Test
    fun selectWorkingDirectory_usesFileParentWhenProjectRootIsInvalid() {
        val result = selectWorkingDirectory(
            projectRoot = "/database/not-allowed",
            fileParent = "/sdcard/project",
            isUsableDirectory = alwaysUsable,
        )

        assertEquals("/sdcard/project", result)
    }

    @Test
    fun selectWorkingDirectory_usesFileParentWhenProjectRootIsUnusable() {
        val result = selectWorkingDirectory(
            projectRoot = "/storage/emulated/0/project",
            fileParent = "/sdcard/project",
            isUsableDirectory = { it == "/sdcard/project" },
        )

        assertEquals("/sdcard/project", result)
    }

    @Test
    fun selectWorkingDirectory_usesProjectRootWhenFileParentIsUnusable() {
        val result = selectWorkingDirectory(
            projectRoot = "/data/user/0/app",
            fileParent = "/sdcard/missing",
            isUsableDirectory = { it == "/data/user/0/app" },
        )

        assertEquals("/data/user/0/app", result)
    }

    @Test
    fun selectWorkingDirectory_predicateDeterminesWhichValidCandidateWins() {
        val projectRoot = "/storage/emulated/0/project"
        val fileParent = "/sdcard/project"

        val picksFileParent = selectWorkingDirectory(
            projectRoot = projectRoot,
            fileParent = fileParent,
            isUsableDirectory = { it != projectRoot },
        )
        val picksProjectRoot = selectWorkingDirectory(
            projectRoot = projectRoot,
            fileParent = fileParent,
            isUsableDirectory = { it != fileParent },
        )

        assertEquals(fileParent, picksFileParent)
        assertEquals(projectRoot, picksProjectRoot)
    }

    @Test
    fun selectWorkingDirectory_fallsBackWhenBothCandidatesAreNull() {
        val result = selectWorkingDirectory(
            projectRoot = null,
            fileParent = null,
            isUsableDirectory = alwaysUsable,
            fallback = "/custom/fallback",
        )

        assertEquals("/custom/fallback", result)
    }

    @Test
    fun selectWorkingDirectory_fallsBackWhenBothCandidatesAreInvalid() {
        val result = selectWorkingDirectory(
            projectRoot = "relative/path",
            fileParent = "/storage2/nope",
            isUsableDirectory = alwaysUsable,
            fallback = "/custom/fallback",
        )

        assertEquals("/custom/fallback", result)
    }

    @Test
    fun selectWorkingDirectory_fallsBackWhenBothCandidatesAreUnusable() {
        val result = selectWorkingDirectory(
            projectRoot = "/storage/emulated/0/a",
            fileParent = "/sdcard/b",
            isUsableDirectory = { false },
            fallback = "/custom/fallback",
        )

        assertEquals("/custom/fallback", result)
    }

    @Test
    fun selectWorkingDirectory_defaultFallbackIsAppConfigFallback() {
        val result = selectWorkingDirectory(
            projectRoot = null,
            fileParent = null,
            isUsableDirectory = alwaysUsable,
        )

        assertEquals(AppConfig.FALLBACK_WORKING_DIR, result)
        assertEquals("/home", result)
    }

    @Test
    fun selectWorkingDirectory_doesNotThrowWhenPredicateThrows() {
        val result = selectWorkingDirectory(
            projectRoot = "/storage/emulated/0/project",
            fileParent = "/sdcard/project",
            isUsableDirectory = { path ->
                if (path == "/storage/emulated/0/project") error("boom") else true
            },
        )

        assertEquals("/sdcard/project", result)
    }

    @Test
    fun selectWorkingDirectory_doesNotConsultPredicateForInvalidCandidates() {
        val seen = mutableListOf<String>()
        val result = selectWorkingDirectory(
            projectRoot = "relative",
            fileParent = "/storage2/lookalike",
            isUsableDirectory = { seen.add(it); true },
            fallback = "/fallback",
        )

        assertEquals("/fallback", result)
        assertTrue(seen.isEmpty())
    }

    // --- candidate validation ---

    @Test
    fun isValidWorkingDirectoryCandidate_acceptsPathsUnderAllowedPrefixes() {
        assertTrue(isValidWorkingDirectoryCandidate("/storage/emulated/0/project"))
        assertTrue(isValidWorkingDirectoryCandidate("/sdcard/proj"))
        assertTrue(isValidWorkingDirectoryCandidate("/data/user/0/app"))
    }

    @Test
    fun isValidWorkingDirectoryCandidate_acceptsExactAllowedPrefixes() {
        for (prefix in AppConfig.ALLOWED_WORKING_DIR_PREFIXES) {
            assertTrue("Expected exact prefix $prefix to be accepted", isValidWorkingDirectoryCandidate(prefix))
        }
        assertTrue(isValidWorkingDirectoryCandidate("/data"))
    }

    @Test
    fun isValidWorkingDirectoryCandidate_rejectsNullBlankAndRelativePaths() {
        assertFalse(isValidWorkingDirectoryCandidate(null))
        assertFalse(isValidWorkingDirectoryCandidate(""))
        assertFalse(isValidWorkingDirectoryCandidate("   "))
        assertFalse(isValidWorkingDirectoryCandidate("storage/emulated/0/project"))
        assertFalse(isValidWorkingDirectoryCandidate("./project"))
        assertFalse(isValidWorkingDirectoryCandidate("project"))
    }

    @Test
    fun isValidWorkingDirectoryCandidate_rejectsDotDotTraversal() {
        assertFalse(isValidWorkingDirectoryCandidate("/data/.."))
        assertFalse(isValidWorkingDirectoryCandidate("/data/user/../secret"))
        assertFalse(isValidWorkingDirectoryCandidate("/storage/emulated/0/../../etc"))
        assertFalse(isValidWorkingDirectoryCandidate("/sdcard/.."))
    }

    @Test
    fun isValidWorkingDirectoryCandidate_rejectsLookalikePrefixes() {
        assertFalse(isValidWorkingDirectoryCandidate("/database"))
        assertFalse(isValidWorkingDirectoryCandidate("/storage2/x"))
        assertFalse(isValidWorkingDirectoryCandidate("/sdcardfoo"))
        assertFalse(isValidWorkingDirectoryCandidate("/datax/y"))
    }

    @Test
    fun isValidWorkingDirectoryCandidate_rejectsPathsOutsideAllowedPrefixes() {
        assertFalse(isValidWorkingDirectoryCandidate("/home"))
        assertFalse(isValidWorkingDirectoryCandidate("/etc"))
        assertFalse(isValidWorkingDirectoryCandidate("/"))
    }
}
