package com.example.cookbook.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.example.cookbook.database.PantryDAO;
import com.example.cookbook.model.PantryItem;
import com.example.cookbook.utils.NotificationHelper;

import java.util.List;

/**
 * [B] WorkManager kiểm tra hạn sử dụng nguyên liệu hằng ngày.
 */
public class ExpiryCheckWorker extends Worker {

    private static final int MAX_NAMES_IN_BODY = 3;

    public ExpiryCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        if (!NotificationHelper.isExpiryNotifEnabled(context)) {
            return Result.success();
        }
        List<PantryItem> expiring = new PantryDAO(context).getExpiringSoon();
        if (expiring.isEmpty()) {
            return Result.success();
        }
        StringBuilder names = new StringBuilder();
        int limit = Math.min(expiring.size(), MAX_NAMES_IN_BODY);
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                names.append(", ");
            }
            names.append(expiring.get(i).getIngredientName());
        }
        NotificationHelper.showExpiryNotification(
                context, expiring.size(), names.toString(), expiring.size() > MAX_NAMES_IN_BODY);
        return Result.success();
    }
}
