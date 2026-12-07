package com.example.cookbook.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.model.Ingredient;
import com.example.cookbook.model.RecipeIngredient;

import java.util.ArrayList;
import java.util.List;

/** [A] Truy cập bảng Ingredient và nguyên liệu của từng công thức. */
public class IngredientDAO {

    private final DatabaseHelper helper;

    public IngredientDAO(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Nguyên liệu của một công thức, kèm tên (JOIN với Ingredient). */
    public List<RecipeIngredient> getByRecipe(long recipeId) {
        String sql = "SELECT ri.*, i.name AS ingredient_name FROM " + DatabaseHelper.T_RECIPE_INGREDIENT + " ri "
                + "JOIN " + DatabaseHelper.T_INGREDIENT + " i ON i.id = ri.ingredient_id "
                + "WHERE ri.recipe_id = ? ORDER BY ri.id";
        List<RecipeIngredient> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(recipeId)})) {
            while (c.moveToNext()) {
                result.add(RecipeIngredient.fromCursor(c));
            }
        }
        return result;
    }

    /** Gợi ý tên nguyên liệu cho AutoCompleteTextView (tối đa 10 kết quả). */
    public List<Ingredient> searchByName(String keyword) {
        String sql = "SELECT * FROM " + DatabaseHelper.T_INGREDIENT
                + " WHERE name LIKE ? ORDER BY name LIMIT 10";
        List<Ingredient> result = new ArrayList<>();
        String key = keyword == null ? "" : keyword.trim();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{"%" + key + "%"})) {
            while (c.moveToNext()) {
                result.add(Ingredient.fromCursor(c));
            }
        }
        return result;
    }

    public List<Ingredient> getAll() {
        List<Ingredient> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseHelper.T_INGREDIENT + " ORDER BY name", null)) {
            while (c.moveToNext()) {
                result.add(Ingredient.fromCursor(c));
            }
        }
        return result;
    }

    /** Chuẩn hóa tên: bỏ khoảng trắng thừa ở đầu, cuối và giữa. */
    public static String normalizeName(String raw) {
        return raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
    }

    /**
     * Tìm nguyên liệu theo tên (không phân biệt hoa thường), chưa có thì tạo mới.
     * Dùng chung cho cả A (lưu công thức) và B (thêm vào tủ lạnh).
     * Chạy trên db được truyền vào nên dùng được trong transaction.
     */
    public static long getOrCreate(SQLiteDatabase db, String rawName, String defaultUnit) {
        String name = normalizeName(rawName);
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Tên nguyên liệu không được để trống");
        }
        try (Cursor c = db.rawQuery("SELECT id FROM " + DatabaseHelper.T_INGREDIENT
                + " WHERE name = ? COLLATE NOCASE", new String[]{name})) {
            if (c.moveToFirst()) {
                return c.getLong(0);
            }
        }
        ContentValues cv = new ContentValues();
        cv.put(Ingredient.COL_NAME, name);
        cv.put(Ingredient.COL_DEFAULT_UNIT, defaultUnit);
        return db.insertOrThrow(DatabaseHelper.T_INGREDIENT, null, cv);
    }

    /**
     * Id các nguyên liệu đang có trong tủ lạnh: còn số lượng và chưa hết hạn.
     * Đọc thẳng bảng Pantry (do phần Tủ lạnh ghi), nên dùng được ngay mà không phụ thuộc code của phần đó.
     */
    public List<Long> getPantryIngredientIds() {
        String sql = "SELECT DISTINCT ingredient_id FROM " + DatabaseHelper.T_PANTRY
                + " WHERE quantity > 0"
                + " AND (expiry_date IS NULL OR expiry_date = '' OR expiry_date >= date('now'))";
        List<Long> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                result.add(c.getLong(0));
            }
        }
        return result;
    }
}