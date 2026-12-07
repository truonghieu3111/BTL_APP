package com.example.cookbook.ui.recipe;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.cookbook.R;
import com.example.cookbook.database.IngredientDAO;
import com.example.cookbook.database.MealPlanDAO;
import com.example.cookbook.database.RecipeDAO;
import com.example.cookbook.database.StepDAO;
import com.example.cookbook.model.MealPlan;
import com.example.cookbook.model.Recipe;
import com.example.cookbook.model.RecipeIngredient;
import com.example.cookbook.model.Step;
import com.example.cookbook.utils.DateUtils;
import com.example.cookbook.utils.ImageUtils;
import com.example.cookbook.utils.ServingConverter;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** [A] Chi tiết công thức: ảnh, thông tin, khẩu phần, nguyên liệu, các bước. */
public class RecipeDetailActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID = "recipe_id";

    private static final int MIN_SERVINGS = 1;
    private static final int MAX_SERVINGS = 50;

    private static final int MENU_FAVORITE = 1;
    private static final int MENU_EDIT = 2;
    private static final int MENU_DELETE = 3;

    private RecipeDAO recipeDAO;
    private IngredientDAO ingredientDAO;
    private StepDAO stepDAO;
    private MealPlanDAO mealPlanDAO;

    /** Lựa chọn đang có trong bảng "Thêm vào thực đơn". */
    private LocalDate mealDate;
    private int mealPeople;

    private long recipeId;
    private Recipe recipe;
    private List<RecipeIngredient> ingredients = new ArrayList<>();

    /** Khẩu phần gốc của công thức, và khẩu phần người dùng đang chọn bằng nút - / +. */
    private int baseServings;
    private int currentServings;

    private ImageView ivHero;
    private TextView tvTitle;
    private TextView tvChipCategory;
    private TextView tvChipTime;
    private TextView tvChipDifficulty;
    private TextView tvServingsCount;
    private TextView btnServingsMinus;
    private TextView btnServingsPlus;
    private LinearLayout llIngredients;
    private LinearLayout llSteps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_detail);

        // Chừa chỗ cho thanh trạng thái và thanh điều hướng của hệ thống
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detail_root), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        recipeId = getIntent().getLongExtra(EXTRA_RECIPE_ID, -1);
        if (recipeId < 0) {
            finish();
            return;
        }

        recipeDAO = new RecipeDAO(this);
        ingredientDAO = new IngredientDAO(this);
        stepDAO = new StepDAO(this);
        mealPlanDAO = new MealPlanDAO(this);

        bindViews();
        setupClickListeners();
    }

    /** Nạp lại dữ liệu mỗi khi quay về (ví dụ sau khi sửa công thức). */
    @Override
    protected void onResume() {
        super.onResume();
        loadRecipe();
    }

    private void bindViews() {
        ivHero = findViewById(R.id.iv_hero);
        tvTitle = findViewById(R.id.tv_title);
        tvChipCategory = findViewById(R.id.tv_chip_category);
        tvChipTime = findViewById(R.id.tv_chip_time);
        tvChipDifficulty = findViewById(R.id.tv_chip_difficulty);
        tvServingsCount = findViewById(R.id.tv_servings_count);
        btnServingsMinus = findViewById(R.id.btn_servings_minus);
        btnServingsPlus = findViewById(R.id.btn_servings_plus);
        llIngredients = findViewById(R.id.ll_ingredients);
        llSteps = findViewById(R.id.ll_steps);
    }

    private void setupClickListeners() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_menu).setOnClickListener(this::showMenu);
        btnServingsMinus.setOnClickListener(v -> changeServings(-1));
        btnServingsPlus.setOnClickListener(v -> changeServings(1));

        findViewById(R.id.btn_add_to_meal).setOnClickListener(v -> showAddToMealSheet());
    }

    // ------------------------------------------------------------ Tải và hiển thị

    private void loadRecipe() {
        recipe = recipeDAO.getById(recipeId);
        if (recipe == null) {
            Toast.makeText(this, R.string.recipe_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        ingredients = ingredientDAO.getByRecipe(recipeId);
        List<Step> steps = stepDAO.getByRecipe(recipeId);

        // Lần đầu (hoặc khi công thức vừa được sửa khẩu phần): đặt lại khẩu phần đang chọn
        int newBase = Math.max(1, recipe.getServings());
        if (newBase != baseServings) {
            baseServings = newBase;
            currentServings = newBase;
        }

        bindHeader();
        updateServingsUi();
        renderIngredients();
        renderSteps(steps);
    }

    private void bindHeader() {
        tvTitle.setText(recipe.getName());

        String categoryName = recipe.getCategoryName();
        tvChipCategory.setText(categoryName != null ? categoryName : getString(R.string.recipe_uncategorized));
        tvChipTime.setText(getString(R.string.recipe_minutes_format, recipe.getCookTime()));
        tvChipDifficulty.setText(difficultyLabel(recipe.getDifficulty()));

        bindHeroImage();
    }

    /** Có ảnh thật thì phủ kín khung; chưa có thì hiện ảnh tạm ở giữa trên nền cùng màu. */
    private void bindHeroImage() {
        String path = recipe.getImagePath();
        if (path != null && !path.isEmpty()) {
            ivHero.setBackgroundResource(R.drawable.recipe_hero_image_bg);
            ivHero.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Glide.with(this).load(new File(path)).into(ivHero);
        } else {
            Glide.with(this).clear(ivHero);
            GradientDrawable background = new GradientDrawable();
            background.setColor(ImageUtils.placeholderBgColor(recipe.getCategoryId()));
            background.setCornerRadius(16 * getResources().getDisplayMetrics().density);
            ivHero.setBackground(background);
            ivHero.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            ivHero.setImageResource(ImageUtils.placeholderRes(recipe.getCategoryId()));
        }
    }

    private void renderIngredients() {
        llIngredients.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (RecipeIngredient item : ingredients) {
            View row = inflater.inflate(R.layout.item_recipe_detail_ingredient, llIngredients, false);
            ((TextView) row.findViewById(R.id.tv_ing_name)).setText(item.getIngredientName());
            ((TextView) row.findViewById(R.id.tv_ing_quantity)).setText(formatQuantity(item));
            llIngredients.addView(row);
        }
    }

    private void renderSteps(List<Step> steps) {
        llSteps.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        for (Step step : steps) {
            TextView row = (TextView) inflater.inflate(R.layout.item_recipe_detail_step, llSteps, false);
            row.setText(getString(R.string.recipe_step_format, step.getStepOrder(), step.getContent()));
            llSteps.addView(row);
        }
    }

    /** Số lượng nguyên liệu theo khẩu phần đang chọn, ví dụ "6 quả" hoặc "0,3 kg". */
    private String formatQuantity(RecipeIngredient item) {
        double scaled = ServingConverter.scale(item.getQuantity(), baseServings, currentServings);
        String number = ServingConverter.formatQuantity(scaled);
        String unit = item.getUnit();
        if (unit == null || unit.trim().isEmpty()) {
            return number;
        }
        return getString(R.string.recipe_quantity_format, number, unit);
    }

    private int difficultyLabel(int difficulty) {
        switch (difficulty) {
            case Recipe.DIFFICULTY_MEDIUM:
                return R.string.recipe_difficulty_medium;
            case Recipe.DIFFICULTY_HARD:
                return R.string.recipe_difficulty_hard;
            default:
                return R.string.recipe_difficulty_easy;
        }
    }

    // ------------------------------------------------------------ Khẩu phần

    private void changeServings(int delta) {
        int target = Math.max(MIN_SERVINGS, Math.min(MAX_SERVINGS, currentServings + delta));
        if (target == currentServings) {
            return;
        }
        currentServings = target;
        updateServingsUi();
        renderIngredients();
    }

    private void updateServingsUi() {
        tvServingsCount.setText(String.valueOf(currentServings));
        // Làm mờ nút khi đã chạm giới hạn
        btnServingsMinus.setAlpha(currentServings <= MIN_SERVINGS ? 0.35f : 1f);
        btnServingsPlus.setAlpha(currentServings >= MAX_SERVINGS ? 0.35f : 1f);
    }

    // ------------------------------------------------------------ Thêm vào thực đơn (A-14)

    /** Mở bảng chọn ngày, bữa ăn, số người ăn rồi ghi món này vào thực đơn. */
    private void showAddToMealSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.sheet_add_to_meal, findViewById(R.id.detail_root), false);
        TextView tvDate = view.findViewById(R.id.tv_addmeal_date);
        TextView tvCount = view.findViewById(R.id.tv_addmeal_count);
        TextView btnMinus = view.findViewById(R.id.btn_addmeal_minus);
        TextView btnPlus = view.findViewById(R.id.btn_addmeal_plus);
        ChipGroup groupMeal = view.findViewById(R.id.chip_group_addmeal_type);

        ((TextView) view.findViewById(R.id.tv_addmeal_recipe)).setText(recipe.getName());

        // Giá trị ban đầu: hôm nay, bữa hợp với giờ hiện tại, số người = khẩu phần đang chọn
        mealDate = LocalDate.now();
        mealPeople = currentServings;
        tvDate.setText(DateUtils.formatFull(mealDate));
        groupMeal.check(chipForMeal(defaultMealType()));
        updateMealPeopleUi(tvCount, btnMinus, btnPlus);

        tvDate.setOnClickListener(v -> pickMealDate(tvDate));
        btnMinus.setOnClickListener(v -> changeMealPeople(-1, tvCount, btnMinus, btnPlus));
        btnPlus.setOnClickListener(v -> changeMealPeople(1, tvCount, btnMinus, btnPlus));
        view.findViewById(R.id.btn_addmeal_confirm).setOnClickListener(v -> {
            String mealType = mealTypeFromChip(groupMeal.getCheckedChipId());
            long id = mealPlanDAO.insert(recipeId, DateUtils.toDb(mealDate), mealType, mealPeople);
            if (id == -1) {
                Toast.makeText(this, R.string.recipe_addmeal_error, Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            Toast.makeText(this, getString(R.string.recipe_addmeal_added_format,
                            getString(mealLabel(mealType)), DateUtils.formatFull(mealDate)),
                    Toast.LENGTH_SHORT).show();
        });

        dialog.setContentView(view);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.show();
    }

    /** Hộp chọn ngày của Material. Chọn xong thì cập nhật ô ngày trong bảng. */
    private void pickMealDate(TextView tvDate) {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.recipe_addmeal_pick_date)
                .setSelection(DateUtils.toPickerMillis(mealDate))
                .build();
        picker.addOnPositiveButtonClickListener(selection -> {
            mealDate = DateUtils.fromPickerMillis(selection);
            tvDate.setText(DateUtils.formatFull(mealDate));
        });
        picker.show(getSupportFragmentManager(), "meal_date");
    }

    private void changeMealPeople(int delta, TextView tvCount, TextView btnMinus, TextView btnPlus) {
        int target = Math.max(MIN_SERVINGS, Math.min(MAX_SERVINGS, mealPeople + delta));
        if (target == mealPeople) {
            return;
        }
        mealPeople = target;
        updateMealPeopleUi(tvCount, btnMinus, btnPlus);
    }

    private void updateMealPeopleUi(TextView tvCount, TextView btnMinus, TextView btnPlus) {
        tvCount.setText(String.valueOf(mealPeople));
        btnMinus.setAlpha(mealPeople <= MIN_SERVINGS ? 0.35f : 1f);
        btnPlus.setAlpha(mealPeople >= MAX_SERVINGS ? 0.35f : 1f);
    }

    /** Bữa gợi ý sẵn theo giờ: trước 10 giờ là sáng, trước 15 giờ là trưa, còn lại là tối. */
    private String defaultMealType() {
        int hour = LocalTime.now().getHour();
        if (hour < 10) {
            return MealPlan.TYPE_BREAKFAST;
        }
        return hour < 15 ? MealPlan.TYPE_LUNCH : MealPlan.TYPE_DINNER;
    }

    private int chipForMeal(String mealType) {
        if (mealType == null) {
            return R.id.chip_addmeal_dinner;
        }
        switch (mealType) {
            case MealPlan.TYPE_BREAKFAST:
                return R.id.chip_addmeal_breakfast;
            case MealPlan.TYPE_LUNCH:
                return R.id.chip_addmeal_lunch;
            default:
                return R.id.chip_addmeal_dinner;
        }
    }

    private String mealTypeFromChip(int chipId) {
        if (chipId == R.id.chip_addmeal_breakfast) {
            return MealPlan.TYPE_BREAKFAST;
        } else if (chipId == R.id.chip_addmeal_lunch) {
            return MealPlan.TYPE_LUNCH;
        } else {
            return MealPlan.TYPE_DINNER;
        }
    }

    private int mealLabel(String mealType) {
        if (mealType == null) {
            return R.string.recipe_addmeal_dinner;
        }
        switch (mealType) {
            case MealPlan.TYPE_BREAKFAST:
                return R.string.recipe_addmeal_breakfast;
            case MealPlan.TYPE_LUNCH:
                return R.string.recipe_addmeal_lunch;
            default:
                return R.string.recipe_addmeal_dinner;
        }
    }

    // ------------------------------------------------------------ Menu "···"

    private void showMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        Menu menu = popup.getMenu();
        menu.add(0, MENU_FAVORITE, 0, recipe.isFavorite()
                ? R.string.recipe_menu_remove_favorite : R.string.recipe_menu_add_favorite);
        menu.add(0, MENU_EDIT, 1, R.string.recipe_menu_edit);
        menu.add(0, MENU_DELETE, 2, R.string.recipe_menu_delete);
        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case MENU_FAVORITE:
                    toggleFavorite();
                    return true;
                case MENU_EDIT:
                    openEditor();
                    return true;
                case MENU_DELETE:
                    confirmDelete();
                    return true;
                default:
                    return false;
            }
        });
        popup.show();
    }

    private void toggleFavorite() {
        boolean newValue = !recipe.isFavorite();
        if (recipeDAO.setFavorite(recipeId, newValue)) {
            recipe.setFavorite(newValue);
            Toast.makeText(this, newValue ? R.string.recipe_favorite_added : R.string.recipe_favorite_removed,
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void openEditor() {
        Intent intent = new Intent(this, RecipeEditActivity.class);
        intent.putExtra(RecipeEditActivity.EXTRA_RECIPE_ID, recipeId);
        startActivity(intent);
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.recipe_delete_title)
                .setMessage(R.string.recipe_delete_message)
                .setNegativeButton(R.string.recipe_cancel, null)
                .setPositiveButton(R.string.recipe_delete_confirm, (dialog, which) -> deleteRecipe())
                .show();
    }

    private void deleteRecipe() {
        String imagePath = recipe.getImagePath();
        if (recipeDAO.delete(recipeId)) {
            ImageUtils.deleteFile(imagePath);   // dọn file ảnh trong bộ nhớ trong
            Toast.makeText(this, R.string.recipe_deleted, Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}