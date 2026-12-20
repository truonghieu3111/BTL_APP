package com.example.cookbook.utils;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.example.cookbook.R;
import com.example.cookbook.ui.MainActivity;
import com.example.cookbook.worker.ExpiryCheckWorker;

import java.util.concurrent.TimeUnit;

/**
 * [S] Hỗ trợ thông báo nhắc hạn sử dụng nguyên liệu (B-14) và lưu cấu hình bật/tắt (B-16).
 * Dùng kênh thông báo riêng "expiry_check", không đụng kênh "cook_timer" của CookTimerNotifier.
 */
public final class NotificationHelper {

    public static final String CHANNEL_EXPIRY_ID = "expiry_check";
    public static final String WORK_EXPIRY_CHECK = "expiry_check";
    public static final String EXTRA_OPEN_PANTRY = "open_pantry";

    private static final int NOTIFICATION_EXPIRY_ID = 2001;
    private static final String PREFS_SETTINGS = "cookbook_settings";
    private static final String KEY_EXPIRY_NOTIF_ENABLED = "expiry_notifications_enabled";

    private NotificationHelper() {
    }

    public static boolean isExpiryNotifEnabled(Context context) {
        return prefs(context).getBoolean(KEY_EXPIRY_NOTIF_ENABLED, true);
    }

    public static void setExpiryNotifEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_EXPIRY_NOTIF_ENABLED, enabled).apply();
        if (enabled) {
            scheduleExpiryCheck(context);
        } else {
            cancelExpiryCheck(context);
        }
    }

    /** Lập lịch chạy ExpiryCheckWorker mỗi ngày một lần (KEEP để không đặt trùng). */
    public static void scheduleExpiryCheck(Context context) {
        PeriodicWorkRequest request = new PeriodicWorkRequest.Builder(
                ExpiryCheckWorker.class, 1, TimeUnit.DAYS)
                .build();
        WorkManager.getInstance(context.getApplicationContext())
                .enqueueUniquePeriodicWork(WORK_EXPIRY_CHECK, ExistingPeriodicWorkPolicy.KEEP, request);
    }

    public static void cancelExpiryCheck(Context context) {
        WorkManager.getInstance(context.getApplicationContext())
                .cancelUniqueWork(WORK_EXPIRY_CHECK);
    }

    /** Hiện thông báo các nguyên liệu sắp hết hạn / đã quá hạn; chạm vào mở tab Tủ lạnh. */
    @SuppressLint("MissingPermission") // đã kiểm tra areNotificationsEnabled() ngay bên dưới
    public static void showExpiryNotification(Context context, int count, String summary, boolean hasMore) {
        NotificationManagerCompat manager = NotificationManagerCompat.from(context);
        if (!manager.areNotificationsEnabled()) {
            return;
        }
        createExpiryChannel(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra(EXTRA_OPEN_PANTRY, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                NOTIFICATION_EXPIRY_ID,
                intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        String body = context.getString(
                hasMore ? R.string.pantry_notif_body_more : R.string.pantry_notif_body,
                count, summary);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_EXPIRY_ID)
                .setSmallIcon(R.drawable.ic_pantry)
                .setContentTitle(context.getString(R.string.pantry_notif_title))
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        manager.notify(NOTIFICATION_EXPIRY_ID, builder.build());
    }

    private static void createExpiryChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_EXPIRY_ID,
                context.getString(R.string.pantry_notif_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.pantry_notif_channel_desc));
        NotificationManager system = context.getSystemService(NotificationManager.class);
        if (system != null) {
            system.createNotificationChannel(channel);
        }
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_SETTINGS, Context.MODE_PRIVATE);
    }
}
