package com.example.cookbook.model;

import android.content.ContentValues;
import android.database.Cursor;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/** [S] Một nguyên liệu đang có trong tủ lạnh (bảng Pantry). */
public class PantryItem {

    public static final String COL_ID = "id";
    public static final String COL_INGREDIENT_ID = "ingredient_id";
    public static final String COL_QUANTITY = "quantity";
    public static final String COL_UNIT = "unit";
    public static final String COL_EXPIRY_DATE = "expiry_date";
    public static final String COL_INGREDIENT_NAME = "ingredient_name"; // từ JOIN, không nằm trong bảng

    /** Trạng thái hạn dùng để tô màu. */
    public static final int STATUS_GREEN = 0;   // còn hạn dài hoặc không có hạn
    public static final int STATUS_YELLOW = 1;  // còn từ 0 đến 3 ngày
    public static final int STATUS_RED = 2;     // đã hết hạn

    private long id;
    private long ingredientId;
    private String ingredientName;
    private double quantity;
    private String unit;
    private String expiryDate;  // yyyy-MM-dd, có thể null

    public PantryItem() {
    }

    public PantryItem(String ingredientName, double quantity, String unit, String expiryDate) {
        this.ingredientName = ingredientName;
        this.quantity = quantity;
        this.unit = unit;
        this.expiryDate = expiryDate;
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
    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    /** Số ngày còn lại đến hạn (âm = đã quá hạn). Trả về null nếu không có hạn hoặc ngày sai định dạng. */
    public Long getDaysLeft() {
        if (expiryDate == null || expiryDate.isEmpty()) {
            return null;
        }
        try {
            return ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(expiryDate));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public int getStatus() {
        Long days = getDaysLeft();
        if (days == null) return STATUS_GREEN;
        if (days < 0) return STATUS_RED;
        if (days <= 3) return STATUS_YELLOW;
        return STATUS_GREEN;
    }

    public ContentValues toContentValues() {
        ContentValues cv = new ContentValues();
        cv.put(COL_INGREDIENT_ID, ingredientId);
        cv.put(COL_QUANTITY, quantity);
        cv.put(COL_UNIT, unit);
        if (expiryDate == null || expiryDate.isEmpty()) {
            cv.putNull(COL_EXPIRY_DATE);
        } else {
            cv.put(COL_EXPIRY_DATE, expiryDate);
        }
        return cv;
    }

    public static PantryItem fromCursor(Cursor c) {
        PantryItem p = new PantryItem();
        p.id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
        p.ingredientId = c.getLong(c.getColumnIndexOrThrow(COL_INGREDIENT_ID));
        p.quantity = c.getDouble(c.getColumnIndexOrThrow(COL_QUANTITY));
        p.unit = c.getString(c.getColumnIndexOrThrow(COL_UNIT));
        p.expiryDate = c.getString(c.getColumnIndexOrThrow(COL_EXPIRY_DATE));
        int nameIdx = c.getColumnIndex(COL_INGREDIENT_NAME);
        if (nameIdx >= 0) {
            p.ingredientName = c.getString(nameIdx);
        }
        return p;
    }
}