package com.example.cookbook.ui.recipe;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbook.R;

/**
 * [A] RecipeDetailActivity
 */
public class RecipeDetailActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID = "recipe_id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);
        // TODO(A): cài đặt
    }
}
