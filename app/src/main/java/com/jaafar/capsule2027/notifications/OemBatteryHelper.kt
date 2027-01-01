package com.jaafar.capsule2027.notifications

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings

enum class OemFamily { SAMSUNG, XIAOMI, HUAWEI, OPPO_REALME, ONEPLUS_VIVO, GENERIC }

/**
 * Tailored OEM battery-optimization guidance, with special first-class support
 * for Samsung Galaxy S24 Ultra (One UI 6.1/7/8 Device Care deep-sleeping apps).
 */
object OemBatteryHelper {

    fun detectOem(): OemFamily {
        val m = Build.MANUFACTURER.lowercase()
        return when {
            m.contains("samsung") -> OemFamily.SAMSUNG
            m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") -> OemFamily.XIAOMI
            m.contains("huawei") || m.contains("honor") -> OemFamily.HUAWEI
            m.contains("oppo") || m.contains("realme") -> OemFamily.OPPO_REALME
            m.contains("oneplus") || m.contains("vivo") || m.contains("iqoo") -> OemFamily.ONEPLUS_VIVO
            else -> OemFamily.GENERIC
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun guidanceTextArabic(): String = when (detectOem()) {
        OemFamily.SAMSUNG ->
            "على Samsung Galaxy (One UI): افتح معلومات التطبيق ← البطارية ← اختر «غير مقيّد»، وتأكد أن التطبيق ليس ضمن «التطبيقات في السكون العميق» داخل العناية بالجهاز."
        OemFamily.XIAOMI ->
            "على Xiaomi/Redmi/POCO: افتح معلومات التطبيق ← توفير البطارية ← اختر «بلا قيود» وفعّل «التشغيل التلقائي»."
        OemFamily.HUAWEI ->
            "على Huawei/Honor: افتح الإعدادات ← التطبيقات ← تشغيل التطبيق ← اضبطه يدوياً واسمح بالتشغيل بالخلفية."
        OemFamily.OPPO_REALME ->
            "على Oppo/Realme: افتح البطارية ← إدارة بطارية التطبيق ← اسمح بالنشاط في الخلفية."
        OemFamily.ONEPLUS_VIVO ->
            "على OnePlus/Vivo: افتح معلومات التطبيق ← استخدام البطارية ← اختر «غير مقيّد»."
        OemFamily.GENERIC ->
            "اختر «غير مقيّد» في إعدادات البطارية لضمان وصول التذكير العشوائي بدقة كل يوم."
    }

    fun openBatterySettings(context: Context) {
        val candidates = buildList {
            if (detectOem() == OemFamily.SAMSUNG) {
                add(
                    Intent().apply {
                        component = ComponentName(
                            "com.samsung.android.lool",
                            "com.samsung.android.sm.battery.ui.BatteryActivity"
                        )
                    }
                )
            }
            if (detectOem() == OemFamily.XIAOMI) {
                add(
                    Intent().apply {
                        component = ComponentName(
                            "com.miui.securitycenter",
                            "com.miui.permcenter.autostart.AutoStartManagementActivity"
                        )
                    }
                )
            }
            add(
                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
            )
            add(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
            )
        }

        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(intent)
                return
            } catch (_: Throwable) {
                // Try next fallback
            }
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.fromParts("package", context.packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(intent)
                return
            } catch (_: Throwable) {
            }
        }
        openBatterySettings(context)
    }

    fun openAppDetails(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
