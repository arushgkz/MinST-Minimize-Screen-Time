package com.inc.minst1;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import androidx.core.content.ContextCompat;

public class BootCompletedReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (context != null && intent != null && Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            if (!isServiceRunning(context, TrackingService.class)) {
                try {
                    Intent serviceIntent = new Intent(context, TrackingService.class);
                    ContextCompat.startForegroundService(context, serviceIntent);
                    Log.d("BootCompletedReceiver", "TrackingService started after Boot Complete.");
                } catch (Exception e) {
                    Log.e("BootCompletedReceiver", "Unable to start TrackingService on boot (OS restriction).", e);
                }
            } else {
                Log.d("BootCompletedReceiver", "Service already running, skipping start.");
            }
        }
    }

    public static boolean isServiceRunning(Context context, Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager == null) return false;
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }
}