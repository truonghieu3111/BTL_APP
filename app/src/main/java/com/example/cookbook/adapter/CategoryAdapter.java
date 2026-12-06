package com.example.cookbook.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.model.Category;

import java.util.ArrayList;
import java.util.List;

/** [A] Danh sách danh mục ở màn hình Quản lý danh mục (mỗi thẻ có nút "···"). */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    /** Adapter chỉ báo ra ngoài là nút "···" của danh mục nào được bấm; Activity quyết định làm gì. */
    public interface OnCategoryMenuListener {
        void onCategoryMenuClick(Category category, View anchor);
    }

    private final List<Category> items = new ArrayList<>();
    private final OnCategoryMenuListener listener;

    public CategoryAdapter(OnCategoryMenuListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Category> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category category = items.get(position);
        Context context = holder.itemView.getContext();
        holder.tvName.setText(category.getName());
        holder.tvCount.setText(context.getString(
                R.string.recipe_category_count_format, category.getRecipeCount()));
        holder.btnMenu.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onCategoryMenuClick(items.get(pos), v);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvCount;
        final View btnMenu;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_category_name);
            tvCount = itemView.findViewById(R.id.tv_category_count);
            btnMenu = itemView.findViewById(R.id.btn_category_menu);
        }
    }
}