package com.victozee.opencode.terminal

import com.rk.extension.ExtensionContext
import com.victozee.opencode.config.AppConfig
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

object ScriptStore {

    /**
     * Copies the bundled bootstrap script from the extension assets to [AppConfig.SCRIPT_FILE_NAME]
     * inside [ExtensionContext.extensionFiles], replacing any previous copy, and marks it executable.
     *
     * @return absolute path of the ready-to-run script.
     * @throws IOException if the script cannot be written or made executable.
     */
    fun ensure(context: ExtensionContext): String {
        val destination = File(context.extensionFiles, AppConfig.SCRIPT_FILE_NAME)
        val parent = destination.parentFile
        var temp: File? = null

        try {
            if (parent == null) {
                throw IOException("Script destination has no parent directory: ${destination.absolutePath}")
            }
            if (!parent.isDirectory && !parent.mkdirs() && !parent.isDirectory) {
                throw IOException("Cannot create script directory: ${parent.absolutePath}")
            }

            temp = File.createTempFile("${AppConfig.SCRIPT_FILE_NAME}.", ".tmp", parent)
            context.assets.open(AppConfig.SCRIPT_ASSET_NAME).use { input ->
                FileOutputStream(temp).use { output ->
                    input.copyTo(output)
                    output.fd.sync()
                }
            }

            if (!temp.setExecutable(true, false)) {
                throw IOException("Cannot mark script executable: ${temp.absolutePath}")
            }

            try {
                Files.move(
                    temp.toPath(),
                    destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(
                    temp.toPath(),
                    destination.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                )
            }
            temp = null

            if (!destination.setExecutable(true, false)) {
                throw IOException("Cannot mark script executable: ${destination.absolutePath}")
            }

            val path = destination.absolutePath
            runCatching { context.logInfo("OpenCode script ready at $path") }
            return path
        } catch (e: Exception) {
            runCatching { temp?.delete() }
            runCatching { context.logError("Failed to prepare OpenCode script: ${e.message}") }
            throw e
        }
    }
}
