package com.example.cookbook.ui.meal;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cookbook.R;

/**
 * [B] PickRecipeActivity
 */
public class PickRecipeActivity extends AppCompatActivity {
    public static final String EXTRA_DATE = "date";            // yyyy-MM-dd
    public static final String EXTRA_MEAL_TYPE = "meal_type";  // breakfast | lunch | dinner

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meal_pick_recipe);
        // TODO(B): cài đặt
    }
}
