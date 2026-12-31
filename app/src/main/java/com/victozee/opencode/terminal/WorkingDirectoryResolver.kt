package com.victozee.opencode.terminal

import com.rk.activities.main.MainActivity
import com.rk.file.FileWrapper
import com.victozee.opencode.config.AppConfig
import java.io.File

object WorkingDirectoryResolver {

    /**
     * Resolves the guest working directory for the OpenCode terminal:
     * active tab scopeRoot -> active tab file's parent directory -> [AppConfig.FALLBACK_WORKING_DIR].
     * Never throws.
     */
    fun resolve(): String {
        return try {
            val tab = MainActivity.instance?.viewModel?.currentVisibleTab
            val projectRoot = (tab?.scopeRoot as? FileWrapper)?.getAbsolutePath()
            val fileParent =
                (tab?.file as? FileWrapper)?.getAbsolutePath()?.let { path ->
                    File(path).parent
                }
            selectWorkingDirectory(projectRoot, fileParent, ::isUsableDirectory)
        } catch (_: Throwable) {
            AppConfig.FALLBACK_WORKING_DIR
        }
    }

    private fun isUsableDirectory(path: String): Boolean {
        return try {
            File(path).isDirectory
        } catch (_: Exception) {
            false
        }
    }
}

internal fun selectWorkingDirectory(
    projectRoot: String?,
    fileParent: String?,
    isUsableDirectory: (String) -> Boolean,
    fallback: String = AppConfig.FALLBACK_WORKING_DIR,
): String {
    val candidates = listOf(projectRoot, fileParent)
    for (candidate in candidates) {
        if (!isValidWorkingDirectoryCandidate(candidate)) continue
        val usable = runCatching { isUsableDirectory(candidate!!) }.getOrDefault(false)
        if (usable) return candidate!!
    }
    return fallback
}

internal fun isValidWorkingDirectoryCandidate(path: String?): Boolean {
    if (path.isNullOrBlank()) return false
    if (!path.startsWith("/")) return false
    if (path.split('/').any { it == ".." }) return false
    return AppConfig.ALLOWED_WORKING_DIR_PREFIXES.any { prefix ->
        path == prefix || path.startsWith("$prefix/")
    }
}
