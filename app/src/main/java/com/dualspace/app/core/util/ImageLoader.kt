package com.dualspace.app.core.util

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import java.util.Collections
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Utility for loading app icons in Compose with caching.
 * Cache access is thread-safe for use from main and background threads.
 */
object ImageLoader {
    private const val CACHE_MAX_SIZE = 50
    private val iconCache = Collections.synchronizedMap(mutableMapOf<String, Drawable>())

    /**
     * Get app icon drawable from PackageManager with caching.
     * Thread-safe: safe to call from main thread or Dispatchers.IO.
     */
    fun getAppIcon(context: Context, packageName: String): Drawable? {
        iconCache[packageName]?.let { return it }
        return try {
            val packageManager = context.packageManager
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            val icon = packageManager.getApplicationIcon(appInfo)
            synchronized(iconCache) {
                if (iconCache.size >= CACHE_MAX_SIZE) {
                    val firstKey = iconCache.keys.firstOrNull()
                    firstKey?.let { iconCache.remove(it) }
                }
                iconCache[packageName] = icon
            }
            icon
        } catch (e: Exception) {
            Logger.w(e, "ImageLoader: Failed to load app icon for $packageName")
            null
        }
    }

    fun clearCache() {
        synchronized(iconCache) { iconCache.clear() }
        Logger.d("ImageLoader: Icon cache cleared")
    }
}

/**
 * Composable function to load app icon from PackageManager
 */
@Composable
fun AppIcon(
    packageName: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 48.dp
) {
    val context = LocalContext.current
    var bitmap by remember(packageName) { mutableStateOf<android.graphics.Bitmap?>(null) }
    
    LaunchedEffect(packageName) {
        bitmap = withContext(Dispatchers.IO) {
            if (packageName != null) {
                try {
                    val drawable = ImageLoader.getAppIcon(context, packageName)
                    drawable?.toBitmap(size.value.toInt(), size.value.toInt())
                } catch (e: Exception) {
                    Logger.w(e, "AppIcon: Failed to load icon for $packageName")
                    null
                }
            } else {
                null
            }
        }
    }
    
    if (bitmap != null) {
        Image(
            painter = BitmapPainter(bitmap!!.asImageBitmap()),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
    } else {
        Icon(
            imageVector = Icons.Default.Android,
            contentDescription = contentDescription,
            modifier = modifier
        )
    }
}

/**
 * Composable function to get app icon painter.
 * Returns BitmapPainter for loaded icon, or null to use Icon(Android) as fallback.
 */
@Composable
fun rememberAppIconPainter(packageName: String?): androidx.compose.ui.graphics.painter.Painter? {
    val context = LocalContext.current
    val drawable = remember(packageName) {
        if (packageName != null) {
            ImageLoader.getAppIcon(context, packageName)
        } else {
            null
        }
    }
    return if (drawable != null) {
        val bitmap = remember(drawable) {
            drawable.toBitmap(48, 48)
        }
        BitmapPainter(bitmap.asImageBitmap())
    } else {
        null
    }
}
