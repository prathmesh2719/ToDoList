package com.example.todolist;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import androidx.core.app.NotificationCompat;

public class NotificationReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        // इंटेंटमधून टास्कचं टायटल मिळवा
        String title = intent.getStringExtra("task_title");
        if (title == null) {
            title = "You have a task pending!";
        }

        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "todo_reminders";

        // १. Notification Channel Setup (Android 8.0+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Task Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Reminders for your scheduled tasks");
            channel.enableLights(true);
            channel.setLightColor(Color.CYAN);
            channel.enableVibration(true);
            // Lock screen वर पूर्ण मेसेज दिसण्यासाठी
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);

            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        // २. नोटिफिकेशनवर क्लिक केल्यावर App ओपन होण्यासाठी
        Intent mainIntent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                mainIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // ३. Notification Builder
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // अलार्म आयकॉन
                .setContentTitle("Task Reminder 🔔")
                .setContentText(title)
                .setPriority(NotificationCompat.PRIORITY_MAX) // हाय प्रायोरिटी
                .setCategory(NotificationCompat.CATEGORY_ALARM) // अलार्म कॅटेगरी
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) // लॉक स्क्रीनवर दिसेल
                .setDefaults(NotificationCompat.DEFAULT_ALL) // Sound, Vibration, Lights
                .setContentIntent(pendingIntent) // क्लिक केल्यावर ॲप उघडेल
                .setAutoCancel(true); // क्लिक केल्यावर नोटिफिकेशन गायब होईल

        // ४. युनिक ID द्या जेणेकरून एकाच वेळी अनेक नोटिफिकेशन्स दिसू शकतील
        if (notificationManager != null) {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }
}
