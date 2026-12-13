package com.example.cookbook.utils;

import android.text.Editable;
import android.text.TextWatcher;

/** [A] TextWatcher rút gọn: chỉ cần viết onTextEdited(), thay vì 3 hàm gần như để trống. */
public abstract class SimpleTextWatcher implements TextWatcher {

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable s) {
        onTextEdited(s.toString());
    }

    /** Gọi sau mỗi lần nội dung ô nhập thay đổi. */
    public abstract void onTextEdited(String text);
}