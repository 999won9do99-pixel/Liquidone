package com.example.data

import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import com.example.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    suspend fun loadInstalledApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val selfPackage = context.packageName

        resolveInfos
            .asSequence()
            .filter { it.activityInfo != null }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .mapNotNull { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                // Skip self from app grid to prevent accidental recursive launch confusion;
                // users access LiquidOne settings directly from the desktop/dock.
                if (pkg == selfPackage) return@mapNotNull null

                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg)
                val drawable = runCatching { info.loadIcon(pm) }.getOrNull()
                val bitmap = drawable?.let { renderDrawableToBitmap(it, 160) }
                val dominant = bitmap?.let { extractDominantColor(it) } ?: Color(0xFF56E2FF)
                val isSystem = (info.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                AppEntry(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    iconBitmap = bitmap?.asImageBitmap(),
                    dominantColor = dominant,
                    isSystemApp = isSystem
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun observePackageChanges(): Flow<Unit> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(Unit)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            context.registerReceiver(receiver, filter)
        }
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun isDefaultHomeLauncher(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }
        val intent = Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_HOME) }
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolved?.activityInfo?.packageName == context.packageName
    }

    private fun renderDrawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bitmap = createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }

    private fun extractDominantColor(bitmap: Bitmap): Color {
        var rSum = 0L
        var gSum = 0L
        var bSum = 0L
        var count = 0L
        val step = 12
        for (x in 0 until bitmap.width step step) {
            for (y in 0 until bitmap.height step step) {
                val pixel = bitmap.getPixel(x, y)
                val alpha = (pixel ushr 24) and 0xFF
                if (alpha > 128) {
                    val r = (pixel ushr 16) and 0xFF
                    val g = (pixel ushr 8) and 0xFF
                    val b = pixel and 0xFF
                    // Prefer colorful pixels over pure black/white
                    val maxC = maxOf(r, g, b)
                    val minC = minOf(r, g, b)
                    val weight = if (maxC - minC > 24) 3 else 1
                    rSum += r * weight
                    gSum += g * weight
                    bSum += b * weight
                    count += weight
                }
            }
        }
        if (count == 0L) return Color(0xFF56E2FF)
        return Color(
            red = (rSum / count).toInt().coerceIn(0, 255),
            green = (gSum / count).toInt().coerceIn(0, 255),
            blue = (bSum / count).toInt().coerceIn(0, 255)
        )
    }
}
