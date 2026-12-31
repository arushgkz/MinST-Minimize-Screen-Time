package com.inc.minst1;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;

/**
 * Helper for Xiaomi / Redmi / POCO devices running MIUI or HyperOS (e.g., Redmi K50i).
 * Provides safe detection and direct intents to MIUI/HyperOS background & overlay settings.
 */
public final class MiuiHelper {
    private static final String TAG = "MiuiHelper";

    private MiuiHelper() {}

    /**
     * Returns true if running on a Xiaomi, Redmi, or POCO device.
     */
    public static boolean isXiaomiDevice() {
        String manufacturer = Build.MANUFACTURER != null ? Build.MANUFACTURER : "";
        String brand = Build.BRAND != null ? Build.BRAND : "";
        return "xiaomi".equalsIgnoreCase(manufacturer)
                || "redmi".equalsIgnoreCase(manufacturer)
                || "poco".equalsIgnoreCase(manufacturer)
                || "xiaomi".equalsIgnoreCase(brand)
                || "redmi".equalsIgnoreCase(brand)
                || "poco".equalsIgnoreCase(brand);
    }

    /**
     * Opens MIUI/HyperOS Autostart management screen, falling back to app details settings.
     */
    public static void openAutoStartSettings(Context context) {
        Intent[] intents = new Intent[]{
                new Intent().setComponent(new ComponentName(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.autostart.AutoStartManagementActivity")),
                new Intent("miui.intent.action.OP_AUTO_START").addCategory(Intent.CATEGORY_DEFAULT)
        };
        for (Intent intent : intents) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                return;
            } catch (Exception e) {
                Log.w(TAG, "Autostart intent failed: " + intent, e);
            }
        }
        openAppDetailsSettings(context);
    }

    /**
     * Opens MIUI/HyperOS Other Permissions screen (needed for
     * "Display pop-up windows while running in the background").
     */
    public static void openMiuiOtherPermissions(Context context) {
        try {
            Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
            intent.setClassName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.permissions.PermissionsEditorActivity");
            intent.putExtra("extra_pkgname", context.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return;
        } catch (Exception e) {
            Log.w(TAG, "PermissionsEditorActivity intent failed", e);
        }

        try {
            Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
            intent.setClassName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.permissions.AppPermissionsEditorActivity");
            intent.putExtra("extra_pkgname", context.getPackageName());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return;
        } catch (Exception e) {
            Log.w(TAG, "AppPermissionsEditorActivity intent failed", e);
        }

        openAppDetailsSettings(context);
    }

    /**
     * Opens MIUI/HyperOS app battery saver settings ("No restrictions"),
     * falling back to standard Android app details settings.
     */
    public static void openBatterySaverSettings(Context context) {
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName(
                    "com.miui.powerkeeper",
                    "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"));
            intent.putExtra("package_name", context.getPackageName());
            intent.putExtra("package_label", context.getString(R.string.app_name));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return;
        } catch (Exception e) {
            Log.w(TAG, "MIUI HiddenAppsConfigActivity intent failed", e);
        }
        openAppDetailsSettings(context);
    }

    /**
     * Safe fallback to the standard Android App Info page.
     */
    public static void openAppDetailsSettings(Context context) {
        try {
            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            intent.setData(Uri.parse("package:" + context.getPackageName()));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.w(TAG, "App details settings intent failed, falling back to app list", e);
            Intent fallback = new Intent(Settings.ACTION_APPLICATION_SETTINGS);
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(fallback);
        }
    }
}
