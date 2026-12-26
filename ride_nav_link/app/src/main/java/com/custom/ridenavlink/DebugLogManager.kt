package com.custom.ridenavlink

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Date
import java.util.Locale

object DebugLogManager {

    private const val TAG = "RideNavDebug"
    private const val MAX_MEMORY_ENTRIES = 300
    private const val MAX_FILE_BYTES = 512L * 1024L
    private const val LOG_FILE_NAME = "ridenav_debug.log"
    private const val PREV_LOG_FILE_NAME = "ridenav_debug.prev.log"

    private val lock = Any()
    private val memoryBuffer = ArrayDeque<String>(MAX_MEMORY_ENTRIES)
    private val timestampFormat = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
    }

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var preferences: AppPreferences? = null

    @Volatile
    private var logFile: File? = null

    @Volatile
    private var prevLogFile: File? = null

    @Volatile
    private var crashHandlerInstalled = false

    fun init(context: Context, prefs: AppPreferences) {
        synchronized(lock) {
            val ctx = context.applicationContext ?: context
            appContext = ctx
            preferences = prefs
            val baseDir = ctx.getExternalFilesDir("logs") ?: File(ctx.filesDir, "logs")
            if (!baseDir.exists()) {
                runCatching { baseDir.mkdirs() }
            }
            logFile = File(baseDir, LOG_FILE_NAME)
            prevLogFile = File(baseDir, PREV_LOG_FILE_NAME)
        }
        log("APP", "DebugLogManager initialized (enabled=${prefs.isDebugLoggingEnabled()})")
    }

    fun installCrashHandler() {
        synchronized(lock) {
            if (crashHandlerInstalled) return
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                runCatching {
                    val sw = StringWriter()
                    throwable.printStackTrace(PrintWriter(sw))
                    val header = buildDeviceHeader()
                    val crashMsg = buildString {
                        append("Uncaught exception on thread '${thread.name}': ")
                        append(throwable.javaClass.name)
                        append(": ")
                        append(throwable.message ?: "")
                        append('\n')
                        append(header)
                        append('\n')
                        append(sw.toString().trimEnd())
                    }
                    recordInternal("CRASH", crashMsg, forcePersist = true)
                }
                previous?.uncaughtException(thread, throwable)
            }
            crashHandlerInstalled = true
        }
    }

    fun log(category: String, message: String) {
        recordInternal(category, message, forcePersist = false)
    }

    fun logError(category: String, message: String, throwable: Throwable? = null) {
        val fullMsg = if (throwable != null) {
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            "$message | ${throwable.javaClass.simpleName}: ${throwable.message}\n${sw.toString().trimEnd()}"
        } else {
            message
        }
        recordInternal(if (category == "CRASH") "CRASH" else "ERROR", "[$category] $fullMsg", forcePersist = true)
    }

    private fun recordInternal(category: String, message: String, forcePersist: Boolean) {
        val normCategory = category.trim().uppercase(Locale.US).ifEmpty { "INFO" }
        val ts = timestampFormat.get()?.format(Date()) ?: ""
        val line = "$ts [$normCategory] $message"

        synchronized(lock) {
            if (memoryBuffer.size >= MAX_MEMORY_ENTRIES) {
                memoryBuffer.removeFirst()
            }
            memoryBuffer.addLast(line)

            val shouldPersist = forcePersist ||
                normCategory == "ERROR" ||
                normCategory == "CRASH" ||
                (preferences?.isDebugLoggingEnabled() == true)

            if (shouldPersist) {
                appendToFileLocked(line)
            }
        }

        if (normCategory == "ERROR" || normCategory == "CRASH") {
            Log.e(TAG, "[$normCategory] $message")
        }
    }

    private fun appendToFileLocked(line: String) {
        val file = logFile ?: return
        try {
            file.parentFile?.let { parent ->
                if (!parent.exists()) parent.mkdirs()
            }
            if (file.exists() && file.length() > MAX_FILE_BYTES) {
                val prev = prevLogFile
                if (prev != null) {
                    if (prev.exists()) prev.delete()
                    file.renameTo(prev)
                } else {
                    file.delete()
                }
            }
            FileOutputStream(file, true).use { fos ->
                fos.write((line + "\n").toByteArray(Charsets.UTF_8))
                fos.fd.sync()
            }
        } catch (_: Throwable) {
        }
    }

    fun readLogsText(categoryFilter: String? = null): String {
        val header = buildDeviceHeader()
        val filterTag = categoryFilter?.trim()?.uppercase(Locale.US)?.takeIf { it.isNotEmpty() }

        val rawLines = synchronized(lock) {
            val lines = mutableListOf<String>()
            val prev = prevLogFile
            val cur = logFile
            val hasFiles = (prev?.exists() == true && prev.length() > 0L) ||
                (cur?.exists() == true && cur.length() > 0L)

            if (hasFiles) {
                if (prev != null && prev.exists()) {
                    runCatching { lines.addAll(prev.readLines(Charsets.UTF_8)) }
                }
                if (cur != null && cur.exists()) {
                    runCatching { lines.addAll(cur.readLines(Charsets.UTF_8)) }
                }
            } else {
                lines.addAll(memoryBuffer)
            }
            lines
        }

        val filtered = if (filterTag == null) {
            rawLines
        } else {
            rawLines.filter { it.contains("[$filterTag]") }
        }

        return buildString {
            append(header)
            append("\n--- LOGS")
            if (filterTag != null) append(" (filtro: $filterTag)")
            append(" ---\n")
            if (filtered.isEmpty()) {
                append("(Nenhum log registrado ainda)")
            } else {
                append(filtered.joinToString("\n"))
            }
        }
    }

    fun getLogFilePath(): String {
        return logFile?.absolutePath ?: "(indisponível)"
    }

    fun getLogSizeBytes(): Long {
        synchronized(lock) {
            val prevSize = prevLogFile?.takeIf { it.exists() }?.length() ?: 0L
            val curSize = logFile?.takeIf { it.exists() }?.length() ?: 0L
            return prevSize + curSize
        }
    }

    fun clearLogs() {
        synchronized(lock) {
            memoryBuffer.clear()
            runCatching { prevLogFile?.delete() }
            runCatching { logFile?.delete() }
        }
    }

    private fun buildDeviceHeader(): String {
        val ctx = appContext
        var appVer = "?"
        var mapsVer = "não instalado"
        if (ctx != null) {
            val pm = ctx.packageManager
            runCatching {
                val pInfo = getPackageInfoCompat(pm, ctx.packageName)
                val vCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) pInfo.longVersionCode else @Suppress("DEPRECATION") pInfo.versionCode.toLong()
                appVer = "${pInfo.versionName ?: "?"} ($vCode)"
            }
            runCatching {
                val mInfo = getPackageInfoCompat(pm, "com.google.android.apps.maps")
                val mCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) mInfo.longVersionCode else @Suppress("DEPRECATION") mInfo.versionCode.toLong()
                mapsVer = "${mInfo.versionName ?: "?"} ($mCode)"
            }
        }
        return "RideNav Link $appVer | Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) | ${Build.MANUFACTURER} ${Build.MODEL} | Maps $mapsVer"
    }

    @Suppress("DEPRECATION")
    private fun getPackageInfoCompat(pm: PackageManager, pkg: String) =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
        } else {
            pm.getPackageInfo(pkg, 0)
        }
}
