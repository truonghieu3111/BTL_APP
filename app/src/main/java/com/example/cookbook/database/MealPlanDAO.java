package com.example.cookbook.database;

import android.content.Context;
import android.database.Cursor;

import com.example.cookbook.model.MealPlan;

import java.util.ArrayList;
import java.util.List;

/**
 * [B] Truy cập bảng MealPlan. Bản tối thiểu do A viết để nút "Thêm vào thực đơn" chạy được;
 * B bổ sung tiếp (xóa, đổi món, JOIN lấy tên công thức...) mà không đổi chữ ký các hàm dưới đây.
 */
public class MealPlanDAO {

    private final DatabaseHelper helper;

    public MealPlanDAO(Context context) {
        helper = DatabaseHelper.getInstance(context);
    }

    /**
     * Xếp một món vào một bữa.
     *
     * @param date     "yyyy-MM-dd"
     * @param mealType "breakfast" | "lunch" | "dinner"
     * @return id dòng mới, hoặc -1 nếu lỗi
     */
    public long insert(long recipeId, String date, String mealType, int servings) {
        MealPlan plan = new MealPlan(recipeId, date, mealType, servings);
        return helper.getWritableDatabase().insert(DatabaseHelper.T_MEAL_PLAN, null, plan.toContentValues());
    }

    /**
     * Các món đã xếp trong khoảng ngày (gồm cả hai đầu), theo ngày rồi theo bữa sáng, trưa, tối.
     *
     * @param startDate "yyyy-MM-dd"
     * @param endDate   "yyyy-MM-dd"
     */
    public List<MealPlan> getByRange(String startDate, String endDate) {
        String sql = "SELECT * FROM " + DatabaseHelper.T_MEAL_PLAN
                + " WHERE date BETWEEN ? AND ?"
                + " ORDER BY date, CASE meal_type"
                + " WHEN 'breakfast' THEN 1 WHEN 'lunch' THEN 2 ELSE 3 END, id";
        List<MealPlan> result = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{startDate, endDate})) {
            while (c.moveToNext()) {
                result.add(MealPlan.fromCursor(c));
            }
        }
        return result;
    }
}