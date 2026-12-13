package com.example.cookbook.utils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** [A] Quy đổi số lượng nguyên liệu theo khẩu phần và định dạng số. */
public final class ServingConverter {

    private ServingConverter() {
    }

    /**
     * Lượng nguyên liệu khi đổi khẩu phần.
     * Ví dụ: công thức cho 2 người cần 4 quả trứng, nấu cho 3 người thì cần 4 x 3 / 2 = 6 quả.
     */
    public static double scale(double quantity, int baseServings, int targetServings) {
        if (baseServings <= 0) {
            return quantity;
        }
        return quantity * targetServings / baseServings;
    }

    /** Hiển thị theo kiểu Việt Nam: 6 -> "6", 0.4 -> "0,4", 1500 -> "1.500". Tối đa 2 chữ số thập phân. */
    public static String formatQuantity(double value) {
        DecimalFormat format = new DecimalFormat("#,##0.##",
                DecimalFormatSymbols.getInstance(Locale.forLanguageTag("vi-VN")));
        return format.format(value);
    }

    /**
     * Chuỗi để điền vào ô nhập khi sửa công thức: 4.0 -> "4", 0.2 -> "0.2", 1500 -> "1500".
     * Không dùng dấu phân cách hàng nghìn để đọc ngược lại không bị nhầm.
     */
    public static String toInputString(double value) {
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }
}