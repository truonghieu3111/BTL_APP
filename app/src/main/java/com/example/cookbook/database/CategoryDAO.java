package com.example.cookbook.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.model.Category;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** [A] Truy cập bảng Category. */
public class CategoryDAO {

    private final DatabaseHelper helper;

    public CategoryDAO(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    public List<Category> getAll() {
        List<Category> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM " + DatabaseHelper.T_CATEGORY + " ORDER BY id", null)) {
            while (c.moveToNext()) {
                result.add(Category.fromCursor(c));
            }
        }
        return result;
    }

    /** Danh mục kèm số công thức (cho màn hình Quản lý danh mục). */
    public List<Category> getAllWithCount() {
        String sql = "SELECT c.*, COUNT(r.id) AS recipe_count FROM " + DatabaseHelper.T_CATEGORY + " c "
                + "LEFT JOIN " + DatabaseHelper.T_RECIPE + " r ON r.category_id = c.id "
                + "GROUP BY c.id ORDER BY c.id";
        List<Category> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            while (c.moveToNext()) {
                result.add(Category.fromCursor(c));
            }
        }
        return result;
    }

    /**
     * Đã có danh mục trùng tên chưa (không phân biệt hoa thường, kể cả chữ có dấu như Đ/đ)?
     * Khi đổi tên, truyền id của chính danh mục đó vào excludeId để không tự báo trùng với mình.
     */
    public boolean nameExists(String name, long excludeId) {
        String wanted = name.trim().toLowerCase(Locale.ROOT);
        for (Category category : getAll()) {
            if (category.getId() != excludeId
                    && category.getName().trim().toLowerCase(Locale.ROOT).equals(wanted)) {
                return true;
            }
        }
        return false;
    }

    /** Trả về id mới, hoặc -1 nếu tên bị trùng. */
    public long insert(String name) {
        return helper.getWritableDatabase().insert(
                DatabaseHelper.T_CATEGORY, null, new Category(name.trim()).toContentValues());
    }

    public boolean rename(long id, String newName) {
        SQLiteDatabase db = helper.getWritableDatabase();
        Category category = new Category(newName.trim());
        return db.update(DatabaseHelper.T_CATEGORY, category.toContentValues(),
                "id = ?", new String[]{String.valueOf(id)}) > 0;
    }

    /** Xóa danh mục: các công thức thuộc danh mục chuyển sang "chưa phân loại" (ON DELETE SET NULL). */
    public boolean delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_CATEGORY,
                "id = ?", new String[]{String.valueOf(id)}) > 0;
    }
}