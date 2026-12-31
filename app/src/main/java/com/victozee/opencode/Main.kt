package com.victozee.opencode

import androidx.annotation.Keep
import com.rk.extension.ExtensionAPI
import com.rk.extension.ExtensionContext

@Keep
@Suppress("unused")
class Main(context: ExtensionContext) : ExtensionAPI(context) {
    override fun onLoad() {
        // Called only once when extension is loaded
        // NOTE: Might get called even before the main activity or any UI context is available
    }

    override fun onDispose() {
        // Any running tasks by your extension should be stopped after this function call
        // NOTE: Make sure to also unregister all commands, language servers, etc.
    }
}
