package com.example.cookbook.model;

import android.content.ContentValues;
import android.database.Cursor;

/** [S] Một món được xếp vào một bữa của một ngày (bảng MealPlan). */
public class MealPlan {

    public static final String COL_ID = "id";
    public static final String COL_RECIPE_ID = "recipe_id";
    public static final String COL_DATE = "date";
    public static final String COL_MEAL_TYPE = "meal_type";
    public static final String COL_SERVINGS = "servings";
    public static final String COL_RECIPE_NAME = "recipe_name";   // từ JOIN
    public static final String COL_IMAGE_PATH = "image_path";     // từ JOIN

    /** Giá trị lưu trong cột meal_type. */
    public static final String TYPE_BREAKFAST = "breakfast";
    public static final String TYPE_LUNCH = "lunch";
    public static final String TYPE_DINNER = "dinner";

    private long id;
    private long recipeId;
    private String date;        // yyyy-MM-dd
    private String mealType;    // breakfast | lunch | dinner
    private int servings;
    private String recipeName;
    private String imagePath;

    public MealPlan() {
    }

    public MealPlan(long recipeId, String date, String mealType, int servings) {
        this.recipeId = recipeId;
        this.date = date;
        this.mealType = mealType;
        this.servings = servings;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getRecipeId() { return recipeId; }
    public void setRecipeId(long recipeId) { this.recipeId = recipeId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getMealType() { return mealType; }
    public void setMealType(String mealType) { this.mealType = mealType; }
    public int getServings() { return servings; }
    public void setServings(int servings) { this.servings = servings; }
    public String getRecipeName() { return recipeName; }
    public String getImagePath() { return imagePath; }

    public ContentValues toContentValues() {
        ContentValues cv = new ContentValues();
        cv.put(COL_RECIPE_ID, recipeId);
        cv.put(COL_DATE, date);
        cv.put(COL_MEAL_TYPE, mealType);
        cv.put(COL_SERVINGS, servings);
        return cv;
    }

    public static MealPlan fromCursor(Cursor c) {
        MealPlan m = new MealPlan();
        m.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        m.recipeId = c.getLong(c.getColumnIndexOrThrow(COL_RECIPE_ID));
        m.date = c.getString(c.getColumnIndexOrThrow(COL_DATE));
        m.mealType = c.getString(c.getColumnIndexOrThrow(COL_MEAL_TYPE));
        m.servings = c.getInt(c.getColumnIndexOrThrow(COL_SERVINGS));
        int nameIdx = c.getColumnIndex(COL_RECIPE_NAME);
        if (nameIdx >= 0) m.recipeName = c.getString(nameIdx);
        int imgIdx = c.getColumnIndex(COL_IMAGE_PATH);
        if (imgIdx >= 0) m.imagePath = c.getString(imgIdx);
        return m;

    }
}