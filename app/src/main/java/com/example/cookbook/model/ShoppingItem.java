package com.example.cookbook.model;

import android.content.ContentValues;
import android.database.Cursor;

/** [S] Một dòng trong danh sách đi chợ (bảng ShoppingItem). */
public class ShoppingItem {

    public static final String COL_ID = "id";
    public static final String COL_INGREDIENT_ID = "ingredient_id";
    public static final String COL_QUANTITY = "quantity";
    public static final String COL_UNIT = "unit";
    public static final String COL_IS_BOUGHT = "is_bought";
    public static final String COL_INGREDIENT_NAME = "ingredient_name"; // từ JOIN

    private long id;
    private long ingredientId;
    private String ingredientName;
    private double quantity;
    private String unit;
    private boolean bought;

    public ShoppingItem() {
    }

    public ShoppingItem(long ingredientId, double quantity, String unit) {
        this.ingredientId = ingredientId;
        this.quantity = quantity;
        this.unit = unit;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getIngredientId() { return ingredientId; }
    public void setIngredientId(long ingredientId) { this.ingredientId = ingredientId; }
    public String getIngredientName() { return ingredientName; }
    public void setIngredientName(String ingredientName) { this.ingredientName = ingredientName; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public boolean isBought() { return bought; }
    public void setBought(boolean bought) { this.bought = bought; }

    public ContentValues toContentValues() {
        ContentValues cv = new ContentValues();
        cv.put(COL_INGREDIENT_ID, ingredientId);
        cv.put(COL_QUANTITY, quantity);
        cv.put(COL_UNIT, unit);
        cv.put(COL_IS_BOUGHT, bought ? 1 : 0);
        return cv;
    }

    public static ShoppingItem fromCursor(Cursor c) {
        ShoppingItem s = new ShoppingItem();
        s.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        s.ingredientId = c.getLong(c.getColumnIndexOrThrow(COL_INGREDIENT_ID));
        s.quantity = c.getDouble(c.getColumnIndexOrThrow(COL_QUANTITY));
        s.unit = c.getString(c.getColumnIndexOrThrow(COL_UNIT));
        s.bought = c.getInt(c.getColumnIndexOrThrow(COL_IS_BOUGHT)) == 1;
        int nameIdx = c.getColumnIndex(COL_INGREDIENT_NAME);
        if (nameIdx >= 0) {
            s.ingredientName = c.getString(nameIdx);
        }
        return s;
    }
}