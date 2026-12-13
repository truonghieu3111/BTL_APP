package com.example.cookbook.model;

import android.content.ContentValues;
import android.database.Cursor;

/** [S] Nguyên liệu dùng chung (bảng Ingredient). */
public class Ingredient {

    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DEFAULT_UNIT = "default_unit";

    private long id;
    private String name;
    private String defaultUnit;

    public Ingredient() {
    }

    public Ingredient(String name, String defaultUnit) {
        this.name = name;
        this.defaultUnit = defaultUnit;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDefaultUnit() { return defaultUnit; }
    public void setDefaultUnit(String defaultUnit) { this.defaultUnit = defaultUnit; }

    public ContentValues toContentValues() {
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_DEFAULT_UNIT, defaultUnit);
        return cv;
    }

    public static Ingredient fromCursor(Cursor c) {
        Ingredient i = new Ingredient();
        i.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        i.name = c.getString(c.getColumnIndexOrThrow(COL_NAME));
        i.defaultUnit = c.getString(c.getColumnIndexOrThrow(COL_DEFAULT_UNIT));
        return i;
    }
}