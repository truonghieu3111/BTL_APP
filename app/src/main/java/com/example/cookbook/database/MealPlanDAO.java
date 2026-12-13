package com.example.cookbook.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.model.MealPlan;

import java.util.ArrayList;
import java.util.List;

/** [B] Truy cập bảng MealPlan (thực đơn theo ngày và bữa). */
public class MealPlanDAO {

    private static final String SELECT_MEAL =
            "SELECT mp.*, r.name AS recipe_name, r.image_path AS image_path FROM "
                    + DatabaseHelper.T_MEAL_PLAN + " mp "
                    + "JOIN " + DatabaseHelper.T_RECIPE + " r ON r.id = mp.recipe_id ";

    private final DatabaseHelper helper;

    public MealPlanDAO(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /**
     * Thực đơn trong khoảng ngày (gồm cả hai đầu), xếp theo ngày rồi sáng, trưa, tối.
     * Ngày dạng yyyy-MM-dd nên so sánh chuỗi bằng BETWEEN là đúng thứ tự thời gian.
     */
    public List<MealPlan> getByRange(String startDate, String endDate) {
        String sql = SELECT_MEAL + "WHERE mp.date BETWEEN ? AND ? "
                + "ORDER BY mp.date, CASE mp.meal_type "
                + "WHEN 'breakfast' THEN 1 WHEN 'lunch' THEN 2 ELSE 3 END, mp.id";
        List<MealPlan> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{startDate, endDate})) {
            while (c.moveToNext()) {
                result.add(MealPlan.fromCursor(c));
            }
        }
        return result;
    }

    public List<MealPlan> getByDate(String date) {
        return getByRange(date, date);
    }

    /**
     * Hợp đồng với A: xếp một món vào một bữa.
     *
     * @param date     yyyy-MM-dd
     * @param mealType breakfast | lunch | dinner
     * @return id dòng vừa thêm
     */
    public long insert(long recipeId, String date, String mealType, int servings) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insertOrThrow(DatabaseHelper.T_MEAL_PLAN, null,
                new MealPlan(recipeId, date, mealType, servings).toContentValues());
    }

    public boolean delete(long id) {
        return helper.getWritableDatabase().delete(DatabaseHelper.T_MEAL_PLAN,
                "id = ?", new String[]{String.valueOf(id)}) > 0;
    }
}