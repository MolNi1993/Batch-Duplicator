package app.multicopy

import android.app.Application

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        DebugLog.init(this)
        AppLocale.init(this)
        DebugLog.startSession("process start")

        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            DebugLog.error("Uncaught exception in thread '${thread.name}'", error)
            DebugLog.close()
            previous?.uncaughtException(thread, error)
        }
    }
}
