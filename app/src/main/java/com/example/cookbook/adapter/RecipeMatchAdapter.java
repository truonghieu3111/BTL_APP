package com.example.cookbook.adapter;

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
import com.example.cookbook.model.RecipeMatch;
import com.example.cookbook.utils.ImageUtils;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/** [A] Danh sách món gợi ý ở màn hình Tìm theo nguyên liệu. */
public class RecipeMatchAdapter extends RecyclerView.Adapter<RecipeMatchAdapter.ViewHolder> {

    public interface OnMatchClickListener {
        void onMatchClick(RecipeMatch match);
    }

    private final List<RecipeMatch> items = new ArrayList<>();
    private final OnMatchClickListener listener;

    public RecipeMatchAdapter(OnMatchClickListener listener) {
        this.listener = listener;
    }

    public void setItems(List<RecipeMatch> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_match, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecipeMatch match = items.get(position);
        Recipe recipe = match.getRecipe();
        Context context = holder.itemView.getContext();

        holder.tvName.setText(recipe.getName());
        holder.tvMeta.setText(context.getString(
                R.string.recipe_time_servings_format, recipe.getCookTime(), recipe.getServings()));
        holder.tvBadge.setText(context.getString(
                R.string.recipe_find_match_format, match.getMatchedCount(), match.getTotalCount()));

        // Dòng "Thiếu: ..." chỉ hiện khi món còn thiếu nguyên liệu
        if (match.getMissingNames().isEmpty()) {
            holder.tvMissing.setVisibility(View.GONE);
        } else {
            holder.tvMissing.setVisibility(View.VISIBLE);
            holder.tvMissing.setText(context.getString(R.string.recipe_find_missing_format,
                    String.join(", ", match.getMissingNames())));
        }

        int placeholder = ImageUtils.placeholderRes(recipe.getCategoryId());
        String path = recipe.getImagePath();
        if (path != null && !path.isEmpty()) {
            Glide.with(context).load(new File(path)).placeholder(placeholder).into(holder.ivImage);
        } else {
            Glide.with(context).clear(holder.ivImage);
            holder.ivImage.setImageResource(placeholder);
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onMatchClick(items.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivImage;
        final TextView tvName;
        final TextView tvMeta;
        final TextView tvBadge;
        final TextView tvMissing;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_match_image);
            tvName = itemView.findViewById(R.id.tv_match_name);
            tvMeta = itemView.findViewById(R.id.tv_match_meta);
            tvBadge = itemView.findViewById(R.id.tv_match_badge);
            tvMissing = itemView.findViewById(R.id.tv_match_missing);
        }
    }
}