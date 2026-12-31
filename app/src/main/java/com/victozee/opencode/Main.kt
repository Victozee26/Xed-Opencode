package com.victozee.opencode

import androidx.annotation.Keep
import com.rk.commands.CommandProvider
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

    override fun onLoad() {
        extensionContext.logInfo("Loading OpenCode extension")
        CommandProvider.registerCommand(OpenCodeCommand(extensionContext), disposables)
        CommandProvider.registerCommand(UpdateCommand(extensionContext), disposables)
    }

    override fun onDispose() {
        disposables.onDispose()
        extensionContext.logInfo("Disposing OpenCode extension")
    }
}
