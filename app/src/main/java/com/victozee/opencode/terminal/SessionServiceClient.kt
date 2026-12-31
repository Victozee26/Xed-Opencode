package com.victozee.opencode.terminal

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.content.ContextCompat
import com.rk.terminal.SessionService
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Small single-use helper around Xed's [SessionService].
 *
 * [bind] starts the foreground service and binds to it on the main thread. Exactly one of
 * [onConnected] or [onUnavailable] is invoked on the main thread, and the service connection is
 * unbound exactly once, immediately after [onConnected] returns. Callers must not retain the
 * binder beyond the [onConnected] callback.
 */
object SessionServiceClient {

    fun bind(
        context: Context,
        onConnected: (SessionService.SessionBinder) -> Unit,
        onUnavailable: () -> Unit = {},
    ) {
        val appContext = context.applicationContext ?: context
        val action = Runnable { bindOnMain(appContext, onConnected, onUnavailable) }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            action.run()
        } else {
            Handler(Looper.getMainLooper()).post(action)
        }
    }

    private fun bindOnMain(
        appContext: Context,
        onConnected: (SessionService.SessionBinder) -> Unit,
        onUnavailable: () -> Unit,
    ) {
        Connection(appContext, Intent(appContext, SessionService::class.java), onConnected, onUnavailable)
            .start()
    }

    private class Connection(
        private val appContext: Context,
        private val intent: Intent,
        private val onConnected: (SessionService.SessionBinder) -> Unit,
        private val onUnavailable: () -> Unit,
    ) : ServiceConnection {

        private val settled = AtomicBoolean(false)
        private val unbound = AtomicBoolean(false)

        fun start() {
            try {
                ContextCompat.startForegroundService(appContext, intent)
            } catch (_: Throwable) {
                notifyUnavailable()
                return
            }

            val bound =
                try {
                    appContext.bindService(intent, this, Context.BIND_AUTO_CREATE)
                } catch (_: Throwable) {
                    false
                }
            if (!bound) {
                notifyUnavailable()
            }
        }

        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as? SessionService.SessionBinder
            if (binder == null) {
                notifyUnavailable()
                return
            }
            if (!settled.compareAndSet(false, true)) return

            try {
                onConnected(binder)
            } catch (_: Throwable) {
                // Callers handle their own failures; never crash the main thread from a callback.
            } finally {
                unbindOnce()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            notifyUnavailable()
        }

        override fun onBindingDied(name: ComponentName?) {
            notifyUnavailable()
        }

        override fun onNullBinding(name: ComponentName?) {
            notifyUnavailable()
        }

        private fun notifyUnavailable() {
            if (!settled.compareAndSet(false, true)) return
            unbindOnce()
            try {
                onUnavailable()
            } catch (_: Throwable) {
            }
        }

        private fun unbindOnce() {
            if (!unbound.compareAndSet(false, true)) return
            try {
                appContext.unbindService(this)
            } catch (_: Throwable) {
            }
        }
    }
}
