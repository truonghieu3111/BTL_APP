package com.example.cookbook.utils;

import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.cookbook.R;

/** [A] Thông báo "Hết giờ!" của tính năng hẹn giờ nấu. Kênh thông báo riêng, không dùng chung với nhắc hạn sử dụng. */
public final class CookTimerNotifier {

    public static final String CHANNEL_ID = "cook_timer";

    private CookTimerNotifier() {
    }

    /**
     * Hiện thông báo hết giờ của một bước nấu. Người dùng chưa cho phép thông báo thì bỏ qua, không báo lỗi.
     *
     * @param notificationId  mỗi bước một id riêng để các bước hết giờ không đè lên nhau
     * @param contentIntent   việc cần làm khi người dùng chạm vào thông báo (mở lại công thức)
     */
    @SuppressLint("MissingPermission")   // đã kiểm tra bằng areNotificationsEnabled() ngay bên dưới
    public static void notifyFinished(Context context, String recipeName, int stepOrder,
                                      int notificationId, PendingIntent contentIntent) {
        NotificationManagerCompat manager = NotificationManagerCompat.from(context);
        if (!manager.areNotificationsEnabled()) {
            return;
        }
        createChannel(context);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.recipe_ic_timer)
                .setContentTitle(context.getString(R.string.recipe_timer_finished_title))
                .setContentText(context.getString(R.string.recipe_timer_finished_text_format, stepOrder, recipeName))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);
        manager.notify(notificationId, builder.build());
    }

    /** Tạo kênh thông báo (gọi nhiều lần cũng không sao, Android bỏ qua nếu kênh đã có). */
    private static void createChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.recipe_timer_channel_name), NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(context.getString(R.string.recipe_timer_channel_desc));
        NotificationManager system = context.getSystemService(NotificationManager.class);
        if (system != null) {
            system.createNotificationChannel(channel);
        }
    }
}