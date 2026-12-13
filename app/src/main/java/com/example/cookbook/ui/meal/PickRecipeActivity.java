package com.example.cookbook.ui.meal;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.database.MealPlanDAO;
import com.example.cookbook.database.RecipeDAO;
import com.example.cookbook.model.MealPlan;
import com.example.cookbook.model.Recipe;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** [B] Chọn một công thức và số người ăn để thêm vào một bữa của một ngày. */
public class PickRecipeActivity extends AppCompatActivity {

    public static final String EXTRA_DATE = "date";            // yyyy-MM-dd
    public static final String EXTRA_MEAL_TYPE = "meal_type";  // breakfast | lunch | dinner

    private static final int MIN_SERVINGS = 1;
    private static final int MAX_SERVINGS = 20;

    private RecipeDAO recipeDao;
    private MealPlanDAO mealDao;
    private String date;
    private String mealType;
    private int servings = 2;

    private TextView tvServings, tvEmpty;
    private RecipeListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_meal_pick_recipe);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.pick_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left + dp(16), bars.top + dp(16), bars.right + dp(16), bars.bottom + dp(16));
            return insets;
        });

        date = getIntent().getStringExtra(EXTRA_DATE);
        mealType = getIntent().getStringExtra(EXTRA_MEAL_TYPE);
        if (date == null || mealType == null) {   // mở sai cách, thiếu dữ liệu
            finish();
            return;
        }
        recipeDao = new RecipeDAO(this);
        mealDao = new MealPlanDAO(this);

        ((TextView) findViewById(R.id.tv_pick_title)).setText(getString(R.string.meal_pick_title,
                getString(mealTitleRes(mealType)),
                LocalDate.parse(date).format(DateTimeFormatter.ofPattern("dd/MM"))));

        tvServings = findViewById(R.id.tv_pick_servings);
        tvEmpty = findViewById(R.id.tv_pick_empty);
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

        adapter = new RecipeListAdapter(this::addToMealPlan);
        RecyclerView rv = findViewById(R.id.rv_pick_recipes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.et_pick_search);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { load(s.toString()); }
        });
        load("");
    }

    private void load(String keyword) {
        // RecipeDAO.search của A đã bỏ dấu tiếng Việt khi so khớp tên
        List<Recipe> recipes = recipeDao.search(keyword, 0, 0, 0);
        adapter.setItems(recipes);
        tvEmpty.setVisibility(recipes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void addToMealPlan(Recipe recipe) {
        mealDao.insert(recipe.getId(), date, mealType, servings);
        Toast.makeText(this, getString(R.string.meal_pick_added, recipe.getName()), Toast.LENGTH_SHORT).show();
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

        RecipeListAdapter(OnPick onPick) {
            this.onPick = onPick;
        }

        void setItems(List<Recipe> newItems) {
            items.clear();
            items.addAll(newItems);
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
            h.tvName.setText(r.getName());
            h.tvInfo.setText(h.itemView.getContext().getString(
                    R.string.meal_pick_info, r.getCookTime(), r.getServings()));
            h.itemView.setOnClickListener(v -> onPick.onPick(r));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class VH extends RecyclerView.ViewHolder {
            final TextView tvName, tvInfo;

            VH(@NonNull View v) {
                super(v);
                tvName = v.findViewById(R.id.tv_pick_name);
                tvInfo = v.findViewById(R.id.tv_pick_info);
            }
        }
    }
}
