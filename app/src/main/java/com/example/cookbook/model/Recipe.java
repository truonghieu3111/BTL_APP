package com.example.cookbook.model;

import android.content.ContentValues;
import android.database.Cursor;

/** [S] Công thức nấu ăn (bảng Recipe). */
public class Recipe {

    public static final int DIFFICULTY_EASY = 1;
    public static final int DIFFICULTY_MEDIUM = 2;
    public static final int DIFFICULTY_HARD = 3;

    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_IMAGE_PATH = "image_path";
    public static final String COL_COOK_TIME = "cook_time";
    public static final String COL_SERVINGS = "servings";
    public static final String COL_DIFFICULTY = "difficulty";
    public static final String COL_IS_FAVORITE = "is_favorite";
    public static final String COL_CATEGORY_ID = "category_id";
    public static final String COL_CREATED_AT = "created_at";

    private long id;
    private String name;
    private String description;
    private String imagePath;
    private int cookTime;           // phút
    private int servings = 1;
    private int difficulty = DIFFICULTY_EASY;
    private boolean favorite;
    private long categoryId;        // 0 = chưa phân loại
    private String createdAt;
    /** Lấy từ JOIN với Category, không lưu vào bảng Recipe. */
    private String categoryName;

    public Recipe() {
    }

    public Recipe(String name, String description, long categoryId, int cookTime,
                  int servings, int difficulty, boolean favorite) {
        this.name = name;
        this.description = description;
        this.categoryId = categoryId;
        this.cookTime = cookTime;
        this.servings = servings;
        this.difficulty = difficulty;
        this.favorite = favorite;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public int getCookTime() { return cookTime; }
    public void setCookTime(int cookTime) { this.cookTime = cookTime; }
    public int getServings() { return servings; }
    public void setServings(int servings) { this.servings = servings; }
    public int getDifficulty() { return difficulty; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }
    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }
    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    /** Không đưa id và created_at vào: id tự tăng, created_at có giá trị mặc định. */
    public ContentValues toContentValues() {
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_DESCRIPTION, description);
        cv.put(COL_IMAGE_PATH, imagePath);
        cv.put(COL_COOK_TIME, cookTime);
        cv.put(COL_SERVINGS, servings);
        cv.put(COL_DIFFICULTY, difficulty);
        cv.put(COL_IS_FAVORITE, favorite ? 1 : 0);
        if (categoryId > 0) {
            cv.put(COL_CATEGORY_ID, categoryId);
        } else {
            cv.putNull(COL_CATEGORY_ID);
        }
        return cv;
    }

    public static Recipe fromCursor(Cursor c) {
        Recipe r = new Recipe();
        r.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        r.name = c.getString(c.getColumnIndexOrThrow(COL_NAME));
        r.description = c.getString(c.getColumnIndexOrThrow(COL_DESCRIPTION));
        r.imagePath = c.getString(c.getColumnIndexOrThrow(COL_IMAGE_PATH));
        r.cookTime = c.getInt(c.getColumnIndexOrThrow(COL_COOK_TIME));
        r.servings = c.getInt(c.getColumnIndexOrThrow(COL_SERVINGS));
        r.difficulty = c.getInt(c.getColumnIndexOrThrow(COL_DIFFICULTY));
        r.favorite = c.getInt(c.getColumnIndexOrThrow(COL_IS_FAVORITE)) == 1;
        int catIdx = c.getColumnIndexOrThrow(COL_CATEGORY_ID);
        r.categoryId = c.isNull(catIdx) ? 0 : c.getLong(catIdx);
        r.createdAt = c.getString(c.getColumnIndexOrThrow(COL_CREATED_AT));
        int nameIdx = c.getColumnIndex("category_name");
        if (nameIdx >= 0 && !c.isNull(nameIdx)) {
            r.categoryName = c.getString(nameIdx);
        }
        return r;
    }
}