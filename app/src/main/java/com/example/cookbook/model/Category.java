package com.example.cookbook.model;

import android.content.ContentValues;
import android.database.Cursor;

/** [S] Danh mục món ăn (bảng Category). */
public class Category {

    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";

    private long id;
    private String name;
    /** Chỉ dùng để hiển thị (số công thức trong danh mục), không lưu vào DB. */
    private int recipeCount;

    public Category() {
    }

    public Category(String name) {
        this.name = name;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getRecipeCount() { return recipeCount; }
    public void setRecipeCount(int recipeCount) { this.recipeCount = recipeCount; }

    public ContentValues toContentValues() {
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        return cv;
    }

    public static Category fromCursor(Cursor c) {
        Category category = new Category();
        category.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        category.name = c.getString(c.getColumnIndexOrThrow(COL_NAME));
        int countIdx = c.getColumnIndex("recipe_count");
        if (countIdx >= 0) {
            category.recipeCount = c.getInt(countIdx);
        }
        return category;
    }
}