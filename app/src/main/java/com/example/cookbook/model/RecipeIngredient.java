package com.example.cookbook.model;

import android.content.ContentValues;
import android.database.Cursor;

/** [S] Nguyên liệu của một công thức (bảng RecipeIngredient, quan hệ nhiều-nhiều). */
public class RecipeIngredient {

    public static final String COL_ID = "id";
    public static final String COL_RECIPE_ID = "recipe_id";
    public static final String COL_INGREDIENT_ID = "ingredient_id";
    public static final String COL_QUANTITY = "quantity";
    public static final String COL_UNIT = "unit";

    private long id;
    private long recipeId;
    private long ingredientId;
    /** Lấy từ JOIN với Ingredient. Khi lưu, DAO dùng tên này để tìm hoặc tạo Ingredient. */
    private String ingredientName;
    private double quantity;
    private String unit;

    public RecipeIngredient() {
    }

    public RecipeIngredient(String ingredientName, double quantity, String unit) {
        this.ingredientName = ingredientName;
        this.quantity = quantity;
        this.unit = unit;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getRecipeId() { return recipeId; }
    public void setRecipeId(long recipeId) { this.recipeId = recipeId; }
    public long getIngredientId() { return ingredientId; }
    public void setIngredientId(long ingredientId) { this.ingredientId = ingredientId; }
    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public ContentValues toContentValues() {
        ContentValues cv = new ContentValues();
        cv.put(COL_RECIPE_ID, recipeId);
        cv.put(COL_INGREDIENT_ID, ingredientId);
        cv.put(COL_QUANTITY, quantity);
        cv.put(COL_UNIT, unit);
        return cv;
    }

    public static RecipeIngredient fromCursor(Cursor c) {
        RecipeIngredient ri = new RecipeIngredient();
        ri.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        ri.recipeId = c.getLong(c.getColumnIndexOrThrow(COL_RECIPE_ID));
        ri.ingredientId = c.getLong(c.getColumnIndexOrThrow(COL_INGREDIENT_ID));
        ri.quantity = c.getDouble(c.getColumnIndexOrThrow(COL_QUANTITY));
        ri.unit = c.getString(c.getColumnIndexOrThrow(COL_UNIT));
        int nameIdx = c.getColumnIndex("ingredient_name");
        if (nameIdx >= 0) {
            ri.ingredientName = c.getString(nameIdx);
        }
        return ri;
    }
}