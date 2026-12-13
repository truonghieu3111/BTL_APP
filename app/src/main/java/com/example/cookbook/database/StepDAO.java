package com.example.cookbook.database;

import android.content.Context;
import android.database.Cursor;

import com.example.cookbook.model.Step;

import java.util.ArrayList;
import java.util.List;

/** [A] Truy cập bảng Step. Việc ghi các bước đi cùng RecipeDAO (transaction). */
public class StepDAO {

    private final DatabaseHelper helper;

    public StepDAO(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Các bước của một công thức, theo thứ tự. */
    public List<Step> getByRecipe(long recipeId) {
        String sql = "SELECT * FROM " + DatabaseHelper.T_STEP
                + " WHERE recipe_id = ? ORDER BY step_order";
        List<Step> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(recipeId)})) {
            while (c.moveToNext()) {
                result.add(Step.fromCursor(c));
            }
        }
        return result;
    }
}