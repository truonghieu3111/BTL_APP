package com.example.cookbook.model;

import android.content.ContentValues;
import android.database.Cursor;

/** [S] Một bước nấu của công thức (bảng Step). */
public class Step {

    public static final String COL_ID = "id";
    public static final String COL_RECIPE_ID = "recipe_id";
    public static final String COL_STEP_ORDER = "step_order";
    public static final String COL_CONTENT = "content";
    public static final String COL_TIMER_MINUTES = "timer_minutes";

    private long id;
    private long recipeId;
    private int stepOrder;
    private String content;
    private int timerMinutes;   // 0 = không hẹn giờ

    public Step() {
    }

    public Step(String content, int timerMinutes) {
        this.content = content;
        this.timerMinutes = timerMinutes;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getRecipeId() { return recipeId; }
    public void setRecipeId(long recipeId) { this.recipeId = recipeId; }
    public int getStepOrder() { return stepOrder; }
    public void setStepOrder(int stepOrder) { this.stepOrder = stepOrder; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public int getTimerMinutes() { return timerMinutes; }
    public void setTimerMinutes(int timerMinutes) { this.timerMinutes = timerMinutes; }

    public ContentValues toContentValues() {
        ContentValues cv = new ContentValues();
        cv.put(COL_RECIPE_ID, recipeId);
        cv.put(COL_STEP_ORDER, stepOrder);
        cv.put(COL_CONTENT, content);
        cv.put(COL_TIMER_MINUTES, timerMinutes);
        return cv;
    }

    public static Step fromCursor(Cursor c) {
        Step s = new Step();
        s.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        s.recipeId = c.getLong(c.getColumnIndexOrThrow(COL_RECIPE_ID));
        s.stepOrder = c.getInt(c.getColumnIndexOrThrow(COL_STEP_ORDER));
        s.content = c.getString(c.getColumnIndexOrThrow(COL_CONTENT));
        s.timerMinutes = c.getInt(c.getColumnIndexOrThrow(COL_TIMER_MINUTES));
        return s;
    }
}