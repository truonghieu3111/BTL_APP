package com.example.cookbook.adapter;

import com.example.cookbook.utils.ImageUtils;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cookbook.R;
import com.example.cookbook.model.Recipe;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** [A] Hiển thị danh sách công thức (mỗi dòng là một item_recipe). */
public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.ViewHolder> {

    /** Adapter không tự xử lý click, chỉ báo ra ngoài để Fragment quyết định làm gì. */
    public interface OnRecipeClickListener {
        void onRecipeClick(Recipe recipe);
    }

    private final List<Recipe> items = new ArrayList<>();
    private final OnRecipeClickListener listener;

    public RecipeAdapter(OnRecipeClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Recipe> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(recipe.getName());
        holder.tvMeta.setText(context.getString(
                R.string.recipe_time_servings_format, recipe.getCookTime(), recipe.getServings()));
        holder.tvDifficulty.setText(difficultyLabel(recipe.getDifficulty()));

        // Ảnh: có đường dẫn thì nạp bằng Glide, chưa có thì dùng ảnh tạm
        int placeholder = ImageUtils.placeholderRes(recipe.getCategoryId());
        String path = recipe.getImagePath();
        if (path != null && !path.isEmpty()) {
            Glide.with(context)
                    .load(new File(path))
                    .placeholder(placeholder)
                    .into(holder.ivImage);
        } else {
            Glide.with(context).clear(holder.ivImage);
            holder.ivImage.setImageResource(placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onRecipeClick(items.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private int difficultyLabel(int difficulty) {
        switch (difficulty) {
            case Recipe.DIFFICULTY_MEDIUM:
                return R.string.recipe_difficulty_medium;
            case Recipe.DIFFICULTY_HARD:
                return R.string.recipe_difficulty_hard;
            default:
                return R.string.recipe_difficulty_easy;
        }
    }

    /** Giữ sẵn các view của một dòng để không phải findViewById mỗi lần cuộn. */
    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImage;
        final TextView tvName;
        final TextView tvMeta;
        final TextView tvDifficulty;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_recipe_image);
            tvName = itemView.findViewById(R.id.tv_recipe_name);
            tvMeta = itemView.findViewById(R.id.tv_recipe_meta);
            tvDifficulty = itemView.findViewById(R.id.tv_recipe_difficulty);
        }
    }
}