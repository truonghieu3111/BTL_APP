package com.example.cookbook.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.model.ShoppingItem;

import java.util.ArrayList;
import java.util.List;

/**
 * [B] Logic đi chợ: gộp nhu cầu theo thực đơn, trừ tồn kho trong tủ lạnh,
 * đánh dấu "đã mua" thì cộng vào tủ. A dùng getAll() và markBought() cho giao diện.
 */
public class ShoppingDAO {

    private final DatabaseHelper helper;

    public ShoppingDAO(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    // ---------------------------------------------------------------- Đọc

    /** Danh sách đi chợ: món chưa mua lên trước, sắp theo tên. */
    public List<ShoppingItem> getAll() {
        String sql = "SELECT s.*, i.name AS ingredient_name FROM " + DatabaseHelper.T_SHOPPING + " s "
                + "JOIN " + DatabaseHelper.T_INGREDIENT + " i ON i.id = s.ingredient_id "
                + "ORDER BY s.is_bought ASC, i.name ASC";
        List<ShoppingItem> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                result.add(ShoppingItem.fromCursor(c));
            }
        }
        return result;
    }

    /** Số mục còn phải mua (chưa đánh dấu đã mua). */
    public int countUnbought() {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.T_SHOPPING + " WHERE is_bought = 0", null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // ---------------------------------------------------------------- Tạo danh sách

    /**
     * Tạo danh sách đi chợ cho khoảng ngày [startDate, endDate] (yyyy-MM-dd):
     *  nhu cầu = tổng nguyên liệu của mọi món trong thực đơn, nhân tỉ lệ số người ăn / khẩu phần gốc;
     *  cần mua = nhu cầu - tồn kho còn dùng được trong tủ lạnh. Chỉ ghi những dòng còn thiếu.
     * Chỉ cộng/trừ khi CÙNG đơn vị; khác đơn vị (kg và g) thành dòng riêng.
     * Các dòng chưa mua của lần tạo trước bị xóa và tính lại; dòng đã mua được giữ nguyên.
     */
    public void generateForWeek(String startDate, String endDate) {
        // need: nhu cầu của thực đơn, gộp theo (nguyên liệu, đơn vị).
        //   SUM(số lượng gốc * số người ăn / khẩu phần gốc của món)
        // stock: tồn kho trong tủ, gộp theo (nguyên liệu, đơn vị). Bỏ qua đồ đã quá hạn vì không dùng được.
        // missing = nhu cầu - tồn kho; LEFT JOIN để nguyên liệu không có trong tủ được tính tồn = 0.
        String sql = "SELECT need.ingredient_id, need.unit, "
                + "need.total - IFNULL(stock.quantity, 0) AS missing "
                + "FROM ("
                + "  SELECT ri.ingredient_id, ri.unit, "
                + "         SUM(ri.quantity * mp.servings * 1.0 / MAX(r.servings, 1)) AS total "
                + "  FROM " + DatabaseHelper.T_MEAL_PLAN + " mp "
                + "  JOIN " + DatabaseHelper.T_RECIPE + " r ON r.id = mp.recipe_id "
                + "  JOIN " + DatabaseHelper.T_RECIPE_INGREDIENT + " ri ON ri.recipe_id = r.id "
                + "  WHERE mp.date BETWEEN ? AND ? "
                + "  GROUP BY ri.ingredient_id, TRIM(IFNULL(ri.unit, ''))"
                + ") need "
                + "LEFT JOIN ("
                + "  SELECT ingredient_id, TRIM(IFNULL(unit, '')) AS unit, SUM(quantity) AS quantity "
                + "  FROM " + DatabaseHelper.T_PANTRY + " "
                + "  WHERE expiry_date IS NULL OR expiry_date = '' "
                + "     OR expiry_date >= date('now', 'localtime') "
                + "  GROUP BY ingredient_id, TRIM(IFNULL(unit, ''))"
                + ") stock ON stock.ingredient_id = need.ingredient_id "
                + "        AND stock.unit = TRIM(IFNULL(need.unit, '')) "
                + "WHERE need.total - IFNULL(stock.quantity, 0) > 0.0001";

        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(DatabaseHelper.T_SHOPPING, "is_bought = 0", null);
            try (Cursor c = db.rawQuery(sql, new String[]{startDate, endDate})) {
                while (c.moveToNext()) {
                    double missing = Math.round(c.getDouble(2) * 100.0) / 100.0;  // tránh 0.30000000000000004
                    ShoppingItem item = new ShoppingItem(c.getLong(0), missing, c.getString(1));
                    db.insertOrThrow(DatabaseHelper.T_SHOPPING, null, item.toContentValues());
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // ---------------------------------------------------------------- Đã mua

    /**
     * Đánh dấu đã mua và cộng vào tủ lạnh, trong MỘT transaction để hai việc cùng thành công
     * hoặc cùng bị hủy (không để tình trạng "đã mua" mà tủ không tăng).
     * Gọi lần hai trên cùng một mục thì bỏ qua, không cộng trùng.
     * Chưa có thao tác hoàn tác, nên giao diện nên khóa ô tích sau khi đã mua.
     */
    public void markBought(long shoppingItemId) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            long ingredientId;
            double quantity;
            String unit;
            try (Cursor c = db.rawQuery("SELECT ingredient_id, quantity, unit, is_bought FROM "
                    + DatabaseHelper.T_SHOPPING + " WHERE id = ?", new String[]{String.valueOf(shoppingItemId)})) {
                if (!c.moveToFirst() || c.getInt(3) == 1) {
                    return;   // không có mục này, hoặc đã mua rồi
                }
                ingredientId = c.getLong(0);
                quantity = c.getDouble(1);
                unit = c.getString(2);
            }

            android.content.ContentValues bought = new android.content.ContentValues();
            bought.put(ShoppingItem.COL_IS_BOUGHT, 1);
            db.update(DatabaseHelper.T_SHOPPING, bought, "id = ?", new String[]{String.valueOf(shoppingItemId)});

            // Đồ mới mua chưa có hạn: cộng vào dòng cùng nguyên liệu, cùng đơn vị và cũng chưa có hạn
            // (không cộng vào dòng đã có hạn để khỏi làm sai hạn của lô cũ). Chưa có dòng nào thì thêm mới.
            long pantryId = -1;
            double pantryQty = 0;
            String safeUnit = unit == null ? "" : unit.trim();
            try (Cursor c = db.rawQuery("SELECT id, quantity FROM " + DatabaseHelper.T_PANTRY
                            + " WHERE ingredient_id = ? AND TRIM(IFNULL(unit, '')) = ? "
                            + "AND (expiry_date IS NULL OR expiry_date = '') LIMIT 1",
                    new String[]{String.valueOf(ingredientId), safeUnit})) {
                if (c.moveToFirst()) {
                    pantryId = c.getLong(0);
                    pantryQty = c.getDouble(1);
                }
            }
            android.content.ContentValues cv = new android.content.ContentValues();
            if (pantryId > 0) {
                cv.put("quantity", pantryQty + quantity);
                db.update(DatabaseHelper.T_PANTRY, cv, "id = ?", new String[]{String.valueOf(pantryId)});
            } else {
                cv.put("ingredient_id", ingredientId);
                cv.put("quantity", quantity);
                cv.put("unit", safeUnit);
                db.insertOrThrow(DatabaseHelper.T_PANTRY, null, cv);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** Xóa các mục đã mua khỏi danh sách (dọn danh sách, không ảnh hưởng tủ lạnh). */
    public int deleteBought() {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_SHOPPING, "is_bought = 1", null);
    }
}