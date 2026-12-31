package com.victozee.opencode

import androidx.annotation.Keep
import com.rk.commands.CommandProvider
import com.rk.commands.ToolbarConfiguration
import com.rk.extension.ExtensionAPI
import com.rk.extension.ExtensionContext
import com.rk.extension.api.DisposableManager
import com.victozee.opencode.commands.OpenCodeCommand
import com.victozee.opencode.commands.UpdateCommand

@Keep
@Suppress("unused")
class Main(context: ExtensionContext) : ExtensionAPI(context) {
    private val extensionContext = context
    private val disposables = DisposableManager()
    private var openCodeCommand: OpenCodeCommand? = null

    override fun onLoad() {
        extensionContext.logInfo("Loading OpenCode extension")
        val openCode = OpenCodeCommand(extensionContext)
        openCodeCommand = openCode
        CommandProvider.registerCommand(openCode, disposables)
        CommandProvider.registerCommand(UpdateCommand(extensionContext), disposables)
        ToolbarConfiguration.addEditorToolbarCommand(openCode, index = 0)
        ToolbarConfiguration.addGlobalToolbarCommand(openCode)
        extensionContext.logInfo("Registered OpenCode toolbar button")
    }

    override fun onDispose() {
        extensionContext.logInfo("Disposing OpenCode extension")
        openCodeCommand?.let { command ->
            ToolbarConfiguration.removeEditorToolbarCommand(command)
            ToolbarConfiguration.removeGlobalToolbarCommand(command)
        }
        openCodeCommand = null
        disposables.onDispose()
    }
}
