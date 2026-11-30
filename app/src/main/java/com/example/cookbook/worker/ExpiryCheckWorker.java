package com.example.cookbook.worker;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/**
 * [B] WorkManager kiểm tra hạn sử dụng nguyên liệu hằng ngày.
 * Cần dependency androidx.work:work-runtime trong app/build.gradle.
 */
public class ExpiryCheckWorker extends Worker {

    public ExpiryCheckWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        // TODO(B): truy vấn Pantry sắp hết hạn và gửi Notification
        return Result.success();
    }
}
