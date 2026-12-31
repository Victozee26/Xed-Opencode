package com.victozee.opencode.terminal

import android.app.Activity
import android.content.Intent
import com.rk.activities.terminal.Terminal
import com.rk.exec.TerminalCommand
import com.rk.exec.launchTerminal
import com.rk.extension.ExtensionContext
import com.rk.terminal.SessionService
import com.rk.utils.toast
import com.victozee.opencode.config.AppConfig

/**
 * Launches or reattaches the OpenCode terminal session in Xed's built-in Terminal activity.
 *
 * Safe to call from any thread; all work is posted to the main thread.
 */
object SessionLauncher {

    fun launch(activity: Activity, context: ExtensionContext, update: Boolean = false) {
        activity.runOnUiThread {
            try {
                launchOnMain(activity, context, update)
            } catch (e: Throwable) {
                reportFailure(context, "Unable to launch OpenCode", e)
            }
        }
    }

    private fun launchOnMain(activity: Activity, context: ExtensionContext, update: Boolean) {
        logInfo(context, "Launch requested (update=$update)")
        SessionServiceClient.bind(
            context = context.appContext,
            onConnected = { binder -> onServiceConnected(activity, context, update, binder) },
            onUnavailable = {
                logInfo(context, "Terminal session service unavailable; launching terminal directly")
                launchFresh(activity, context, update)
            },
        )
    }

    private fun onServiceConnected(
        activity: Activity,
        context: ExtensionContext,
        update: Boolean,
        binder: SessionService.SessionBinder,
    ) {
        try {
            val existing = binder.getSession(AppConfig.TERMINAL_SESSION_ID)
            if (!update && existing != null && existing.isRunning) {
                logInfo(context, "Reattaching to running session ${AppConfig.TERMINAL_SESSION_ID}")
                binder.getService().currentSession.value = AppConfig.TERMINAL_SESSION_ID
                activity.startActivity(Intent(activity, Terminal::class.java))
                return
            }

            if (existing != null) {
                logInfo(context, "Terminating existing session ${AppConfig.TERMINAL_SESSION_ID}")
                binder.terminateSession(AppConfig.TERMINAL_SESSION_ID)
            }

            launchFresh(activity, context, update)
        } catch (e: Throwable) {
            reportFailure(context, "Unable to open OpenCode terminal", e)
        }
    }

    private fun launchFresh(activity: Activity, context: ExtensionContext, update: Boolean) {
        val scriptPath: String
        val workingDir: String
        try {
            scriptPath = ScriptStore.ensure(context)
            workingDir = WorkingDirectoryResolver.resolve()
        } catch (e: Throwable) {
            reportFailure(context, "Unable to prepare OpenCode", e)
            return
        }

        val args =
            if (update) {
                arrayOf(scriptPath, AppConfig.UPDATE_FLAG)
            } else {
                arrayOf(scriptPath)
            }
        val command =
            TerminalCommand(
                sandbox = true,
                exe = AppConfig.SHELL_EXECUTABLE,
                args = args,
                id = AppConfig.TERMINAL_SESSION_ID,
                terminatePreviousSession = true,
                workingDir = workingDir,
            )

        try {
            logInfo(
                context,
                "Launching session ${AppConfig.TERMINAL_SESSION_ID} (update=$update, workdir=$workingDir)",
            )
            launchTerminal(activity, command)
        } catch (e: Throwable) {
            reportFailure(context, "Unable to launch OpenCode", e)
        }
    }

    private fun logInfo(context: ExtensionContext, message: String) {
        try {
            context.logInfo(message)
        } catch (_: Throwable) {
        }
    }

    private fun reportFailure(context: ExtensionContext, message: String, error: Throwable) {
        val detail = error.message?.takeIf { it.isNotBlank() }
        val logMessage = if (detail != null) "$message: $detail" else message
        try {
            context.logError(logMessage)
        } catch (_: Throwable) {
        }
        try {
            toast(logMessage)
        } catch (_: Throwable) {
        }
    }
}
