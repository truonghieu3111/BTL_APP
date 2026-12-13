package com.example.cookbook.database;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.model.Recipe;
import com.example.cookbook.model.RecipeMatch;
import com.example.cookbook.model.RecipeIngredient;
import com.example.cookbook.model.Step;
import com.example.cookbook.utils.VietnameseUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * [A] Truy cập bảng Recipe.
 * Nguyên liệu và các bước lấy qua IngredientDAO.getByRecipe() và StepDAO.getByRecipe().
 */
public class RecipeDAO {

    private static final String SELECT_RECIPE =
            "SELECT r.*, c.name AS category_name FROM " + DatabaseHelper.T_RECIPE + " r "
                    + "LEFT JOIN " + DatabaseHelper.T_CATEGORY + " c ON c.id = r.category_id ";

    private final DatabaseHelper helper;

    public RecipeDAO(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    // ---------------------------------------------------------------- Đọc

    public List<Recipe> getAll() {
        return search(null, 0, 0, 0);
    }

    /**
     * Tìm kiếm và lọc kết hợp. Tham số nào không dùng thì truyền null hoặc 0.
     *
     * @param keyword     từ khóa trong tên món, không phân biệt hoa thường và dấu ("pho" ra "Phở gà")
     * @param categoryId  lọc theo danh mục (0 = tất cả)
     * @param difficulty  lọc theo độ khó 1/2/3 (0 = tất cả)
     * @param maxCookTime thời gian nấu tối đa tính bằng phút (0 = không giới hạn)
     */
    public List<Recipe> search(String keyword, long categoryId, int difficulty, int maxCookTime) {
        StringBuilder sql = new StringBuilder(SELECT_RECIPE).append("WHERE 1 = 1 ");
        List<String> args = new ArrayList<>();
        if (categoryId > 0) {
            sql.append("AND r.category_id = ? ");
            args.add(String.valueOf(categoryId));
        }
        if (difficulty > 0) {
            sql.append("AND r.difficulty = ? ");
            args.add(String.valueOf(difficulty));
        }
        if (maxCookTime > 0) {
            sql.append("AND r.cook_time <= ? ");
            args.add(String.valueOf(maxCookTime));
        }
        sql.append("ORDER BY r.id ASC");
        List<Recipe> result = queryList(sql.toString(), args.toArray(new String[0]));

        // Tìm theo tên làm bằng Java vì SQLite LIKE không bỏ được dấu tiếng Việt:
        // người dùng gõ "pho ga" vẫn tìm ra "Phở gà".
        String needle = VietnameseUtils.normalizeForSearch(keyword);
        if (needle.isEmpty()) {
            return result;
        }
        List<Recipe> matched = new ArrayList<>();
        for (Recipe recipe : result) {
            if (VietnameseUtils.normalizeForSearch(recipe.getName()).contains(needle)) {
                matched.add(recipe);
            }
        }
        return matched;
    }

    public List<Recipe> getFavorites() {
        return queryList(SELECT_RECIPE + "WHERE r.is_favorite = 1 ORDER BY r.id ASC", null);
    }

    /** Trả về null nếu không tìm thấy. */
    public Recipe getById(long id) {
        List<Recipe> list = queryList(SELECT_RECIPE + "WHERE r.id = ?", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    public int countAll() {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.T_RECIPE, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // ---------------------------------------------------------------- Ghi

    /**
     * Lưu công thức cùng nguyên liệu và các bước trong MỘT transaction.
     * Lỗi thì ném SQLException và không lưu gì cả.
     *
     * @return id công thức vừa tạo
     */
    public long insertFull(Recipe recipe, List<RecipeIngredient> items, List<Step> steps) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            long recipeId = insertWithChildren(db, recipe, items, steps);
            db.setTransactionSuccessful();
            return recipeId;
        } finally {
            db.endTransaction();
        }
    }

    /** Cập nhật công thức: ghi đè thông tin chung, xóa rồi ghi lại nguyên liệu và các bước. */
    public void updateFull(Recipe recipe, List<RecipeIngredient> items, List<Step> steps) {
        SQLiteDatabase db = helper.getWritableDatabase();
        String[] idArg = {String.valueOf(recipe.getId())};
        db.beginTransaction();
        try {
            db.update(DatabaseHelper.T_RECIPE, recipe.toContentValues(), "id = ?", idArg);
            db.delete(DatabaseHelper.T_RECIPE_INGREDIENT, "recipe_id = ?", idArg);
            db.delete(DatabaseHelper.T_STEP, "recipe_id = ?", idArg);
            saveChildren(db, recipe.getId(), items, steps);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public boolean setFavorite(long recipeId, boolean favorite) {
        ContentValues cv = new ContentValues();
        cv.put(Recipe.COL_IS_FAVORITE, favorite ? 1 : 0);
        return helper.getWritableDatabase().update(DatabaseHelper.T_RECIPE, cv,
                "id = ?", new String[]{String.valueOf(recipeId)}) > 0;
    }

    /** Xóa công thức. Nguyên liệu, các bước và bữa trong thực đơn liên quan bị xóa theo (ON DELETE CASCADE). */
    public boolean delete(long recipeId) {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_RECIPE,
                "id = ?", new String[]{String.valueOf(recipeId)}) > 0;
    }

    // ---------------------------------------------------------------- Nội bộ

    /**
     * Ghi công thức + nguyên liệu + các bước trên db được truyền vào, KHÔNG tự mở transaction.
     * Dùng chung cho insertFull() và SeedData (onCreate đã nằm trong transaction).
     */
    static long insertWithChildren(SQLiteDatabase db, Recipe recipe,
                                   List<RecipeIngredient> items, List<Step> steps) {
        long recipeId = db.insertOrThrow(DatabaseHelper.T_RECIPE, null, recipe.toContentValues());
        saveChildren(db, recipeId, items, steps);
        return recipeId;
    }

    private static void saveChildren(SQLiteDatabase db, long recipeId,
                                     List<RecipeIngredient> items, List<Step> steps) {
        if (items != null) {
            for (RecipeIngredient ri : items) {
                long ingredientId = IngredientDAO.getOrCreate(db, ri.getIngredientName(), ri.getUnit());
                ri.setRecipeId(recipeId);
                ri.setIngredientId(ingredientId);
                db.insertOrThrow(DatabaseHelper.T_RECIPE_INGREDIENT, null, ri.toContentValues());
            }
        }
        if (steps != null) {
            int order = 1;
            for (Step step : steps) {
                step.setRecipeId(recipeId);
                step.setStepOrder(order++);
                db.insertOrThrow(DatabaseHelper.T_STEP, null, step.toContentValues());
            }
        }
    }

    private List<Recipe> queryList(String sql, String[] args) {
        List<Recipe> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) {
                result.add(Recipe.fromCursor(c));
            }
        }
        return result;
    }

    /** Bỏ dấu yêu thích của mọi công thức. Trả về số công thức bị ảnh hưởng. */
    public int clearFavorites() {
        ContentValues cv = new ContentValues();
        cv.put(Recipe.COL_IS_FAVORITE, 0);
        return helper.getWritableDatabase().update(DatabaseHelper.T_RECIPE, cv, "is_favorite = 1", null);
    }

    /**
     * Tìm món theo các nguyên liệu đang có.
     *
     * @param ingredientIds id các nguyên liệu người dùng đã chọn
     * @param requireAll    true: món phải có ĐỦ mọi nguyên liệu đã chọn.
     *                      false: món có ÍT NHẤT một nguyên liệu đã chọn.
     * @return các món, xếp món khớp nhiều nguyên liệu và ít thiếu nhất lên đầu
     */
    public List<RecipeMatch> findByIngredients(Collection<Long> ingredientIds, boolean requireAll) {
        List<RecipeMatch> result = new ArrayList<>();
        if (ingredientIds == null || ingredientIds.isEmpty()) {
            return result;
        }
        SQLiteDatabase db = helper.getReadableDatabase();
        String idPlaceholders = placeholders(ingredientIds.size());
        List<String> idArgs = new ArrayList<>();
        for (Long id : ingredientIds) {
            idArgs.add(String.valueOf(id));
        }

        // Mỗi món: đếm số nguyên liệu đã chọn có trong món (matched_count) và tổng nguyên liệu của món
        StringBuilder sql = new StringBuilder("SELECT r.*, c.name AS category_name, "
                + "(SELECT COUNT(*) FROM " + DatabaseHelper.T_RECIPE_INGREDIENT + " x WHERE x.recipe_id = r.id) AS total_count, "
                + "COUNT(DISTINCT ri.ingredient_id) AS matched_count "
                + "FROM " + DatabaseHelper.T_RECIPE + " r "
                + "LEFT JOIN " + DatabaseHelper.T_CATEGORY + " c ON c.id = r.category_id "
                + "JOIN " + DatabaseHelper.T_RECIPE_INGREDIENT + " ri ON ri.recipe_id = r.id "
                + "WHERE ri.ingredient_id IN (" + idPlaceholders + ") "
                + "GROUP BY r.id ");
        if (requireAll) {
            sql.append("HAVING matched_count = ").append(ingredientIds.size()).append(' ');
        }
        sql.append("ORDER BY matched_count DESC, (total_count - matched_count) ASC, r.id ASC");

        try (Cursor c = db.rawQuery(sql.toString(), idArgs.toArray(new String[0]))) {
            while (c.moveToNext()) {
                Recipe recipe = Recipe.fromCursor(c);
                int total = c.getInt(c.getColumnIndexOrThrow("total_count"));
                int matched = c.getInt(c.getColumnIndexOrThrow("matched_count"));
                result.add(new RecipeMatch(recipe, matched, total, new ArrayList<>()));
            }
        }
        if (result.isEmpty()) {
            return result;
        }

        // Tên các nguyên liệu còn thiếu của từng món (nguyên liệu của món mà người dùng chưa chọn)
        Map<Long, RecipeMatch> byRecipeId = new HashMap<>();
        List<String> missingArgs = new ArrayList<>();
        for (RecipeMatch match : result) {
            byRecipeId.put(match.getRecipe().getId(), match);
            missingArgs.add(String.valueOf(match.getRecipe().getId()));
        }
        missingArgs.addAll(idArgs);
        String missingSql = "SELECT ri.recipe_id, i.name FROM " + DatabaseHelper.T_RECIPE_INGREDIENT + " ri "
                + "JOIN " + DatabaseHelper.T_INGREDIENT + " i ON i.id = ri.ingredient_id "
                + "WHERE ri.recipe_id IN (" + placeholders(result.size()) + ") "
                + "AND ri.ingredient_id NOT IN (" + idPlaceholders + ") "
                + "ORDER BY ri.id";
        try (Cursor c = db.rawQuery(missingSql, missingArgs.toArray(new String[0]))) {
            while (c.moveToNext()) {
                RecipeMatch match = byRecipeId.get(c.getLong(0));
                if (match != null) {
                    match.getMissingNames().add(c.getString(1));
                }
            }
        }
        return result;
    }

    /** Tạo chuỗi "?,?,?" với n dấu hỏi để dùng trong mệnh đề IN (...). */
    private static String placeholders(int count) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < count; i++) {
            builder.append(i == 0 ? "?" : ",?");
        }
        return builder.toString();
    }
}