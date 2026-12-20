package com.example.cookbook.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.model.PantryItem;

import java.util.ArrayList;
import java.util.List;

/** [B] Truy cập bảng Pantry (tủ lạnh). */
public class PantryDAO {

    private static final String SELECT_PANTRY =
            "SELECT p.*, i.name AS ingredient_name FROM " + DatabaseHelper.T_PANTRY + " p "
                    + "JOIN " + DatabaseHelper.T_INGREDIENT + " i ON i.id = p.ingredient_id ";

    private final DatabaseHelper helper;

    public PantryDAO(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /** Tất cả nguyên liệu trong tủ: sắp hết hạn lên trước, không có hạn xuống cuối. */
    public List<PantryItem> getAll() {
        return queryList(SELECT_PANTRY
                + "ORDER BY (p.expiry_date IS NULL), p.expiry_date ASC, i.name ASC", null);
    }

    /** Trả về null nếu không tìm thấy. */
    public PantryItem getById(long id) {
        List<PantryItem> list = queryList(SELECT_PANTRY + "WHERE p.id = ?",
                new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Nguyên liệu đã hết hạn hoặc sắp hết hạn trong 3 ngày tới (dùng cho thông báo).
     * 'localtime' để tính theo giờ máy, nếu không SQLite dùng giờ UTC và lệch ngày.
     */
    public List<PantryItem> getExpiringSoon() {
        return queryList(SELECT_PANTRY
                + "WHERE p.quantity > 0 AND p.expiry_date IS NOT NULL AND p.expiry_date != '' "
                + "AND p.expiry_date <= date('now', 'localtime', '+3 day') "
                + "ORDER BY p.expiry_date ASC", null);
    }

    /** Hợp đồng với A: id các nguyên liệu đang có trong tủ (còn số lượng và chưa hết hạn). */
    public List<Long> getAllIngredientIds() {
        String sql = "SELECT DISTINCT ingredient_id FROM " + DatabaseHelper.T_PANTRY
                + " WHERE quantity > 0"
                + " AND (expiry_date IS NULL OR expiry_date = '' OR expiry_date >= date('now', 'localtime'))";
        List<Long> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                result.add(c.getLong(0));
            }
        }
        return result;
    }

    /** Một món gợi ý cho "Món nên nấu hôm nay" (B-11). */
    public static class SuggestedRecipe {
        public final long recipeId;
        public final String recipeName;
        public final int cookTime;
        public final int expiringCount;

        public SuggestedRecipe(long recipeId, String recipeName, int cookTime, int expiringCount) {
            this.recipeId = recipeId;
            this.recipeName = recipeName;
            this.cookTime = cookTime;
            this.expiringCount = expiringCount;
        }
    }

    /**
     * Gợi ý món nên nấu hôm nay: ưu tiên công thức dùng nhiều nguyên liệu sắp hết hạn (0..3 ngày tới),
     * nếu bằng nhau thì ưu tiên món nấu nhanh hơn. Bỏ qua nguyên liệu đã quá hạn.
     */
    public List<SuggestedRecipe> getSuggestedRecipes() {
        String sql = "SELECT r.id, r.name, r.cook_time, COUNT(DISTINCT ri.ingredient_id) AS expiring_count "
                + "FROM " + DatabaseHelper.T_RECIPE + " r "
                + "JOIN " + DatabaseHelper.T_RECIPE_INGREDIENT + " ri ON ri.recipe_id = r.id "
                + "JOIN " + DatabaseHelper.T_PANTRY + " p ON p.ingredient_id = ri.ingredient_id "
                + "WHERE p.quantity > 0 "
                + "  AND p.expiry_date IS NOT NULL AND p.expiry_date != '' "
                + "  AND p.expiry_date >= date('now', 'localtime') "
                + "  AND p.expiry_date <= date('now', 'localtime', '+3 day') "
                + "GROUP BY r.id "
                + "ORDER BY expiring_count DESC, r.cook_time ASC, r.name ASC";
        List<SuggestedRecipe> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                result.add(new SuggestedRecipe(
                        c.getLong(0),
                        c.getString(1),
                        c.getInt(2),
                        c.getInt(3)));
            }
        }
        return result;
    }

    /**
     * Thêm vào tủ. Nếu item có ingredientName thì tự tìm hoặc tạo nguyên liệu theo tên
     * (không phân biệt hoa thường, dùng chung bảng Ingredient với công thức của A).
     *
     * @return id dòng vừa thêm
     */
    public long insert(PantryItem item) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            resolveIngredient(db, item);
            long id = db.insertOrThrow(DatabaseHelper.T_PANTRY, null, item.toContentValues());
            db.setTransactionSuccessful();
            return id;
        } finally {
            db.endTransaction();
        }
    }

    public boolean update(PantryItem item) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            resolveIngredient(db, item);
            int rows = db.update(DatabaseHelper.T_PANTRY, item.toContentValues(),
                    "id = ?", new String[]{String.valueOf(item.getId())});
            db.setTransactionSuccessful();
            return rows > 0;
        } finally {
            db.endTransaction();
        }
    }

    public boolean delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_PANTRY,
                "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    // ---------------------------------------------------------------- Nội bộ

    private static void resolveIngredient(SQLiteDatabase db, PantryItem item) {
        String name = item.getIngredientName();
        if (name != null && !name.trim().isEmpty()) {
            item.setIngredientId(IngredientDAO.getOrCreate(db, name, item.getUnit()));
        }
    }

    private List<PantryItem> queryList(String sql, String[] args) {
        List<PantryItem> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                result.add(PantryItem.fromCursor(c));
            }
        }
        return result;
    }
}