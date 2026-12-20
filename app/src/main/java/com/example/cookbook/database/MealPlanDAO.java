package com.example.cookbook.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.model.MealPlan;

import java.time.LocalDate;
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

    /**
     * B-15: Sao chép toàn bộ món trong khoảng [startDate, endDate] sang tuần kế tiếp (+7 ngày)
     * trong MỘT transaction. Bỏ qua nếu tuần sau đã có đúng (recipe_id, date, meal_type).
     *
     * @return số món thực sự được sao chép thêm
     */
    public int copyWeekToNext(String startDate, String endDate) {
        List<MealPlan> current = getByRange(startDate, endDate);
        if (current.isEmpty()) {
            return 0;
        }
        SQLiteDatabase db = helper.getWritableDatabase();
        int copied = 0;
        db.beginTransaction();
        try {
            for (MealPlan m : current) {
                String nextDate = LocalDate.parse(m.getDate()).plusDays(7).toString();
                boolean exists;
                try (Cursor c = db.rawQuery(
                        "SELECT 1 FROM " + DatabaseHelper.T_MEAL_PLAN
                                + " WHERE recipe_id = ? AND date = ? AND meal_type = ? LIMIT 1",
                        new String[]{String.valueOf(m.getRecipeId()), nextDate, m.getMealType()})) {
                    exists = c.moveToFirst();
                }
                if (!exists) {
                    db.insertOrThrow(DatabaseHelper.T_MEAL_PLAN, null,
                            new MealPlan(m.getRecipeId(), nextDate, m.getMealType(), m.getServings()).toContentValues());
                    copied++;
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return copied;
    }
}