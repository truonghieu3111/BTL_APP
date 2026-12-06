package com.example.cookbook.utils;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** [A] Xử lý chữ tiếng Việt cho tìm kiếm không phân biệt dấu và hoa thường. */
public final class VietnameseUtils {

    /** Các ký tự dấu đứng riêng (sắc, huyền, hỏi, ngã, nặng, mũ, móc...) sau khi tách dấu ra. */
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern SPACES = Pattern.compile("\\s+");

    private VietnameseUtils() {
    }

    /**
     * Đưa chuỗi về dạng so sánh được: "Phở gà" -> "pho ga", "ĐỒ UỐNG" -> "do uong".
     * Chữ đ/Đ không tách dấu được nên phải đổi riêng thành d.
     */
    public static String normalizeForSearch(String text) {
        if (text == null) {
            return "";
        }
        String lower = text.trim().toLowerCase(Locale.ROOT);
        String decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD);
        String noMarks = COMBINING_MARKS.matcher(decomposed).replaceAll("").replace('đ', 'd');
        return SPACES.matcher(noMarks).replaceAll(" ");
    }
}