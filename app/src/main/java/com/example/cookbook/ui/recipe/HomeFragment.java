package com.example.cookbook.ui.recipe;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.adapter.RecipeAdapter;
import com.example.cookbook.database.CategoryDAO;
import com.example.cookbook.database.RecipeDAO;
import com.example.cookbook.model.Category;
import com.example.cookbook.model.Recipe;
import com.example.cookbook.utils.KeyboardUtils;
import com.example.cookbook.utils.SimpleTextWatcher;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/** [A] Trang chủ (tab Công thức): danh sách, tìm kiếm, lọc theo danh mục, độ khó, thời gian nấu. */
public class HomeFragment extends Fragment {

    private RecipeDAO recipeDAO;
    private CategoryDAO categoryDAO;
    private RecipeAdapter adapter;

    private EditText etSearch;
    private ChipGroup chipGroup;
    private ImageView btnFilter;
    private TextView tvSectionTitle;
    private TextView tvEmpty;

    /** Các điều kiện lọc đang áp dụng. 0 = không lọc. */
    private long selectedCategoryId = 0;
    private int filterDifficulty = 0;
    private int filterMaxCookTime = 0;

    /** Dấu vết danh sách danh mục lần dựng chip gần nhất, để biết khi nào cần dựng lại. */
    private String categorySignature;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recipeDAO = new RecipeDAO(requireContext());
        categoryDAO = new CategoryDAO(requireContext());

        etSearch = view.findViewById(R.id.et_search);
        chipGroup = view.findViewById(R.id.chip_group_category);
        btnFilter = view.findViewById(R.id.btn_filter);
        tvSectionTitle = view.findViewById(R.id.tv_section_title);
        tvEmpty = view.findViewById(R.id.tv_empty);

        setupRecyclerView(view);
        setupSearch();
        setupClickListeners(view);
        updateFilterButton();
    }

    /** Quay lại màn hình này (sau khi thêm/sửa công thức hay đổi danh mục) thì nạp lại. */
    @Override
    public void onResume() {
        super.onResume();
        refreshCategoryChipsIfChanged();
        loadRecipes();
    }

    // ------------------------------------------------------------ Dựng giao diện

    private void setupRecyclerView(View root) {
        RecyclerView rv = root.findViewById(R.id.rv_recipes);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new RecipeAdapter(recipe -> {
            Intent intent = new Intent(requireContext(), RecipeDetailActivity.class);
            intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipe.getId());
            startActivity(intent);
        });
        rv.setAdapter(adapter);
    }

    /**
     * Chỉ dựng lại chip khi danh sách danh mục thật sự đổi (thêm, đổi tên, xóa ở màn hình Danh mục).
     * Nếu danh mục đang lọc đã bị xóa thì quay về "Tất cả".
     */
    private void refreshCategoryChipsIfChanged() {
        List<Category> categories = categoryDAO.getAll();
        StringBuilder signature = new StringBuilder();
        boolean selectedStillExists = selectedCategoryId == 0;
        for (Category category : categories) {
            signature.append(category.getId()).append(':').append(category.getName()).append(';');
            if (category.getId() == selectedCategoryId) {
                selectedStillExists = true;
            }
        }
        String newSignature = signature.toString();
        if (newSignature.equals(categorySignature)) {
            return;
        }
        categorySignature = newSignature;
        if (!selectedStillExists) {
            selectedCategoryId = 0;
        }
        buildCategoryChips(categories);
    }

    /** Chip "Tất cả" + mỗi danh mục trong CSDL một chip. */
    private void buildCategoryChips(List<Category> categories) {
        chipGroup.setOnCheckedStateChangeListener(null);
        chipGroup.removeAllViews();
        addChip(getString(R.string.recipe_category_all), 0, selectedCategoryId == 0);
        for (Category category : categories) {
            addChip(category.getName(), category.getId(), category.getId() == selectedCategoryId);
        }
        // Gắn listener SAU khi thêm chip để việc chọn sẵn chip không kích hoạt tải dữ liệu
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                return;
            }
            Chip chip = group.findViewById(checkedIds.get(0));
            selectedCategoryId = (Long) chip.getTag();
            loadRecipes();
        });
    }

    private void addChip(String text, long categoryId, boolean checked) {
        float density = getResources().getDisplayMetrics().density;
        Chip chip = new Chip(requireContext());
        chip.setId(View.generateViewId());
        chip.setText(text);
        chip.setTag(categoryId);                 // nhớ id danh mục để lọc
        chip.setCheckable(true);
        chip.setChecked(checked);
        chip.setCheckedIconVisible(false);
        chip.setChipBackgroundColorResource(R.color.recipe_chip_bg);
        chip.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.recipe_chip_text));
        chip.setChipStrokeWidth(0f);
        chip.setChipCornerRadius(density * 8f);
        chip.setChipMinHeight(density * 40f);    // chip cao 40dp như thiết kế
        chipGroup.addView(chip);
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextEdited(String text) {
                loadRecipes();
            }
        });
    }

    private void setupClickListeners(View root) {
        // Thêm công thức mới
        root.findViewById(R.id.fab_add_recipe).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), RecipeEditActivity.class)));

        // Thẻ "Hôm nay, mình nấu gì?" mở màn hình Tìm theo nguyên liệu
        root.findViewById(R.id.card_hero).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), FindByIngredientActivity.class)));

        // Icon kính lúp ở thanh tiêu đề: đưa con trỏ vào ô tìm kiếm và mở bàn phím
        root.findViewById(R.id.btn_search).setOnClickListener(v -> KeyboardUtils.focusAndShow(etSearch));

        // Nút tim ở thanh tiêu đề: mở danh sách Yêu thích
        root.findViewById(R.id.btn_open_favorites).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), FavoriteActivity.class)));

        // Bộ lọc độ khó và thời gian nấu
        btnFilter.setOnClickListener(v -> showFilterSheet());

        // TẠM THỜI (A-07): nhấn giữ tiêu đề "Công thức" để mở Quản lý danh mục.
        // Theo thiết kế, lối vào chính thức nằm ở Cài đặt > Quản lý danh mục (phần của B).
        // Khi B đã nối xong thì xóa đoạn này (xem hướng dẫn ghép A-09).
        root.findViewById(R.id.tv_home_title).setOnLongClickListener(v -> {
            startActivity(new Intent(requireContext(), CategoryManageActivity.class));
            return true;
        });
    }

    // ------------------------------------------------------------ Bộ lọc (A-08)

    private void showFilterSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.sheet_recipe_filter, null);
        ChipGroup groupDifficulty = view.findViewById(R.id.chip_group_filter_difficulty);
        ChipGroup groupTime = view.findViewById(R.id.chip_group_filter_time);

        // Hiện sẵn các lựa chọn đang áp dụng
        groupDifficulty.check(chipForDifficulty(filterDifficulty));
        groupTime.check(chipForTime(filterMaxCookTime));

        view.findViewById(R.id.btn_filter_reset).setOnClickListener(v -> {
            groupDifficulty.check(R.id.chip_diff_all);
            groupTime.check(R.id.chip_time_all);
        });
        view.findViewById(R.id.btn_filter_apply).setOnClickListener(v -> {
            filterDifficulty = difficultyFromChip(groupDifficulty.getCheckedChipId());
            filterMaxCookTime = timeFromChip(groupTime.getCheckedChipId());
            updateFilterButton();
            loadRecipes();
            dialog.dismiss();
        });

        dialog.setContentView(view);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.show();
    }

    private int chipForDifficulty(int difficulty) {
        switch (difficulty) {
            case Recipe.DIFFICULTY_EASY:
                return R.id.chip_diff_easy;
            case Recipe.DIFFICULTY_MEDIUM:
                return R.id.chip_diff_medium;
            case Recipe.DIFFICULTY_HARD:
                return R.id.chip_diff_hard;
            default:
                return R.id.chip_diff_all;
        }
    }

    private int difficultyFromChip(int chipId) {
        if (chipId == R.id.chip_diff_easy) {
            return Recipe.DIFFICULTY_EASY;
        }
        if (chipId == R.id.chip_diff_medium) {
            return Recipe.DIFFICULTY_MEDIUM;
        }
        if (chipId == R.id.chip_diff_hard) {
            return Recipe.DIFFICULTY_HARD;
        }
        return 0;
    }

    private int chipForTime(int maxMinutes) {
        switch (maxMinutes) {
            case 15:
                return R.id.chip_time_15;
            case 30:
                return R.id.chip_time_30;
            case 60:
                return R.id.chip_time_60;
            default:
                return R.id.chip_time_all;
        }
    }

    private int timeFromChip(int chipId) {
        if (chipId == R.id.chip_time_15) {
            return 15;
        }
        if (chipId == R.id.chip_time_30) {
            return 30;
        }
        if (chipId == R.id.chip_time_60) {
            return 60;
        }
        return 0;
    }

    /** Có bộ lọc đang bật thì nút chuyển sang nền cam đậm, biểu tượng trắng để người dùng biết. */
    private void updateFilterButton() {
        boolean active = filterDifficulty != 0 || filterMaxCookTime != 0;
        btnFilter.setBackgroundResource(active
                ? R.drawable.recipe_filter_btn_active_bg : R.drawable.recipe_filter_btn_bg);
        Context context = requireContext();
        int tint = active ? android.R.color.white : R.color.recipe_primary;
        ImageViewCompat.setImageTintList(btnFilter,
                ColorStateList.valueOf(ContextCompat.getColor(context, tint)));
    }

    // ------------------------------------------------------------ Tải dữ liệu

    /** Đọc từ khóa và các bộ lọc đang chọn, hỏi RecipeDAO rồi cập nhật danh sách. */
    private void loadRecipes() {
        String keyword = etSearch.getText().toString();
        List<Recipe> recipes = recipeDAO.search(
                keyword, selectedCategoryId, filterDifficulty, filterMaxCookTime);
        adapter.setItems(recipes);
        tvSectionTitle.setText(getString(R.string.recipe_section_format, recipes.size()));
        tvEmpty.setVisibility(recipes.isEmpty() ? View.VISIBLE : View.GONE);
    }
}