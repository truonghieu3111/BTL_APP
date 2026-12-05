package com.example.cookbook.ui.recipe;

import android.database.SQLException;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cookbook.R;
import com.example.cookbook.adapter.IngredientRowAdapter;
import com.example.cookbook.adapter.StepRowAdapter;
import com.example.cookbook.database.CategoryDAO;
import com.example.cookbook.database.IngredientDAO;
import com.example.cookbook.database.RecipeDAO;
import com.example.cookbook.database.StepDAO;
import com.example.cookbook.model.Category;
import com.example.cookbook.model.Recipe;
import com.example.cookbook.model.RecipeIngredient;
import com.example.cookbook.model.Step;
import com.example.cookbook.utils.ImageUtils;
import com.example.cookbook.utils.ServingConverter;
import com.example.cookbook.utils.SimpleTextWatcher;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * [A] Thêm / Sửa công thức.
 * Không có EXTRA_RECIPE_ID thì là thêm mới, có thì nạp công thức đó lên để sửa.
 */
public class RecipeEditActivity extends AppCompatActivity {

    public static final String EXTRA_RECIPE_ID = "recipe_id";   // không có = thêm mới, có = sửa

    private static final int MAX_COOK_TIME = 1000;
    private static final int MAX_SERVINGS = 50;
    private static final int MAX_TIMER_MINUTES = 600;

    private RecipeDAO recipeDAO;
    private CategoryDAO categoryDAO;
    private IngredientDAO ingredientDAO;
    private StepDAO stepDAO;

    /** Khác null khi đang sửa: giữ lại bản gốc để không làm mất trạng thái yêu thích. */
    private Recipe editingRecipe;

    private List<Category> categories = new ArrayList<>();
    private long selectedCategoryId = 0;

    /** Ảnh đang hiển thị trong form, và ảnh có sẵn trong CSDL (khi sửa). */
    private String imagePath;
    private String originalImagePath;
    private boolean saved;

    private NestedScrollView scrollView;
    private View cardPhoto;
    private View layoutPhotoPlaceholder;
    private ImageView ivPhoto;
    private View btnRemovePhoto;
    private TextView tvTitle;
    private EditText etName;
    private TextView tvNameError;
    private EditText etDescription;
    private TextView tvCategory;
    private EditText etCookTime;
    private TextView tvCookTimeError;
    private EditText etServings;
    private TextView tvServingsError;
    private ChipGroup chipDifficulty;
    private RecyclerView rvIngredients;
    private TextView tvIngredientsError;
    private RecyclerView rvSteps;

    private IngredientRowAdapter ingredientAdapter;
    private StepRowAdapter stepAdapter;

    /** Mở thư viện ảnh. GetContent không cần xin quyền đọc bộ nhớ. */
    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onImagePicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recipe_edit);

        // Chừa chỗ cho thanh hệ thống và bàn phím để ô đang nhập không bị che
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.edit_root), (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        });

        recipeDAO = new RecipeDAO(this);
        categoryDAO = new CategoryDAO(this);
        ingredientDAO = new IngredientDAO(this);
        stepDAO = new StepDAO(this);
        categories = categoryDAO.getAll();

        bindViews();
        setupAdapters();
        setupListeners();

        long editingId = getIntent().getLongExtra(EXTRA_RECIPE_ID, -1);
        if (editingId > 0) {
            loadForEditing(editingId);
        } else {
            startNewForm();
        }
    }

    /** Rời form mà không lưu thì xóa ảnh vừa copy vào bộ nhớ trong để khỏi tốn dung lượng. */
    @Override
    protected void onDestroy() {
        if (isFinishing() && !saved) {
            discardPendingImage();
        }
        super.onDestroy();
    }

    // ------------------------------------------------------------ Dựng giao diện

    private void bindViews() {
        scrollView = findViewById(R.id.scroll_view);
        cardPhoto = findViewById(R.id.card_photo);
        layoutPhotoPlaceholder = findViewById(R.id.layout_photo_placeholder);
        ivPhoto = findViewById(R.id.iv_photo);
        btnRemovePhoto = findViewById(R.id.btn_remove_photo);
        tvTitle = findViewById(R.id.tv_edit_title);
        etName = findViewById(R.id.et_name);
        tvNameError = findViewById(R.id.tv_name_error);
        etDescription = findViewById(R.id.et_description);
        tvCategory = findViewById(R.id.tv_category);
        etCookTime = findViewById(R.id.et_cook_time);
        tvCookTimeError = findViewById(R.id.tv_cook_time_error);
        etServings = findViewById(R.id.et_servings);
        tvServingsError = findViewById(R.id.tv_servings_error);
        chipDifficulty = findViewById(R.id.chip_group_difficulty);
        rvIngredients = findViewById(R.id.rv_ingredients);
        tvIngredientsError = findViewById(R.id.tv_ingredients_error);
        rvSteps = findViewById(R.id.rv_steps);
    }

    private void setupAdapters() {
        // Danh sách tên nguyên liệu đã có trong CSDL dùng làm gợi ý (tránh gõ trùng "Hành" / "hành lá")
        ingredientAdapter = new IngredientRowAdapter(
                ingredientDAO.getAll(), getResources().getStringArray(R.array.recipe_units));
        rvIngredients.setLayoutManager(new LinearLayoutManager(this));
        rvIngredients.setItemAnimator(null);
        rvIngredients.setAdapter(ingredientAdapter);

        stepAdapter = new StepRowAdapter();
        rvSteps.setLayoutManager(new LinearLayoutManager(this));
        rvSteps.setItemAnimator(null);
        rvSteps.setAdapter(stepAdapter);
    }

    private void setupListeners() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_save_top).setOnClickListener(v -> save());
        findViewById(R.id.btn_save).setOnClickListener(v -> save());

        cardPhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnRemovePhoto.setOnClickListener(v -> removePhoto());
        tvCategory.setOnClickListener(v -> showCategoryDialog());

        findViewById(R.id.btn_add_ingredient).setOnClickListener(v -> {
            int position = ingredientAdapter.addRow();
            tvIngredientsError.setVisibility(View.GONE);
            rvIngredients.post(() -> ingredientAdapter.requestFocusOnRow(rvIngredients, position));
        });
        findViewById(R.id.btn_add_step).setOnClickListener(v -> {
            int position = stepAdapter.addRow();
            rvSteps.post(() -> stepAdapter.requestFocusOnRow(rvSteps, position));
        });

        // Gõ vào ô đang báo lỗi thì bỏ viền đỏ
        watchToClearError(etName, tvNameError);
        watchToClearError(etCookTime, tvCookTimeError);
        watchToClearError(etServings, tvServingsError);
    }

    private void watchToClearError(EditText field, TextView errorView) {
        field.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextEdited(String text) {
                clearFieldError(field, errorView);
            }
        });
    }

    // ------------------------------------------------------------ Nạp dữ liệu

    private void startNewForm() {
        tvTitle.setText(R.string.recipe_add_title);
        etServings.setText("2");
        selectDifficulty(Recipe.DIFFICULTY_EASY);
        updateCategoryText();
        ingredientAdapter.addRow();
        stepAdapter.addRow();
        showPhoto();
    }

    private void loadForEditing(long recipeId) {
        editingRecipe = recipeDAO.getById(recipeId);
        if (editingRecipe == null) {
            Toast.makeText(this, R.string.recipe_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvTitle.setText(R.string.recipe_edit_title);

        etName.setText(editingRecipe.getName());
        etDescription.setText(editingRecipe.getDescription());
        etCookTime.setText(String.valueOf(editingRecipe.getCookTime()));
        etServings.setText(String.valueOf(editingRecipe.getServings()));
        selectDifficulty(editingRecipe.getDifficulty());
        selectedCategoryId = editingRecipe.getCategoryId();
        updateCategoryText();

        List<IngredientRowAdapter.Row> ingredientRows = new ArrayList<>();
        for (RecipeIngredient item : ingredientDAO.getByRecipe(recipeId)) {
            IngredientRowAdapter.Row row = new IngredientRowAdapter.Row();
            row.name = item.getIngredientName();
            row.quantity = ServingConverter.toInputString(item.getQuantity());
            row.unit = item.getUnit() == null ? "" : item.getUnit();
            ingredientRows.add(row);
        }
        if (ingredientRows.isEmpty()) {
            ingredientRows.add(new IngredientRowAdapter.Row());
        }
        ingredientAdapter.setRows(ingredientRows);

        List<StepRowAdapter.Row> stepRows = new ArrayList<>();
        for (Step step : stepDAO.getByRecipe(recipeId)) {
            StepRowAdapter.Row row = new StepRowAdapter.Row();
            row.content = step.getContent();
            row.timer = step.getTimerMinutes() > 0 ? String.valueOf(step.getTimerMinutes()) : "";
            stepRows.add(row);
        }
        if (stepRows.isEmpty()) {
            stepRows.add(new StepRowAdapter.Row());
        }
        stepAdapter.setRows(stepRows);

        originalImagePath = editingRecipe.getImagePath();
        boolean fileExists = originalImagePath != null && new File(originalImagePath).exists();
        imagePath = fileExists ? originalImagePath : null;
        showPhoto();
    }

    // ------------------------------------------------------------ Ảnh (A-05)

    private void onImagePicked(Uri uri) {
        if (uri == null) {
            return;     // người dùng thoát khỏi thư viện ảnh mà không chọn
        }
        String newPath = ImageUtils.copyToInternalStorage(this, uri);
        if (newPath == null) {
            Toast.makeText(this, R.string.recipe_photo_error, Toast.LENGTH_SHORT).show();
            return;
        }
        discardPendingImage();      // bỏ ảnh vừa chọn trước đó nhưng chưa lưu
        imagePath = newPath;
        showPhoto();
    }

    private void removePhoto() {
        discardPendingImage();
        imagePath = null;
        showPhoto();
    }

    /** Xóa file ảnh vừa copy nhưng chưa lưu. Không đụng vào ảnh gốc đang lưu trong CSDL. */
    private void discardPendingImage() {
        if (imagePath != null && !imagePath.equals(originalImagePath)) {
            ImageUtils.deleteFile(imagePath);
        }
    }

    /** Có ảnh thì hiện ảnh (cao 156dp), chưa có thì hiện khung "+ Thêm ảnh món ăn" (cao 100dp). */
    private void showPhoto() {
        boolean hasPhoto = imagePath != null && new File(imagePath).exists();

        ViewGroup.LayoutParams params = cardPhoto.getLayoutParams();
        params.height = dp(hasPhoto ? 156 : 100);
        cardPhoto.setLayoutParams(params);

        layoutPhotoPlaceholder.setVisibility(hasPhoto ? View.GONE : View.VISIBLE);
        ivPhoto.setVisibility(hasPhoto ? View.VISIBLE : View.GONE);
        btnRemovePhoto.setVisibility(hasPhoto ? View.VISIBLE : View.GONE);
        if (hasPhoto) {
            Glide.with(this).load(new File(imagePath)).into(ivPhoto);
        } else {
            Glide.with(this).clear(ivPhoto);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------------------ Danh mục và độ khó

    private void showCategoryDialog() {
        String[] names = new String[categories.size() + 1];
        names[0] = getString(R.string.recipe_uncategorized);
        int checked = 0;
        for (int i = 0; i < categories.size(); i++) {
            names[i + 1] = categories.get(i).getName();
            if (categories.get(i).getId() == selectedCategoryId) {
                checked = i + 1;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.recipe_category_pick)
                .setSingleChoiceItems(names, checked, (dialog, which) -> {
                    selectedCategoryId = which == 0 ? 0 : categories.get(which - 1).getId();
                    updateCategoryText();
                    dialog.dismiss();
                })
                .show();
    }

    private void updateCategoryText() {
        String name = null;
        for (Category category : categories) {
            if (category.getId() == selectedCategoryId) {
                name = category.getName();
            }
        }
        if (name == null) {
            tvCategory.setText(R.string.recipe_category_pick);
            tvCategory.setTextColor(ContextCompat.getColor(this, R.color.recipe_text_secondary));
        } else {
            tvCategory.setText(name);
            tvCategory.setTextColor(ContextCompat.getColor(this, R.color.recipe_text_primary));
        }
    }

    private int selectedDifficulty() {
        int checkedId = chipDifficulty.getCheckedChipId();
        if (checkedId == R.id.chip_medium) {
            return Recipe.DIFFICULTY_MEDIUM;
        }
        if (checkedId == R.id.chip_hard) {
            return Recipe.DIFFICULTY_HARD;
        }
        return Recipe.DIFFICULTY_EASY;
    }

    private void selectDifficulty(int difficulty) {
        switch (difficulty) {
            case Recipe.DIFFICULTY_MEDIUM:
                chipDifficulty.check(R.id.chip_medium);
                break;
            case Recipe.DIFFICULTY_HARD:
                chipDifficulty.check(R.id.chip_hard);
                break;
            default:
                chipDifficulty.check(R.id.chip_easy);
                break;
        }
    }

    // ------------------------------------------------------------ Kiểm tra dữ liệu nhập

    private void setFieldError(EditText field, TextView errorView, int messageRes) {
        field.setBackgroundResource(R.drawable.recipe_input_error_bg);
        errorView.setText(messageRes);
        errorView.setVisibility(View.VISIBLE);
    }

    private void clearFieldError(EditText field, TextView errorView) {
        field.setBackgroundResource(R.drawable.recipe_input_bg);
        errorView.setVisibility(View.GONE);
    }

    /**
     * Kiểm tra toàn bộ form, hiện lỗi ở từng ô sai và đưa con trỏ tới ô sai đầu tiên.
     * Dòng nguyên liệu/bước để trống hoàn toàn thì bỏ qua, không coi là lỗi.
     */
    private boolean validate() {
        boolean valid = true;
        View focusTarget = null;

        // --- Thông tin chung
        if (text(etName).isEmpty()) {
            setFieldError(etName, tvNameError, R.string.recipe_error_name);
            valid = false;
            focusTarget = etName;
        }
        int cookTime = parseInt(text(etCookTime));
        if (cookTime < 1 || cookTime > MAX_COOK_TIME) {
            setFieldError(etCookTime, tvCookTimeError, R.string.recipe_error_cook_time);
            valid = false;
            if (focusTarget == null) {
                focusTarget = etCookTime;
            }
        }
        int servings = parseInt(text(etServings));
        if (servings < 1 || servings > MAX_SERVINGS) {
            setFieldError(etServings, tvServingsError, R.string.recipe_error_servings);
            valid = false;
            if (focusTarget == null) {
                focusTarget = etServings;
            }
        }

        // --- Nguyên liệu: có tên, số lượng > 0, không trùng tên trong cùng công thức (A-06)
        int filledIngredients = 0;
        int firstBadIngredient = -1;
        Set<String> seenNames = new HashSet<>();
        List<IngredientRowAdapter.Row> ingredientRows = ingredientAdapter.getRows();
        for (int i = 0; i < ingredientRows.size(); i++) {
            IngredientRowAdapter.Row row = ingredientRows.get(i);
            row.nameError = null;
            row.quantityError = null;
            if (isBlank(row)) {
                continue;
            }
            filledIngredients++;
            String normalized = IngredientDAO.normalizeName(row.name);
            if (normalized.isEmpty()) {
                row.nameError = getString(R.string.recipe_error_ing_name);
            } else if (!seenNames.add(normalized.toLowerCase(Locale.ROOT))) {
                row.nameError = getString(R.string.recipe_error_ing_duplicate);
            }
            Double quantity = parseQuantity(row.quantity);
            if (quantity == null || quantity <= 0) {
                row.quantityError = getString(R.string.recipe_error_ing_quantity);
            }
            if ((row.nameError != null || row.quantityError != null) && firstBadIngredient < 0) {
                firstBadIngredient = i;
            }
        }
        ingredientAdapter.notifyDataSetChanged();       // vẽ lại để hiện lỗi
        tvIngredientsError.setVisibility(filledIngredients == 0 ? View.VISIBLE : View.GONE);
        boolean ingredientsInvalid = filledIngredients == 0 || firstBadIngredient >= 0;

        // --- Các bước: có nội dung, hẹn giờ (nếu có) từ 0 đến 600 phút
        int firstBadStep = -1;
        List<StepRowAdapter.Row> stepRows = stepAdapter.getRows();
        for (int i = 0; i < stepRows.size(); i++) {
            StepRowAdapter.Row row = stepRows.get(i);
            row.contentError = null;
            row.timerError = null;
            if (isBlank(row)) {
                continue;
            }
            if (row.content.trim().isEmpty()) {
                row.contentError = getString(R.string.recipe_error_step_content);
            }
            if (!row.timer.trim().isEmpty()) {
                int minutes = parseInt(row.timer);
                if (minutes < 0 || minutes > MAX_TIMER_MINUTES) {
                    row.timerError = getString(R.string.recipe_error_step_timer);
                }
            }
            if ((row.contentError != null || row.timerError != null) && firstBadStep < 0) {
                firstBadStep = i;
            }
        }
        stepAdapter.notifyDataSetChanged();

        if (ingredientsInvalid || firstBadStep >= 0) {
            valid = false;
        }
        if (valid) {
            return true;
        }

        Toast.makeText(this, R.string.recipe_check_errors, Toast.LENGTH_SHORT).show();
        if (focusTarget != null) {
            focusTarget.requestFocus();
        } else if (ingredientsInvalid) {
            final int position = Math.max(firstBadIngredient, 0);
            rvIngredients.post(() -> ingredientAdapter.requestFocusOnRow(rvIngredients, position));
        } else {
            final int position = firstBadStep;
            rvSteps.post(() -> stepAdapter.requestFocusOnRow(rvSteps, position));
        }
        return false;
    }

    private static boolean isBlank(IngredientRowAdapter.Row row) {
        return row.name.trim().isEmpty() && row.quantity.trim().isEmpty() && row.unit.trim().isEmpty();
    }

    private static boolean isBlank(StepRowAdapter.Row row) {
        return row.content.trim().isEmpty() && row.timer.trim().isEmpty();
    }

    private static String text(EditText field) {
        return field.getText().toString().trim();
    }

    /** Trả về -1 nếu không phải số nguyên hợp lệ. */
    private static int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Chấp nhận cả "0.5" và "0,5". Trả về null nếu không hợp lệ. */
    private static Double parseQuantity(String value) {
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ------------------------------------------------------------ Lưu

    private void save() {
        if (!validate()) {
            return;
        }

        Recipe recipe = editingRecipe != null ? editingRecipe : new Recipe();
        String description = text(etDescription);
        recipe.setName(text(etName));
        recipe.setDescription(description.isEmpty() ? null : description);
        recipe.setImagePath(imagePath);
        recipe.setCookTime(parseInt(text(etCookTime)));
        recipe.setServings(parseInt(text(etServings)));
        recipe.setDifficulty(selectedDifficulty());
        recipe.setCategoryId(selectedCategoryId);

        List<RecipeIngredient> items = new ArrayList<>();
        for (IngredientRowAdapter.Row row : ingredientAdapter.getRows()) {
            if (isBlank(row)) {
                continue;
            }
            String unit = row.unit.trim();
            items.add(new RecipeIngredient(IngredientDAO.normalizeName(row.name),
                    parseQuantity(row.quantity), unit.isEmpty() ? null : unit));
        }

        List<Step> steps = new ArrayList<>();
        for (StepRowAdapter.Row row : stepAdapter.getRows()) {
            if (isBlank(row)) {
                continue;
            }
            int minutes = row.timer.trim().isEmpty() ? 0 : parseInt(row.timer);
            steps.add(new Step(row.content.trim(), minutes));
        }

        try {
            if (editingRecipe != null) {
                recipeDAO.updateFull(recipe, items, steps);
            } else {
                recipeDAO.insertFull(recipe, items, steps);
            }
        } catch (SQLException | IllegalArgumentException e) {
            Toast.makeText(this, R.string.recipe_save_error, Toast.LENGTH_LONG).show();
            return;
        }

        // Lưu thành công: nếu đã đổi hoặc bỏ ảnh thì xóa file ảnh cũ
        if (originalImagePath != null && !originalImagePath.equals(imagePath)) {
            ImageUtils.deleteFile(originalImagePath);
        }
        saved = true;
        Toast.makeText(this, R.string.recipe_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}