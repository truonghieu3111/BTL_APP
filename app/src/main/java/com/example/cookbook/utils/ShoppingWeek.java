package com.example.cookbook.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * [A] Nhớ danh sách đi chợ hiện tại được tạo cho TUẦN nào (ngày Thứ 2 của tuần đó),
 * để màn Đi chợ ghi đúng "Danh sách tuần dd/MM – dd/MM" và biết tạo lại cho đúng tuần.
 * Chưa có ghi nhớ thì dùng tuần hiện tại.
 */
public final class ShoppingWeek {

    private static final String PREFS = "shopping_week";
    private static final String KEY_START = "start";

    private ShoppingWeek() {
    }

    /** Ghi nhớ tuần của danh sách đi chợ. Gọi ngay sau khi gọi ShoppingDAO.generateForWeek. */
    public static void save(Context context, LocalDate mondayOfWeek) {
        prefs(context).edit().putString(KEY_START, mondayOfWeek.toString()).apply();
    }

    /** Thứ 2 của tuần đang hiển thị trong danh sách đi chợ. */
    public static LocalDate getStart(Context context) {
        String saved = prefs(context).getString(KEY_START, null);
        if (saved != null) {
            try {
                return LocalDate.parse(saved);      // dạng yyyy-MM-dd
            } catch (DateTimeParseException ignored) {
                // dữ liệu hỏng thì dùng tuần hiện tại
            }
        }
        return currentWeekStart();
    }

    /** Thứ 2 của tuần chứa hôm nay. */
    public static LocalDate currentWeekStart() {
        return LocalDate.now().with(DayOfWeek.MONDAY);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}