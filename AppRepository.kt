package com.aurora.tv.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class AppInfo(
    val label: String,
    val packageName: String,
    val component: ComponentName,
    val icon: ImageBitmap,
    val banner: ImageBitmap?,
    val accent: Color,
)

class AppRepository(private val context: Context) {

    /** Повертає всі запускні програми (Leanback має пріоритет), крім самого лаунчера. */
    fun loadApps(): List<AppInfo> {
        val pm = context.packageManager
        val found = LinkedHashMap<String, ResolveInfo>()
        for (category in listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)) {
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            for (ri in pm.queryIntentActivities(query, 0)) {
                val pkg = ri.activityInfo.packageName
                if (pkg == context.packageName) continue
                if (!found.containsKey(pkg)) found[pkg] = ri
            }
        }
        return found.values
            .mapNotNull { ri -> runCatching { toAppInfo(pm, ri) }.getOrNull() }
            .sortedBy { it.label.lowercase() }
    }

    private fun toAppInfo(pm: PackageManager, ri: ResolveInfo): AppInfo {
        val ai = ri.activityInfo
        val label = ri.loadLabel(pm).toString()
        val iconBmp = ri.loadIcon(pm).toBitmap(192, 192, Bitmap.Config.ARGB_8888)
        val bannerDrawable = runCatching {
            ai.loadBanner(pm) ?: ai.applicationInfo.loadBanner(pm)
        }.getOrNull()
        val bannerBmp = bannerDrawable?.toBitmap(320, 180, Bitmap.Config.ARGB_8888)
        return AppInfo(
            label = label,
            packageName = ai.packageName,
            component = ComponentName(ai.packageName, ai.name),
            icon = iconBmp.asImageBitmap(),
            banner = bannerBmp?.asImageBitmap(),
            accent = accentFrom(bannerBmp ?: iconBmp),
        )
    }

    private fun accentFrom(bmp: Bitmap): Color {
        val fallback = Color(0xFF1E7F8C)
        val px = Bitmap.createScaledBitmap(bmp, 1, 1, true).getPixel(0, 0)
        if (android.graphics.Color.alpha(px) < 40) return fallback
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(px, hsv)
        if (hsv[2] < 0.08f) return fallback
        if (hsv[1] < 0.12f) return Color(0xFF3A4A5C)
        hsv[1] = hsv[1].coerceIn(0.35f, 0.85f)
        hsv[2] = hsv[2].coerceIn(0.40f, 0.65f)
        return Color(android.graphics.Color.HSVToColor(hsv))
    }
}
