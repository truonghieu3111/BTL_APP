package com.example.cookbook.ui.meal;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cookbook.R;
import com.example.cookbook.database.CategoryDAO;
import com.example.cookbook.database.MealPlanDAO;
import com.example.cookbook.database.RecipeDAO;
import com.example.cookbook.model.Category;
import com.example.cookbook.model.MealPlan;
import com.example.cookbook.model.Recipe;
import com.example.cookbook.utils.DateUtils;
import com.example.cookbook.utils.ImageUtils;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** [B] Chọn một công thức và số người ăn để thêm vào một bữa (màn 07). */
public class PickRecipeActivity extends AppCompatActivity {

    public static final String EXTRA_DATE = "date";            // yyyy-MM-dd
    public static final String EXTRA_MEAL_TYPE = "meal_type";  // breakfast | lunch | dinner

    private static final int MIN_SERVINGS = 1;
    private static final int MAX_SERVINGS = 20;
    private static final String STATE_SERVINGS = "servings";
    private static final String STATE_CATEGORY_ID = "category_id";
    private static final String STATE_RECIPE_ID = "recipe_id";

    private RecipeDAO recipeDao;
    private MealPlanDAO mealDao;
    private String date;
    private String mealType;
    private int servings = 2;
    private long selectedCategoryId = 0;
    private long selectedRecipeId = -1;
    private String currentKeyword = "";
    private Recipe selectedRecipe;

    private TextView tvServings, tvEmpty;
    private LinearLayout llCategories;
    private RecipeListAdapter adapter;
    private final List<CategoryChip> categoryChips = new ArrayList<>();

    private static class CategoryChip {
        final long id;
        final TextView view;

        CategoryChip(long id, TextView view) {
            this.id = id;
            this.view = view;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_meal_pick_recipe);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.pick_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        date = getIntent().getStringExtra(EXTRA_DATE);
        mealType = getIntent().getStringExtra(EXTRA_MEAL_TYPE);
        LocalDate parsedDate;
        try {
            parsedDate = date == null ? null : LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            parsedDate = null;
        }
        if (parsedDate == null || mealType == null) {   // mở sai cách, thiếu dữ liệu
            finish();
            return;
        }
        recipeDao = new RecipeDAO(this);
        mealDao = new MealPlanDAO(this);

        if (savedInstanceState != null) {
            servings = savedInstanceState.getInt(STATE_SERVINGS, 2);
            selectedCategoryId = savedInstanceState.getLong(STATE_CATEGORY_ID, 0);
            selectedRecipeId = savedInstanceState.getLong(STATE_RECIPE_ID, -1);
            if (selectedRecipeId > 0) {
                selectedRecipe = recipeDao.getById(selectedRecipeId);
            }
        }

        findViewById(R.id.btn_pick_back).setOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.tv_pick_title)).setText(getString(R.string.meal_pick_subtitle,
                getString(mealTitleRes(mealType)),
                DateUtils.formatFull(parsedDate)));

        tvServings = findViewById(R.id.tv_pick_servings);
        tvEmpty = findViewById(R.id.tv_pick_empty);
        llCategories = findViewById(R.id.ll_pick_categories);
        showServings();

        findViewById(R.id.btn_pick_minus).setOnClickListener(v -> {
            if (servings > MIN_SERVINGS) {
                servings--;
                showServings();
            }
        });
        findViewById(R.id.btn_pick_plus).setOnClickListener(v -> {
            if (servings < MAX_SERVINGS) {
                servings++;
                showServings();
            }
        });
        findViewById(R.id.btn_pick_confirm).setOnClickListener(v -> confirmAdd());

        adapter = new RecipeListAdapter(recipe -> {
            selectedRecipe = recipe;
            selectedRecipeId = recipe.getId();
            adapter.setSelectedId(selectedRecipeId);
        });
        if (selectedRecipeId > 0) {
            adapter.setSelectedId(selectedRecipeId);
        }
        RecyclerView rv = findViewById(R.id.rv_pick_recipes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        buildCategoryChips();

        EditText etSearch = findViewById(R.id.et_pick_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                currentKeyword = s.toString();
                load();
            }
        });
        load();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SERVINGS, servings);
        outState.putLong(STATE_CATEGORY_ID, selectedCategoryId);
        outState.putLong(STATE_RECIPE_ID, selectedRecipeId);
    }

    private void buildCategoryChips() {
        llCategories.removeAllViews();
        categoryChips.clear();
        addChip(0, getString(R.string.meal_pick_all));
        for (Category cat : new CategoryDAO(this).getAll()) {
            addChip(cat.getId(), cat.getName());
        }
        styleChips();
    }

    private void addChip(long categoryId, String label) {
        TextView chip = new TextView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        if (!categoryChips.isEmpty()) {
            lp.setMarginStart(dp(8));
        }
        chip.setLayoutParams(lp);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(16), 0, dp(16), 0);
        chip.setText(label);
        chip.setTextSize(14);
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setOnClickListener(v -> {
            selectedCategoryId = categoryId;
            styleChips();
            load();
        });
        llCategories.addView(chip);
        categoryChips.add(new CategoryChip(categoryId, chip));
    }

    private void styleChips() {
        int activeText = ContextCompat.getColor(this, R.color.recipe_on_primary_container);
        int inactiveText = ContextCompat.getColor(this, R.color.recipe_text_secondary);
        for (CategoryChip c : categoryChips) {
            boolean selected = c.id == selectedCategoryId;
            c.view.setBackgroundResource(selected
                    ? R.drawable.recipe_chip_primary_bg : R.drawable.recipe_chip_neutral_bg);
            c.view.setTextColor(selected ? activeText : inactiveText);
            c.view.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void load() {
        // RecipeDAO.search của A đã bỏ dấu tiếng Việt khi so khớp tên
        List<Recipe> recipes = recipeDao.search(currentKeyword, selectedCategoryId, 0, 0);
        adapter.setItems(recipes);
        tvEmpty.setVisibility(recipes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void confirmAdd() {
        if (selectedRecipe == null) {
            Toast.makeText(this, R.string.meal_pick_choose_first, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            mealDao.insert(selectedRecipe.getId(), date, mealType, servings);
        } catch (Exception e) {
            Toast.makeText(this, R.string.meal_pick_error, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, getString(R.string.meal_pick_added, selectedRecipe.getName()), Toast.LENGTH_SHORT).show();
        finish();   // DayPageFragment tự tải lại trong onResume
    }

    private void showServings() {
        tvServings.setText(String.valueOf(servings));
    }

    private static int mealTitleRes(String type) {
        switch (type) {
            case MealPlan.TYPE_BREAKFAST: return R.string.meal_breakfast;
            case MealPlan.TYPE_LUNCH:     return R.string.meal_lunch;
            default:                      return R.string.meal_dinner;
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // ---------------------------------------------------------------- Adapter

    private static class RecipeListAdapter extends RecyclerView.Adapter<RecipeListAdapter.VH> {

        interface OnPick {
            void onPick(Recipe recipe);
        }

        private final List<Recipe> items = new ArrayList<>();
        private final OnPick onPick;
        private long selectedId = -1;

        RecipeListAdapter(OnPick onPick) {
            this.onPick = onPick;
        }

        void setItems(List<Recipe> newItems) {
            items.clear();
            items.addAll(newItems);
            notifyDataSetChanged();
        }

        void setSelectedId(long id) {
            selectedId = id;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_meal_pick_recipe, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            Recipe r = items.get(position);
            Context ctx = h.itemView.getContext();
            h.tvName.setText(r.getName());
            h.tvInfo.setText(ctx.getString(R.string.meal_pick_info, r.getCookTime(), r.getServings()));

            String path = r.getImagePath();
            if (path != null && !path.isEmpty()) {
                h.ivImage.setBackgroundResource(R.drawable.recipe_image_bg);
                h.ivImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Glide.with(ctx).load(new File(path)).into(h.ivImage);
            } else {
                Glide.with(ctx).clear(h.ivImage);
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(ImageUtils.placeholderBgColor(r.getCategoryId()));
                bg.setCornerRadius(12 * ctx.getResources().getDisplayMetrics().density);
                h.ivImage.setBackground(bg);
                h.ivImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                h.ivImage.setImageResource(ImageUtils.placeholderRes(r.getCategoryId()));
            }

            boolean selected = r.getId() == selectedId;
            h.itemView.setBackgroundResource(selected
                    ? R.drawable.meal_card_selected_bg : R.drawable.recipe_card_bg);
            if (selected) {
                h.tvBadge.setText(R.string.meal_pick_selected_badge);
                h.tvBadge.setBackgroundResource(R.drawable.recipe_chip_primary_bg);
                h.tvBadge.setTextColor(ContextCompat.getColor(ctx, R.color.recipe_on_primary_container));
            } else {
                h.tvBadge.setText(difficultyRes(r.getDifficulty()));
                h.tvBadge.setBackgroundResource(R.drawable.recipe_badge_bg);
                h.tvBadge.setTextColor(ContextCompat.getColor(ctx, R.color.recipe_badge_text));
            }
            h.itemView.setOnClickListener(v -> onPick.onPick(r));
        }

        private static int difficultyRes(int difficulty) {
            switch (difficulty) {
                case Recipe.DIFFICULTY_MEDIUM: return R.string.recipe_difficulty_medium;
                case Recipe.DIFFICULTY_HARD:   return R.string.recipe_difficulty_hard;
                default:                       return R.string.recipe_difficulty_easy;
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final ImageView ivImage;
            final TextView tvName, tvInfo, tvBadge;

            VH(@NonNull View v) {
                super(v);
                ivImage = v.findViewById(R.id.iv_pick_image);
                ivImage.setClipToOutline(true);
                tvName = v.findViewById(R.id.tv_pick_name);
                tvInfo = v.findViewById(R.id.tv_pick_info);
                tvBadge = v.findViewById(R.id.tv_pick_badge);
            }
        }
    }
}
