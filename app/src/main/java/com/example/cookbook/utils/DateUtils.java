package com.example.cookbook.utils;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * [S] Xử lý ngày tháng dùng chung. Ngày luôn lưu trong CSDL dạng "yyyy-MM-dd".
 * Tuần tính từ Thứ 2 đến Chủ nhật (khớp màn hình Thực đơn tuần: T2 ... CN).
 */
public final class DateUtils {

    private static final DateTimeFormatter DB_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DAY_MONTH = DateTimeFormatter.ofPattern("dd/MM");

    private DateUtils() {
    }

    // ------------------------------------------------------------ Lưu / đọc CSDL

    /** LocalDate -> "2026-12-10". */
    public static String toDb(LocalDate date) {
        return date.format(DB_FORMAT);
    }

    /** "2026-12-10" -> LocalDate. */
    public static LocalDate fromDb(String text) {
        return LocalDate.parse(text, DB_FORMAT);
    }

    public static String todayDb() {
        return toDb(LocalDate.now());
    }

    // ------------------------------------------------------------ Hiển thị

    /** Ví dụ "Thứ 4, 02/12" (Chủ nhật thì "Chủ nhật, 06/12"), đúng như tiêu đề trong thiết kế. */
    public static String formatFull(LocalDate date) {
        return weekdayName(date.getDayOfWeek()) + ", " + date.format(DAY_MONTH);
    }

    /** Ví dụ "T2", "T3", ... "CN" cho thanh chọn ngày trong tuần. */
    public static String weekdayShort(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SUNDAY ? "CN" : "T" + (day.getValue() + 1);
    }

    private static String weekdayName(DayOfWeek day) {
        return day == DayOfWeek.SUNDAY ? "Chủ nhật" : "Thứ " + (day.getValue() + 1);
    }

    // ------------------------------------------------------------ Tuần

    /** Thứ 2 của tuần chứa ngày này. */
    public static LocalDate startOfWeek(LocalDate date) {
        return date.with(DayOfWeek.MONDAY);
    }

    /** Chủ nhật của tuần chứa ngày này. */
    public static LocalDate endOfWeek(LocalDate date) {
        return startOfWeek(date).plusDays(6);
    }

    // ------------------------------------------------------------ Hộp chọn ngày (MaterialDatePicker)

    /** MaterialDatePicker làm việc với mili giây của 0 giờ UTC, nên phải đổi qua lại bằng UTC. */
    public static long toPickerMillis(LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    public static LocalDate fromPickerMillis(long millis) {
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate();
    }
}