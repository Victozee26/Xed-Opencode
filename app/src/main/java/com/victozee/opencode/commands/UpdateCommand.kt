package com.victozee.opencode.commands

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import com.rk.commands.ActionContext
import com.rk.commands.GlobalCommand
import com.rk.extension.ExtensionContext
import com.rk.icons.Icon
import com.victozee.opencode.config.AppConfig
import com.victozee.opencode.terminal.SessionLauncher

class UpdateCommand(private val extensionContext: ExtensionContext) : GlobalCommand() {
    override val id = AppConfig.COMMAND_UPDATE_ID

    override fun getLabel() = AppConfig.COMMAND_UPDATE_LABEL

    override fun getIcon(): Icon = Icon.VectorIcon(Icons.Default.Refresh)

    override fun execute(context: ActionContext) {
        SessionLauncher.launch(context.currentActivity, extensionContext, update = true)
    }
}
