package com.example.cookbook.ui.pantry;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.adapter.PantryAdapter;
import com.example.cookbook.database.PantryDAO;
import com.example.cookbook.model.PantryItem;
import com.example.cookbook.ui.recipe.RecipeDetailActivity;

import java.util.List;

/** [B] Tab Tủ lạnh: danh sách nguyên liệu, thêm / sửa / xóa. */
public class PantryFragment extends Fragment {

    private PantryDAO dao;
    private PantryAdapter adapter;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pantry, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dao = new PantryDAO(requireContext());
        tvEmpty = view.findViewById(R.id.tv_pantry_empty);

        adapter = new PantryAdapter(new PantryAdapter.Listener() {
            @Override
            public void onClick(PantryItem item) {
                Intent intent = new Intent(requireContext(), PantryEditActivity.class);
                intent.putExtra(PantryEditActivity.EXTRA_PANTRY_ID, item.getId());
                startActivity(intent);
            }

            @Override
            public void onLongClick(PantryItem item) {
                confirmDelete(item);
            }
        });

        RecyclerView rv = view.findViewById(R.id.rv_pantry);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        view.findViewById(R.id.btn_pantry_suggest).setOnClickListener(v -> showSuggestedRecipes());

        view.findViewById(R.id.fab_pantry_add).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), PantryEditActivity.class)));
    }

    /** Quay lại từ màn thêm/sửa thì tải lại danh sách. */
    @Override
    public void onResume() {
        super.onResume();
        List<PantryItem> items = dao.getAll();
        adapter.setItems(items);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** B-11 & B-12: Hiển thị món nên nấu hôm nay, nhấn vào mở chi tiết công thức. */
    private void showSuggestedRecipes() {
        List<PantryDAO.SuggestedRecipe> suggestions = dao.getSuggestedRecipes();
        if (suggestions.isEmpty()) {
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.pantry_suggest_title)
                    .setMessage(R.string.pantry_suggest_empty)
                    .setPositiveButton(R.string.pantry_suggest_close, null)
                    .show();
            return;
        }
        CharSequence[] labels = new CharSequence[suggestions.size()];
        for (int i = 0; i < suggestions.size(); i++) {
            PantryDAO.SuggestedRecipe s = suggestions.get(i);
            labels[i] = getString(R.string.pantry_suggest_item,
                    s.recipeName, s.expiringCount, s.cookTime);
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.pantry_suggest_title)
                .setItems(labels, (d, which) -> {
                    Intent intent = new Intent(requireContext(), RecipeDetailActivity.class);
                    intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_ID, suggestions.get(which).recipeId);
                    startActivity(intent);
                })
                .setNegativeButton(R.string.pantry_suggest_close, null)
                .show();
    }

    private void confirmDelete(PantryItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.pantry_delete_title)
                .setMessage(getString(R.string.pantry_delete_message, item.getIngredientName()))
                .setPositiveButton(R.string.pantry_delete_confirm, (d, w) -> {
                    dao.delete(item.getId());
                    onResume();
                })
                .setNegativeButton(R.string.pantry_cancel, null)
                .show();
    }
}