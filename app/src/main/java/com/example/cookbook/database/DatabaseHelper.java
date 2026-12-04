package com.example.cookbook.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * [S] Tạo 8 bảng, bật khóa ngoại, nạp dữ liệu mẫu lần đầu.
 *
 * Dùng: DatabaseHelper.getInstance(context) - luôn dùng một đối tượng duy nhất.
 * Khi đổi cấu trúc bảng: tăng DB_VERSION rồi báo người kia (xem TASK_ASSIGNMENT.md).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "cookbook.db";
    public static final int DB_VERSION = 1;

    // Tên bảng (dùng hằng số này, không gõ chuỗi tên bảng ở nơi khác)
    public static final String T_CATEGORY = "Category";
    public static final String T_RECIPE = "Recipe";
    public static final String T_INGREDIENT = "Ingredient";
    public static final String T_RECIPE_INGREDIENT = "RecipeIngredient";
    public static final String T_STEP = "Step";
    public static final String T_SHOPPING = "ShoppingItem";
    public static final String T_PANTRY = "Pantry";
    public static final String T_MEAL_PLAN = "MealPlan";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_CATEGORY + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE " + T_RECIPE + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "description TEXT, "
                + "image_path TEXT, "
                + "cook_time INTEGER DEFAULT 0, "
                + "servings INTEGER DEFAULT 1, "
                + "difficulty INTEGER DEFAULT 1, "
                + "is_favorite INTEGER DEFAULT 0, "
                + "category_id INTEGER, "
                + "created_at TEXT DEFAULT CURRENT_TIMESTAMP, "
                + "FOREIGN KEY (category_id) REFERENCES " + T_CATEGORY + "(id) ON DELETE SET NULL)");

        db.execSQL("CREATE TABLE " + T_INGREDIENT + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + "default_unit TEXT)");

        db.execSQL("CREATE TABLE " + T_RECIPE_INGREDIENT + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "recipe_id INTEGER NOT NULL, "
                + "ingredient_id INTEGER NOT NULL, "
                + "quantity REAL NOT NULL, "
                + "unit TEXT, "
                + "FOREIGN KEY (recipe_id) REFERENCES " + T_RECIPE + "(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (ingredient_id) REFERENCES " + T_INGREDIENT + "(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + T_STEP + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "recipe_id INTEGER NOT NULL, "
                + "step_order INTEGER NOT NULL, "
                + "content TEXT NOT NULL, "
                + "timer_minutes INTEGER DEFAULT 0, "
                + "FOREIGN KEY (recipe_id) REFERENCES " + T_RECIPE + "(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + T_SHOPPING + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ingredient_id INTEGER NOT NULL, "
                + "quantity REAL NOT NULL, "
                + "unit TEXT, "
                + "is_bought INTEGER DEFAULT 0, "
                + "FOREIGN KEY (ingredient_id) REFERENCES " + T_INGREDIENT + "(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + T_PANTRY + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ingredient_id INTEGER NOT NULL, "
                + "quantity REAL NOT NULL, "
                + "unit TEXT, "
                + "expiry_date TEXT, "
                + "FOREIGN KEY (ingredient_id) REFERENCES " + T_INGREDIENT + "(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE " + T_MEAL_PLAN + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "recipe_id INTEGER NOT NULL, "
                + "date TEXT NOT NULL, "
                + "meal_type TEXT NOT NULL, "
                + "servings INTEGER DEFAULT 1, "
                + "FOREIGN KEY (recipe_id) REFERENCES " + T_RECIPE + "(id) ON DELETE CASCADE)");

        // Chỉ mục giúp các truy vấn JOIN và lọc theo ngày chạy nhanh
        db.execSQL("CREATE INDEX idx_ri_recipe ON " + T_RECIPE_INGREDIENT + "(recipe_id)");
        db.execSQL("CREATE INDEX idx_ri_ingredient ON " + T_RECIPE_INGREDIENT + "(ingredient_id)");
        db.execSQL("CREATE INDEX idx_step_recipe ON " + T_STEP + "(recipe_id)");
        db.execSQL("CREATE INDEX idx_meal_date ON " + T_MEAL_PLAN + "(date)");

        // onCreate đã chạy trong một transaction của SQLiteOpenHelper, không cần tự bọc thêm
        SeedData.seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Giai đoạn phát triển: xóa hết rồi tạo lại (bảng con xóa trước để không vướng khóa ngoại)
        db.execSQL("DROP TABLE IF EXISTS " + T_MEAL_PLAN);
        db.execSQL("DROP TABLE IF EXISTS " + T_PANTRY);
        db.execSQL("DROP TABLE IF EXISTS " + T_SHOPPING);
        db.execSQL("DROP TABLE IF EXISTS " + T_STEP);
        db.execSQL("DROP TABLE IF EXISTS " + T_RECIPE_INGREDIENT);
        db.execSQL("DROP TABLE IF EXISTS " + T_RECIPE);
        db.execSQL("DROP TABLE IF EXISTS " + T_INGREDIENT);
        db.execSQL("DROP TABLE IF EXISTS " + T_CATEGORY);
        onCreate(db);
    }
}