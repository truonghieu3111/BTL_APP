package com.example.cookbook.ui.recipe;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.adapter.RecipeAdapter;
import com.example.cookbook.database.CategoryDAO;
import com.example.cookbook.database.RecipeDAO;
import com.example.cookbook.model.Category;
import com.example.cookbook.model.Recipe;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

/** [A] Trang chủ (tab Công thức): danh sách, tìm kiếm, lọc theo danh mục. */
public class HomeFragment extends Fragment {

    private RecipeDAO recipeDAO;
    private CategoryDAO categoryDAO;
    private RecipeAdapter adapter;

    private EditText etSearch;
    private ChipGroup chipGroup;
    private TextView tvSectionTitle;
    private TextView tvEmpty;

    /** 0 = tất cả danh mục. */
    private long selectedCategoryId = 0;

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
        tvSectionTitle = view.findViewById(R.id.tv_section_title);
        tvEmpty = view.findViewById(R.id.tv_empty);

        setupRecyclerView(view);
        buildCategoryChips();
        setupSearch();
        setupClickListeners(view);
    }

    /** Nạp lại danh sách mỗi khi quay về màn hình này (sau khi thêm/sửa/xóa công thức). */
    @Override
    public void onResume() {
        super.onResume();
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

    /** Chip "Tất cả" + mỗi danh mục trong CSDL một chip. */
    private void buildCategoryChips() {
        chipGroup.removeAllViews();
        addChip(getString(R.string.recipe_category_all), 0, true);
        for (Category category : categoryDAO.getAll()) {
            addChip(category.getName(), category.getId(), false);
        }
        // Gắn listener SAU khi thêm chip để việc chọn sẵn "Tất cả" không kích hoạt tải dữ liệu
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
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadRecipes();
            }

            @Override
            public void afterTextChanged(Editable s) {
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
        root.findViewById(R.id.btn_search).setOnClickListener(v -> focusSearchField());

        // TODO(A): mở màn hình Yêu thích (làm ở bước A-11)
        root.findViewById(R.id.btn_open_favorites).setOnClickListener(v -> showComingSoon());

        // TODO(A): mở bottom sheet lọc độ khó và thời gian nấu (làm ở bước A-08)
        root.findViewById(R.id.btn_filter).setOnClickListener(v -> showComingSoon());
    }

    private void focusSearchField() {
        etSearch.requestFocus();
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void showComingSoon() {
        Toast.makeText(requireContext(), R.string.recipe_coming_soon, Toast.LENGTH_SHORT).show();
    }

    // ------------------------------------------------------------ Tải dữ liệu

    /** Đọc từ khóa và danh mục đang chọn, hỏi RecipeDAO rồi cập nhật danh sách. */
    private void loadRecipes() {
        String keyword = etSearch.getText().toString();
        List<Recipe> recipes = recipeDAO.search(keyword, selectedCategoryId, 0, 0);
        adapter.setItems(recipes);
        tvSectionTitle.setText(getString(R.string.recipe_section_format, recipes.size()));
        tvEmpty.setVisibility(recipes.isEmpty() ? View.VISIBLE : View.GONE);
    }
}