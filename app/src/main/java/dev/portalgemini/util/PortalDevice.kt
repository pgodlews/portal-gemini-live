package dev.portalgemini.util

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager

/**
 * Meta Portal models, identified by build codename first and model name or panel size second.
 * Codenames follow the Wormhole Display project: cipher = Portal+ Gen 2, aloha/ohana = Portal+ Gen 1,
 * terry/panam = Portal Go, omni = Portal Mini, ripley = Portal TV.
 */
enum class PortalDevice(val displayName: String) {
    PORTAL_PLUS_GEN2("Portal+ (Gen 2)"),
    PORTAL_PLUS_GEN1("Portal+ (Gen 1)"),
    PORTAL_GO("Portal Go"),
    PORTAL_MINI("Portal Mini"),
    PORTAL_TV("Portal TV"),
    PORTAL_OTHER("Portal"),
    NOT_PORTAL("Android Device");

    val isPortal: Boolean
        get() = this != NOT_PORTAL

    /**
     * Fixed-stand models stay in landscape. The Portal+ Gen 1 swivels between landscape and
     * portrait and the Portal Mini stands either way up, so they follow the device's rotation.
     */
    val hasFixedLandscapeStand: Boolean
        get() = this == PORTAL_PLUS_GEN2 || this == PORTAL_GO || this == PORTAL_TV

    companion object {
        fun detect(
            manufacturer: String?,
            model: String?,
            device: String?,
            product: String?,
            displayWidth: Int = 0,
            displayHeight: Int = 0
        ): PortalDevice {
            val m = model.orEmpty()
            val ids = listOf(device.orEmpty(), product.orEmpty())
            fun codename(vararg names: String) = ids.any { id -> names.any { id.contains(it, ignoreCase = true) } }
            val isPlus = m.contains("+") || m.contains("Plus", ignoreCase = true)

            return when {
                codename("ripley") || (m.contains("Portal", true) && m.contains("TV", true)) -> PORTAL_TV
                codename("terry", "panam") || (m.contains("Portal", true) && m.contains("Go", true)) -> PORTAL_GO
                codename("omni") || (m.contains("Portal", true) && m.contains("Mini", true)) -> PORTAL_MINI
                codename("cipher") -> PORTAL_PLUS_GEN2
                // Portal+ Gen 2 has a 2160x1440 panel; Gen 1 is 1920x1080.
                isPlus && maxOf(displayWidth, displayHeight) >= 2160 -> PORTAL_PLUS_GEN2
                codename("aloha", "ohana") || isPlus && m.contains("Portal", true) -> PORTAL_PLUS_GEN1
                manufacturer.equals("Facebook", true) || manufacturer.equals("Meta", true) ||
                    m.contains("Portal", true) -> PORTAL_OTHER
                else -> NOT_PORTAL
            }
        }

        fun current(context: Context): PortalDevice {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
            return detect(Build.MANUFACTURER, Build.MODEL, Build.DEVICE, Build.PRODUCT, metrics.widthPixels, metrics.heightPixels)
        }

        /** Whether the app should follow the device's rotation instead of locking to landscape. */
        fun followsRotation(context: Context, device: PortalDevice = current(context)): Boolean {
            if (device.hasFixedLandscapeStand) return false
            if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)) return false
            val sensors = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            return sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
        }
    }
}
