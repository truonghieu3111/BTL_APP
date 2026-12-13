package com.example.cookbook.ui.recipe;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AutoCompleteTextView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.adapter.AccentInsensitiveAdapter;
import com.example.cookbook.adapter.RecipeMatchAdapter;
import com.example.cookbook.database.IngredientDAO;
import com.example.cookbook.database.RecipeDAO;
import com.example.cookbook.model.Ingredient;
import com.example.cookbook.model.RecipeMatch;
import com.example.cookbook.utils.VietnameseUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * [A] Tìm theo nguyên liệu: chọn các nguyên liệu đang có, app gợi ý món nấu được.
 * - "Khớp nhiều nhất": món có ít nhất 1 nguyên liệu đã chọn, món khớp nhiều đứng trước.
 * - "Khớp tất cả": món có đủ mọi nguyên liệu đã chọn.
 */
public class FindByIngredientActivity extends AppCompatActivity {

    private static final int MENU_CLEAR = 1;

    private RecipeDAO recipeDAO;
    private IngredientDAO ingredientDAO;

    /** Nguyên liệu đã chọn, giữ đúng thứ tự người dùng chọn. */
    private final Map<Long, Ingredient> selected = new LinkedHashMap<>();
    /** Tra nguyên liệu theo tên đã bỏ dấu và theo id. */
    private final Map<String, Ingredient> ingredientsByName = new HashMap<>();
    private final Map<Long, Ingredient> ingredientsById = new HashMap<>();

    private AutoCompleteTextView etIngredient;
    private ChipGroup chipGroupSelected;
    private ChipGroup chipGroupMode;
    private TextView tvResultsTitle;
    private RecyclerView rvMatches;
    private TextView tvMessage;
    private RecipeMatchAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_by_ingredient);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.find_root), (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return windowInsets;
        });

        recipeDAO = new RecipeDAO(this);
        ingredientDAO = new IngredientDAO(this);

        etIngredient = findViewById(R.id.et_ingredient);
        chipGroupSelected = findViewById(R.id.chip_group_selected);
        chipGroupMode = findViewById(R.id.chip_group_mode);
        tvResultsTitle = findViewById(R.id.tv_results_title);
        rvMatches = findViewById(R.id.rv_matches);
        tvMessage = findViewById(R.id.tv_find_message);

        setupSuggestions();

        rvMatches.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeMatchAdapter(match -> {
            Intent intent = new Intent(this, RecipeDetailActivity.class);
            intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, match.getRecipe().getId());
            startActivity(intent);
        });
        rvMatches.setAdapter(adapter);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_menu).setOnClickListener(this::showMenu);
        findViewById(R.id.btn_from_pantry).setOnClickListener(v -> addFromPantry());
        chipGroupMode.setOnCheckedStateChangeListener((group, checkedIds) -> refreshResults());

        refreshResults();
    }

    // ------------------------------------------------------------ Chọn nguyên liệu

    /** Nạp tên nguyên liệu làm gợi ý (không cần gõ dấu) và xử lý khi người dùng chọn hoặc nhấn Xong. */
    private void setupSuggestions() {
        List<String> names = new ArrayList<>();
        for (Ingredient ingredient : ingredientDAO.getAll()) {
            names.add(ingredient.getName());
            ingredientsByName.put(VietnameseUtils.normalizeForSearch(ingredient.getName()), ingredient);
            ingredientsById.put(ingredient.getId(), ingredient);
        }
        etIngredient.setAdapter(new AccentInsensitiveAdapter(this, names));
        etIngredient.setThreshold(1);

        // Chọn một dòng trong danh sách gợi ý
        etIngredient.setOnItemClickListener((parent, view, position, id) -> {
            String name = (String) parent.getItemAtPosition(position);
            Ingredient ingredient = ingredientsByName.get(VietnameseUtils.normalizeForSearch(name));
            if (ingredient != null && addIngredient(ingredient)) {
                refreshResults();
            }
            etIngredient.setText("", false);
        });

        // Gõ đủ tên rồi nhấn Xong trên bàn phím
        etIngredient.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                addTypedIngredient();
                return true;
            }
            return false;
        });
    }

    private void addTypedIngredient() {
        String typed = etIngredient.getText().toString().trim();
        if (typed.isEmpty()) {
            return;
        }
        etIngredient.dismissDropDown();
        Ingredient ingredient = ingredientsByName.get(VietnameseUtils.normalizeForSearch(typed));
        if (ingredient == null) {
            Toast.makeText(this, getString(R.string.recipe_find_not_found, typed), Toast.LENGTH_SHORT).show();
            return;
        }
        if (addIngredient(ingredient)) {
            refreshResults();
        }
        etIngredient.setText("", false);
    }

    /** Thêm vào danh sách đã chọn và hiện một chip. Trả về false nếu nguyên liệu đã được chọn rồi. */
    private boolean addIngredient(Ingredient ingredient) {
        if (selected.containsKey(ingredient.getId())) {
            return false;
        }
        selected.put(ingredient.getId(), ingredient);

        float density = getResources().getDisplayMetrics().density;
        int textColor = ContextCompat.getColor(this, R.color.recipe_on_primary_container);
        Chip chip = new Chip(this);
        chip.setText(ingredient.getName());
        chip.setCloseIconVisible(true);
        chip.setCloseIconTint(ColorStateList.valueOf(textColor));
        chip.setChipBackgroundColorResource(R.color.recipe_primary_container);
        chip.setTextColor(textColor);
        chip.setChipStrokeWidth(0f);
        chip.setChipCornerRadius(density * 8f);
        chip.setChipMinHeight(density * 40f);
        chip.setOnCloseIconClickListener(v -> {
            selected.remove(ingredient.getId());
            chipGroupSelected.removeView(chip);
            refreshResults();
        });
        chipGroupSelected.addView(chip);
        return true;
    }

    /**
     * Lấy các nguyên liệu đang có trong tủ lạnh (chưa hết hạn) làm nguyên liệu đã chọn.
     * Dữ liệu tủ lạnh do phần Tủ lạnh ghi vào bảng Pantry.
     */
    private void addFromPantry() {
        List<Long> pantryIds = ingredientDAO.getPantryIngredientIds();
        if (pantryIds.isEmpty()) {
            Toast.makeText(this, R.string.recipe_find_pantry_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        int added = 0;
        for (long id : pantryIds) {
            Ingredient ingredient = ingredientsById.get(id);
            if (ingredient != null && addIngredient(ingredient)) {
                added++;
            }
        }
        if (added > 0) {
            Toast.makeText(this, getString(R.string.recipe_find_pantry_added, added), Toast.LENGTH_SHORT).show();
        }
        refreshResults();
    }

    private void clearSelection() {
        selected.clear();
        chipGroupSelected.removeAllViews();
        refreshResults();
    }

    private void showMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, MENU_CLEAR, 0, R.string.recipe_find_menu_clear);
        popup.setOnMenuItemClickListener(item -> {
            clearSelection();
            return true;
        });
        popup.show();
    }

    // ------------------------------------------------------------ Kết quả

    /** Hỏi RecipeDAO các món phù hợp với nguyên liệu đã chọn rồi cập nhật danh sách. */
    private void refreshResults() {
        if (selected.isEmpty()) {
            showMessage(R.string.recipe_find_empty, false);
            return;
        }
        boolean requireAll = chipGroupMode.getCheckedChipId() == R.id.chip_mode_all;
        List<RecipeMatch> matches = recipeDAO.findByIngredients(new ArrayList<>(selected.keySet()), requireAll);
        if (matches.isEmpty()) {
            showMessage(R.string.recipe_find_no_result, true);
            return;
        }
        adapter.setItems(matches);
        tvResultsTitle.setVisibility(View.VISIBLE);
        rvMatches.setVisibility(View.VISIBLE);
        tvMessage.setVisibility(View.GONE);
    }

    /** Hiện một dòng thông báo thay cho danh sách (chưa chọn gì, hoặc không có món phù hợp). */
    private void showMessage(int messageRes, boolean showTitle) {
        adapter.setItems(new ArrayList<>());
        tvResultsTitle.setVisibility(showTitle ? View.VISIBLE : View.GONE);
        rvMatches.setVisibility(View.GONE);
        tvMessage.setText(messageRes);
        tvMessage.setVisibility(View.VISIBLE);
    }
}