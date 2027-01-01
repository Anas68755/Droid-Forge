package com.droidforge;

import android.app.*;
import android.content.Intent;
import android.os.*;

/** Shows a notification while a job runs, so Android is less likely to stop it. */
public class BuildService extends Service {
    @Override public void onCreate() {
        super.onCreate();
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager.class).createNotificationChannel(
                    new NotificationChannel("build", "Build", NotificationManager.IMPORTANCE_LOW));
            b = new Notification.Builder(this, "build");
        } else {
            b = new Notification.Builder(this);
        }
        startForeground(1, b.setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("DroidForge").setContentText("Working… / جارٍ العمل")
                .setContentIntent(PendingIntent.getActivity(this, 0,
                        new Intent(this, MainActivity.class)
                                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                        Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0))
                .build());
    }

    @Override public int onStartCommand(Intent i, int flags, int id) { return START_NOT_STICKY; }

    @Override public IBinder onBind(Intent i) { return null; }
}
