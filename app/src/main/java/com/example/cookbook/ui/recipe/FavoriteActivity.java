package com.example.cookbook.ui.recipe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.adapter.RecipeAdapter;
import com.example.cookbook.database.RecipeDAO;
import com.example.cookbook.model.Recipe;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/** [A] Danh sách công thức đã đánh dấu yêu thích. Vuốt một món sang trái hoặc phải để bỏ yêu thích. */
public class FavoriteActivity extends AppCompatActivity {

    private static final int MENU_CLEAR_ALL = 1;

    private RecipeDAO recipeDAO;
    private RecipeAdapter adapter;

    /** Danh sách đang hiển thị, cùng thứ tự với adapter, để biết món nào vừa bị vuốt. */
    private List<Recipe> current = new ArrayList<>();

    private TextView tvHeroBody;
    private RecyclerView rvFavorites;
    private View layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.fav_root), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        recipeDAO = new RecipeDAO(this);
        tvHeroBody = findViewById(R.id.tv_favorites_hero_body);
        rvFavorites = findViewById(R.id.rv_favorites);
        layoutEmpty = findViewById(R.id.layout_favorites_empty);

        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecipeAdapter(recipe -> {
            Intent intent = new Intent(this, RecipeDetailActivity.class);
            intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, recipe.getId());
            startActivity(intent);
        });
        rvFavorites.setAdapter(adapter);
        setupSwipeToRemove();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_menu).setOnClickListener(this::showMenu);
        findViewById(R.id.btn_favorites_explore).setOnClickListener(v -> finish());
    }

    /** Mở lại màn hình này (ví dụ sau khi bỏ yêu thích ở màn hình Chi tiết) thì nạp lại danh sách. */
    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        current = recipeDAO.getFavorites();
        adapter.setItems(current);
        tvHeroBody.setText(getString(R.string.recipe_favorites_hero_body_format, current.size()));
        boolean empty = current.isEmpty();
        rvFavorites.setVisibility(empty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------ Vuốt để bỏ yêu thích

    private void setupSwipeToRemove() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;   // không cho kéo thả đổi chỗ
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position == RecyclerView.NO_POSITION || position >= current.size()) {
                    return;
                }
                removeFromFavorites(current.get(position));
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(rvFavorites);
    }

    /** Bỏ yêu thích và cho phép hoàn tác ngay bằng thanh thông báo. */
    private void removeFromFavorites(Recipe recipe) {
        recipeDAO.setFavorite(recipe.getId(), false);
        loadFavorites();
        Snackbar.make(findViewById(R.id.fav_root), R.string.recipe_favorite_removed, Snackbar.LENGTH_LONG)
                .setAction(R.string.recipe_undo, v -> {
                    recipeDAO.setFavorite(recipe.getId(), true);
                    loadFavorites();
                })
                .show();
    }

    // ------------------------------------------------------------ Menu "···"

    private void showMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, MENU_CLEAR_ALL, 0, R.string.recipe_favorites_menu_clear);
        popup.setOnMenuItemClickListener(item -> {
            confirmClearAll();
            return true;
        });
        popup.show();
    }

    private void confirmClearAll() {
        if (current.isEmpty()) {
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.recipe_favorites_clear_title)
                .setMessage(R.string.recipe_favorites_clear_message)
                .setNegativeButton(R.string.recipe_cancel, null)
                .setPositiveButton(R.string.recipe_delete_confirm, (dialog, which) -> {
                    recipeDAO.clearFavorites();
                    Toast.makeText(this, R.string.recipe_favorites_cleared, Toast.LENGTH_SHORT).show();
                    loadFavorites();
                })
                .show();
    }
}