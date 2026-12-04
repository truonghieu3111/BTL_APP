package com.example.cookbook.utils;

import com.example.cookbook.R;

/**
 * [A] Hàm hỗ trợ về ảnh món ăn.
 * Hiện có: chọn ảnh tạm theo danh mục. Bước A-05 sẽ thêm việc chọn ảnh và copy vào bộ nhớ trong.
 */
public final class ImageUtils {

    /** Ảnh tạm theo danh mục để giống thiết kế: id 1 xanh lá, id 2 cam đào, id 3 be vàng, rồi lặp lại. */
    private static final int[] PLACEHOLDERS = {
            R.drawable.recipe_placeholder_b,
            R.drawable.recipe_placeholder,
            R.drawable.recipe_placeholder_c
    };

    /** Màu nền tương ứng với từng ảnh tạm (trùng màu nền trong file vector). */
    private static final int[] PLACEHOLDER_BG = {
            0xFFEBE3D3,
            0xFFE6E9D8,
            0xFFF2DCCB
    };

    private ImageUtils() {
    }

    public static int placeholderRes(long categoryId) {
        return PLACEHOLDERS[index(categoryId)];
    }

    public static int placeholderBgColor(long categoryId) {
        return PLACEHOLDER_BG[index(categoryId)];
    }

    private static int index(long categoryId) {
        return (int) (Math.abs(categoryId) % PLACEHOLDERS.length);
    }
}