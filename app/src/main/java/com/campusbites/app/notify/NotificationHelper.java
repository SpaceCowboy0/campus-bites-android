package com.campusbites.app.notify;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.work.Data;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.campusbites.app.MainActivity;
import com.campusbites.app.R;

import java.util.concurrent.TimeUnit;

public final class NotificationHelper {

    public static final String CHANNEL_ORDERS = "orders";
    public static final String CHANNEL_RESERVATIONS = "reservations";

    public static final int ORDER_BASE_ID = 1000;
    public static final int RESERVATION_BASE_ID = 500000;

    static final String KEY_CHANNEL = "channel";
    static final String KEY_ID = "id";
    static final String KEY_TITLE = "title";
    static final String KEY_TEXT = "text";
    static final String KEY_ORDER_ID = "order_id";

    private NotificationHelper() {
    }

    public static void createChannels(Context context) {
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null) {
            return;
        }
        NotificationChannel orders = new NotificationChannel(CHANNEL_ORDERS,
                context.getString(R.string.channel_orders), NotificationManager.IMPORTANCE_HIGH);
        orders.setDescription(context.getString(R.string.channel_orders_desc));
        NotificationChannel reservations = new NotificationChannel(CHANNEL_RESERVATIONS,
                context.getString(R.string.channel_reservations), NotificationManager.IMPORTANCE_HIGH);
        reservations.setDescription(context.getString(R.string.channel_reservations_desc));
        manager.createNotificationChannel(orders);
        manager.createNotificationChannel(reservations);
    }

    public static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    @SuppressLint("MissingPermission")
    public static void show(Context context, String channel, int id, String title, String text) {
        if (!canNotify(context)) {
            return;
        }
        Intent intent = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pending = PendingIntent.getActivity(context, id, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channel)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.primary))
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pending);
        NotificationManagerCompat.from(context).notify(id, builder.build());
    }

    public static void schedule(Context context, String tag, String channel, int id, String title,
                                String text, long delayMillis, long orderId) {
        Data data = new Data.Builder()
                .putString(KEY_CHANNEL, channel)
                .putInt(KEY_ID, id)
                .putString(KEY_TITLE, title)
                .putString(KEY_TEXT, text)
                .putLong(KEY_ORDER_ID, orderId)
                .build();
        OneTimeWorkRequest request = new OneTimeWorkRequest.Builder(ReminderWorker.class)
                .setInitialDelay(Math.max(0, delayMillis), TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag(tag)
                .build();
        WorkManager.getInstance(context).enqueueUniqueWork(tag, ExistingWorkPolicy.REPLACE, request);
    }

    public static void cancel(Context context, String tag, int id) {
        WorkManager.getInstance(context).cancelUniqueWork(tag);
        NotificationManagerCompat.from(context).cancel(id);
    }
}
