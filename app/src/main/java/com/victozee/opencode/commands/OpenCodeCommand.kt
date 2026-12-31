package com.victozee.opencode.commands

import com.rk.commands.ActionContext
import com.rk.commands.GlobalCommand
import com.rk.extension.ExtensionContext
import com.rk.icons.Icon
import com.victozee.opencode.R
import com.victozee.opencode.config.AppConfig
import com.victozee.opencode.terminal.SessionLauncher

class OpenCodeCommand(private val extensionContext: ExtensionContext) : GlobalCommand() {
    override val id = AppConfig.COMMAND_OPEN_ID

    override fun getLabel() = AppConfig.COMMAND_OPEN_LABEL

    override fun getIcon(): Icon = Icon.ExternalResourceIcon(R.drawable.ic_opencode, extensionContext.resources)

    override fun execute(context: ActionContext) {
        SessionLauncher.launch(context.currentActivity, extensionContext, update = false)
    }
}
