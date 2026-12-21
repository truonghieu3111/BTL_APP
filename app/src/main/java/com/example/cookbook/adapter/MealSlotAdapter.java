package com.example.cookbook.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cookbook.R;
import com.example.cookbook.model.MealPlan;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** [B] Ba bữa (sáng, trưa, tối) của một ngày; mỗi bữa liệt kê các món kèm ảnh đại diện (màn 06). */
public class MealSlotAdapter extends RecyclerView.Adapter<MealSlotAdapter.ViewHolder> {

    public interface Listener {
        void onAddDish(String mealType);
        void onDeleteDish(MealPlan meal);
    }

    private static final String[] TYPES = {
            MealPlan.TYPE_BREAKFAST, MealPlan.TYPE_LUNCH, MealPlan.TYPE_DINNER};
    private static final int[] TITLES = {
            R.string.meal_breakfast, R.string.meal_lunch, R.string.meal_dinner};

    private final Map<String, List<MealPlan>> byType = new HashMap<>();
    private final Listener listener;

    public MealSlotAdapter(Listener listener) {
        this.listener = listener;
    }

    /** Truyền toàn bộ món của ngày, adapter tự chia theo bữa. */
    public void setMeals(List<MealPlan> meals) {
        byType.clear();
        for (MealPlan m : meals) {
            byType.computeIfAbsent(m.getMealType(), k -> new ArrayList<>()).add(m);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_meal_slot, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        String type = TYPES[position];
        h.tvTitle.setText(TITLES[position]);
        h.btnAdd.setOnClickListener(v -> listener.onAddDish(type));

        h.llDishes.removeAllViews();
        List<MealPlan> dishes = byType.get(type);
        boolean empty = dishes == null || dishes.isEmpty();
        h.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty) return;

        Context ctx = h.itemView.getContext();
        LayoutInflater inflater = LayoutInflater.from(ctx);
        for (MealPlan meal : dishes) {
            View row = inflater.inflate(R.layout.item_meal_dish, h.llDishes, false);
            ImageView iv = row.findViewById(R.id.iv_dish_image);
            iv.setClipToOutline(true);
            String path = meal.getImagePath();
            if (path != null && !path.isEmpty()) {
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                Glide.with(ctx).load(new File(path)).placeholder(R.drawable.recipe_placeholder).into(iv);
            } else {
                Glide.with(ctx).clear(iv);
                iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                iv.setImageResource(R.drawable.recipe_placeholder);
            }
            ((TextView) row.findViewById(R.id.tv_dish_name)).setText(meal.getRecipeName());
            ((TextView) row.findViewById(R.id.tv_dish_servings)).setText(
                    ctx.getString(R.string.meal_servings, meal.getServings()));
            row.findViewById(R.id.btn_dish_delete).setOnClickListener(v -> listener.onDeleteDish(meal));
            h.llDishes.addView(row);
        }
    }

    @Override
    public int getItemCount() {
        return TYPES.length;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvEmpty;
        final View btnAdd;
        final LinearLayout llDishes;

        ViewHolder(@NonNull View v) {
            super(v);
            tvTitle = v.findViewById(R.id.tv_meal_slot_title);
            btnAdd = v.findViewById(R.id.btn_meal_add);
            llDishes = v.findViewById(R.id.ll_meal_dishes);
            tvEmpty = v.findViewById(R.id.tv_meal_slot_empty);
        }
    }
}
