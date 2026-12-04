package com.example.cookbook.ui.recipe;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbook.R;

/**
 * [A] RecipeEditActivity
 */
public class RecipeEditActivity extends AppCompatActivity {
    public static final String EXTRA_RECIPE_ID = "recipe_id";   // không có = thêm mới, có = sửa

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_edit);
        // TODO(A): cài đặt
    }
}
