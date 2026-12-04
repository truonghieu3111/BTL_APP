package com.example.cookbook.database;

import android.database.sqlite.SQLiteDatabase;

import com.example.cookbook.model.Category;
import com.example.cookbook.model.Recipe;
import com.example.cookbook.model.RecipeIngredient;
import com.example.cookbook.model.Step;

import java.util.Arrays;
import java.util.List;

/**
 * [S] Dữ liệu mẫu nạp một lần khi tạo CSDL.
 * Mỗi người chỉ sửa hàm seed của mình để tránh xung đột khi merge.
 */
public final class SeedData {

    private SeedData() {
    }

    public static void seed(SQLiteDatabase db) {
        seedCategoriesAndRecipes(db);   // [A]
        seedPantry(db);                 // [B]
        seedMealPlan(db);               // [B]
    }

    // ===================== [A] Danh mục và công thức =====================

    private static void seedCategoriesAndRecipes(SQLiteDatabase db) {
        long mainDish = insertCategory(db, "Món chính");
        long soup = insertCategory(db, "Canh – Súp");
        long stirFry = insertCategory(db, "Món xào");
        long dessert = insertCategory(db, "Tráng miệng");
        long drink = insertCategory(db, "Đồ uống");
        long vegetarian = insertCategory(db, "Món chay");

        // Thứ tự khớp với thiết kế Figma: Phở gà, Trứng chiên cà chua, Cơm rang dưa bò...

        RecipeDAO.insertWithChildren(db,
                new Recipe("Phở gà",
                        "Nước dùng ngọt thanh từ gà, bánh phở mềm và gà xé phay.",
                        mainDish, 60, 4, Recipe.DIFFICULTY_MEDIUM, true),
                ingredients(
                        ing("Thịt gà", 500, "g"),
                        ing("Bánh phở", 400, "g"),
                        ing("Hành lá", 3, "cây"),
                        ing("Gừng", 1, "củ"),
                        ing("Hành tím", 2, "củ"),
                        ing("Nước mắm", 2, "muỗng canh")),
                steps(
                        step("Luộc gà với gừng và hành tím nướng, vớt bọt thường xuyên.", 30),
                        step("Vớt gà ngâm nước đá cho da giòn, để nguội rồi xé phay.", 0),
                        step("Nêm nước dùng với nước mắm cho vừa miệng, ninh nhỏ lửa.", 15),
                        step("Trụng bánh phở, xếp gà lên trên, chan nước dùng nóng và rắc hành lá.", 0)));

        RecipeDAO.insertWithChildren(db,
                new Recipe("Trứng chiên cà chua",
                        "Món ăn nhanh, dễ làm cho bữa cơm gia đình.",
                        stirFry, 15, 2, Recipe.DIFFICULTY_EASY, true),
                ingredients(
                        ing("Trứng gà", 4, "quả"),
                        ing("Cà chua", 2, "quả"),
                        ing("Hành lá", 2, "cây"),
                        ing("Dầu ăn", 2, "muỗng canh")),
                steps(
                        step("Đánh trứng với chút muối.", 0),
                        step("Phi thơm hành, xào cà chua đến mềm.", 5),
                        step("Cho trứng vào, đảo nhẹ tay.", 3),
                        step("Nêm nếm, rắc hành lá và dọn ra đĩa.", 0)));

        RecipeDAO.insertWithChildren(db,
                new Recipe("Cơm rang dưa bò",
                        "Cơm rang tơi, thịt bò mềm và dưa cải chua giòn.",
                        mainDish, 25, 2, Recipe.DIFFICULTY_EASY, false),
                ingredients(
                        ing("Gạo", 0.2, "kg"),
                        ing("Thịt bò", 150, "g"),
                        ing("Dưa cải chua", 100, "g"),
                        ing("Trứng gà", 2, "quả"),
                        ing("Hành lá", 1, "cây"),
                        ing("Dầu ăn", 2, "muỗng canh")),
                steps(
                        step("Nấu gạo thành cơm, để nguội cho tơi hạt.", 20),
                        step("Xào thịt bò săn lại rồi múc ra.", 3),
                        step("Cho dưa cải chua vào xào thơm, thêm cơm và trứng, đảo đều tay.", 5),
                        step("Cho thịt bò vào đảo cùng, nêm nếm và rắc hành lá.", 0)));

        RecipeDAO.insertWithChildren(db,
                new Recipe("Canh chua cá lóc",
                        "Canh chua thanh mát với cá lóc, dứa, cà chua và giá đỗ.",
                        soup, 40, 4, Recipe.DIFFICULTY_MEDIUM, false),
                ingredients(
                        ing("Cá lóc", 600, "g"),
                        ing("Cà chua", 2, "quả"),
                        ing("Dứa", 100, "g"),
                        ing("Giá đỗ", 150, "g"),
                        ing("Me", 30, "g"),
                        ing("Hành lá", 2, "cây"),
                        ing("Nước mắm", 2, "muỗng canh")),
                steps(
                        step("Cá lóc làm sạch, cắt khúc, ướp chút muối và nước mắm.", 0),
                        step("Hòa me với nước nóng, lọc lấy nước chua, đun sôi cùng cà chua và dứa.", 10),
                        step("Cho cá vào nấu chín, nêm nước mắm cho vừa miệng.", 10),
                        step("Thêm giá đỗ, tắt bếp, rắc hành lá và dùng nóng.", 0)));

        RecipeDAO.insertWithChildren(db,
                new Recipe("Bún chả Hà Nội",
                        "Thịt nướng thơm ăn cùng bún, rau sống và nước chấm chua ngọt.",
                        mainDish, 50, 4, Recipe.DIFFICULTY_MEDIUM, false),
                ingredients(
                        ing("Thịt ba chỉ", 400, "g"),
                        ing("Bún", 500, "g"),
                        ing("Hành tím", 2, "củ"),
                        ing("Nước mắm", 3, "muỗng canh"),
                        ing("Đường", 2, "muỗng canh"),
                        ing("Rau sống", 100, "g")),
                steps(
                        step("Ướp thịt ba chỉ với hành tím băm, nước mắm và đường.", 30),
                        step("Nướng thịt trên than hoặc chiên cho vàng thơm.", 15),
                        step("Pha nước chấm với nước mắm, đường và nước ấm.", 0),
                        step("Dọn bún, rau sống và thịt nướng, ăn kèm nước chấm.", 0)));

        RecipeDAO.insertWithChildren(db,
                new Recipe("Chè đậu xanh",
                        "Chè đậu xanh nấu nhừ, ngọt thanh, rưới nước cốt dừa béo.",
                        dessert, 45, 6, Recipe.DIFFICULTY_EASY, false),
                ingredients(
                        ing("Đậu xanh", 200, "g"),
                        ing("Đường", 100, "g"),
                        ing("Nước cốt dừa", 200, "ml"),
                        ing("Bột năng", 1, "muỗng canh")),
                steps(
                        step("Ngâm đậu xanh khoảng 2 giờ rồi vo sạch.", 0),
                        step("Nấu đậu xanh với nước đến khi mềm nhừ.", 25),
                        step("Thêm đường, hòa bột năng vào cho chè sánh.", 5),
                        step("Múc ra bát, rưới nước cốt dừa lên trên.", 0)));

        RecipeDAO.insertWithChildren(db,
                new Recipe("Đậu hũ sốt cà chua",
                        "Đậu hũ chiên vàng rim trong sốt cà chua đậm đà, hợp bữa cơm chay.",
                        vegetarian, 20, 3, Recipe.DIFFICULTY_EASY, false),
                ingredients(
                        ing("Đậu hũ", 3, "miếng"),
                        ing("Cà chua", 3, "quả"),
                        ing("Hành lá", 2, "cây"),
                        ing("Dầu ăn", 2, "muỗng canh")),
                steps(
                        step("Chiên đậu hũ vàng hai mặt.", 5),
                        step("Phi thơm hành, xào cà chua thành sốt.", 5),
                        step("Cho đậu hũ vào rim cùng sốt cho thấm.", 5),
                        step("Rắc hành lá và dọn ra đĩa.", 0)));

        RecipeDAO.insertWithChildren(db,
                new Recipe("Sinh tố bơ",
                        "Sinh tố bơ béo mịn, mát lạnh.",
                        drink, 10, 1, Recipe.DIFFICULTY_EASY, false),
                ingredients(
                        ing("Bơ", 1, "quả"),
                        ing("Sữa đặc", 2, "muỗng canh"),
                        ing("Sữa tươi", 100, "ml"),
                        ing("Đá viên", 5, "viên")),
                steps(
                        step("Bổ bơ, lấy phần thịt bơ.", 0),
                        step("Cho bơ, sữa đặc, sữa tươi và đá vào máy xay.", 0),
                        step("Xay nhuyễn rồi rót ra ly.", 0)));
    }

    // ===================== [B] Tủ lạnh và thực đơn =====================

    private static void seedPantry(SQLiteDatabase db) {
        // TODO(B): thêm nguyên liệu mẫu vào bảng Pantry theo thiết kế Figma
        // (Trứng gà 6 quả, Cà chua 3 quả, Sữa tươi, Thịt gà 500 g, Gạo 2 kg...).
        // Gợi ý: dùng IngredientDAO.getOrCreate(db, tên, đơn vị) để lấy ingredient_id,
        // và để Hành lá, Dầu ăn dùng đúng đơn vị với công thức (cây, muỗng canh).
    }

    private static void seedMealPlan(SQLiteDatabase db) {
        // TODO(B): thêm vài bữa mẫu vào bảng MealPlan (tuần 30/11 - 06/12, ngày yyyy-MM-dd)
    }

    // ===================== Hàm hỗ trợ =====================

    private static long insertCategory(SQLiteDatabase db, String name) {
        return db.insertOrThrow(DatabaseHelper.T_CATEGORY, null, new Category(name).toContentValues());
    }

    private static RecipeIngredient ing(String name, double quantity, String unit) {
        return new RecipeIngredient(name, quantity, unit);
    }

    private static Step step(String content, int timerMinutes) {
        return new Step(content, timerMinutes);
    }

    private static List<RecipeIngredient> ingredients(RecipeIngredient... items) {
        return Arrays.asList(items);
    }

    private static List<Step> steps(Step... items) {
        return Arrays.asList(items);
    }
}