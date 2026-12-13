package com.example.cookbook.utils;

import android.content.Context;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

/** [A] Đưa con trỏ vào một ô nhập và mở bàn phím. */
public final class KeyboardUtils {

    private KeyboardUtils() {
    }

    public static void focusAndShow(View view) {
        view.requestFocus();
        InputMethodManager imm = (InputMethodManager)
                view.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        }
    }
}