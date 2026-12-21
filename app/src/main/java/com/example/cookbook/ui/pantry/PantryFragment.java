package com.example.cookbook.ui.pantry;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.adapter.PantryAdapter;
import com.example.cookbook.database.PantryDAO;
import com.example.cookbook.model.PantryItem;
import com.example.cookbook.ui.recipe.RecipeDetailActivity;

import java.util.ArrayList;
import java.util.List;

/** [B] Tab Tủ lạnh (màn 08): banner cảnh báo, lọc Tất cả / Sắp hết hạn / Đã hết hạn, gợi ý món. */
public class PantryFragment extends Fragment {

    private static final int FILTER_ALL = 0;
    private static final int FILTER_EXPIRING = 1;
    private static final int FILTER_EXPIRED = 2;
    private static final int MENU_SUGGEST = 1;
    private static final String STATE_FILTER = "filter";

    private PantryDAO dao;
    private PantryAdapter adapter;
    private TextView tvEmpty;
    private View layoutBanner;
    private TextView tvBannerTitle, tvBannerSub;
    private TextView chipAll, chipExpiring, chipExpired;

    private List<PantryItem> allItems = new ArrayList<>();
    private int currentFilter = FILTER_ALL;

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
        layoutBanner = view.findViewById(R.id.layout_pantry_banner);
        tvBannerTitle = view.findViewById(R.id.tv_pantry_banner_title);
        tvBannerSub = view.findViewById(R.id.tv_pantry_banner_sub);
        chipAll = view.findViewById(R.id.chip_pantry_all);
        chipExpiring = view.findViewById(R.id.chip_pantry_expiring);
        chipExpired = view.findViewById(R.id.chip_pantry_expired);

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

        layoutBanner.setOnClickListener(v -> showSuggestedRecipes());
        view.findViewById(R.id.btn_pantry_menu).setOnClickListener(this::showMenu);
        view.findViewById(R.id.fab_pantry_add).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), PantryEditActivity.class)));

        if (savedInstanceState != null) {
            currentFilter = savedInstanceState.getInt(STATE_FILTER, FILTER_ALL);
        }

        chipAll.setOnClickListener(v -> applyFilter(FILTER_ALL));
        chipExpiring.setOnClickListener(v -> applyFilter(FILTER_EXPIRING));
        chipExpired.setOnClickListener(v -> applyFilter(FILTER_EXPIRED));
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_FILTER, currentFilter);
    }

    /** Quay lại từ màn thêm/sửa thì tải lại danh sách. */
    @Override
    public void onResume() {
        super.onResume();
        allItems = dao.getAll();
        updateBanner();
        applyFilter(currentFilter);
    }

    private void updateBanner() {
        int expiringCount = 0;
        int expiredCount = 0;
        for (PantryItem item : allItems) {
            if (item.getStatus() == PantryItem.STATUS_YELLOW) {
                expiringCount++;
            } else if (item.getStatus() == PantryItem.STATUS_RED) {
                expiredCount++;
            }
        }
        if (expiringCount > 0) {
            layoutBanner.setBackgroundResource(R.drawable.pantry_banner_warn_bg);
            tvBannerTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.pantry_warn_title));
            tvBannerSub.setTextColor(ContextCompat.getColor(requireContext(), R.color.pantry_warn_text));
            tvBannerTitle.setText(getString(R.string.pantry_banner_expiring_title, expiringCount));
            tvBannerSub.setText(R.string.pantry_banner_expiring_sub);
        } else if (expiredCount > 0) {
            layoutBanner.setBackgroundResource(R.drawable.pantry_banner_danger_bg);
            tvBannerTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.pantry_danger_text));
            tvBannerSub.setTextColor(ContextCompat.getColor(requireContext(), R.color.pantry_danger_text));
            tvBannerTitle.setText(getString(R.string.pantry_banner_expired_title, expiredCount));
            tvBannerSub.setText(R.string.pantry_banner_expired_sub);
        } else {
            layoutBanner.setBackgroundResource(R.drawable.pantry_banner_ok_bg);
            tvBannerTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.pantry_ok_text));
            tvBannerSub.setTextColor(ContextCompat.getColor(requireContext(), R.color.pantry_ok_text));
            tvBannerTitle.setText(R.string.pantry_banner_ok_title);
            tvBannerSub.setText(R.string.pantry_banner_ok_sub);
        }
    }

    private void applyFilter(int filter) {
        currentFilter = filter;
        styleChip(chipAll, filter == FILTER_ALL);
        styleChip(chipExpiring, filter == FILTER_EXPIRING);
        styleChip(chipExpired, filter == FILTER_EXPIRED);

        List<PantryItem> filtered = new ArrayList<>();
        for (PantryItem item : allItems) {
            if (filter == FILTER_ALL
                    || (filter == FILTER_EXPIRING && item.getStatus() == PantryItem.STATUS_YELLOW)
                    || (filter == FILTER_EXPIRED && item.getStatus() == PantryItem.STATUS_RED)) {
                filtered.add(item);
            }
        }
        adapter.setItems(filtered);
        if (filtered.isEmpty()) {
            tvEmpty.setText(allItems.isEmpty() ? R.string.pantry_empty : R.string.pantry_filter_empty);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void styleChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected
                ? R.drawable.recipe_chip_primary_bg : R.drawable.recipe_chip_neutral_bg);
        chip.setTextColor(ContextCompat.getColor(requireContext(),
                selected ? R.color.recipe_on_primary_container : R.color.recipe_text_secondary));
        chip.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void showMenu(View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenu().add(0, MENU_SUGGEST, 0, R.string.pantry_suggest_button);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == MENU_SUGGEST) {
                showSuggestedRecipes();
                return true;
            }
            return false;
        });
        popup.show();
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
