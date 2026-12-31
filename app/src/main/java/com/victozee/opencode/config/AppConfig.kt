package com.victozee.opencode.config

object AppConfig {
    const val LOG_TAG = "OpenCode"

    const val COMMAND_OPEN_ID = "com.victozee.opencode.open"
    const val COMMAND_UPDATE_ID = "com.victozee.opencode.update"
    const val COMMAND_OPEN_LABEL = "OpenCode"
    const val COMMAND_UPDATE_LABEL = "OpenCode: Update"

    const val TERMINAL_SESSION_ID = "opencode"

    const val SCRIPT_ASSET_NAME = "opencode.sh"
    const val SCRIPT_FILE_NAME = "opencode.sh"
    const val UPDATE_FLAG = "--update"

    const val SHELL_EXECUTABLE = "/bin/bash"
    const val FALLBACK_WORKING_DIR = "/home"
    val ALLOWED_WORKING_DIR_PREFIXES: List<String> = listOf("/storage", "/sdcard", "/data")
}
