package com.example.cookbook.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.model.ShoppingItem;
import com.example.cookbook.utils.ServingConverter;

import java.util.ArrayList;
import java.util.List;

/**
 * [A] Danh sách đi chợ. Dùng hai bản cho hai danh sách:
 * "Cần mua" (có ô tích, chạm vào dòng là đánh dấu đã mua) và "Đã mua" (chữ gạch ngang, không chạm được).
 */
public class ShoppingAdapter extends RecyclerView.Adapter<ShoppingAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(ShoppingItem item);
    }

    private final boolean boughtList;
    private final OnItemClickListener listener;
    private final List<ShoppingItem> items = new ArrayList<>();

    /**
     * @param boughtList true: danh sách "Đã mua"; false: danh sách "Cần mua"
     * @param listener   được gọi khi chạm vào một dòng ở danh sách "Cần mua" (danh sách "Đã mua" truyền null)
     */
    public ShoppingAdapter(boolean boughtList, OnItemClickListener listener) {
        this.boughtList = boughtList;
        this.listener = listener;
    }

    public void setItems(List<ShoppingItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = boughtList ? R.layout.item_shoplist_done : R.layout.item_shoplist_todo;
        View view = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingItem item = items.get(position);
        holder.tvName.setText(item.getIngredientName());
        holder.tvQty.setText(formatQuantity(holder.itemView.getContext(), item));

        if (boughtList) {
            holder.tvName.setPaintFlags(holder.tvName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvQty.setPaintFlags(holder.tvQty.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.itemView.setOnClickListener(v -> {
                int pos = holder.getBindingAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onItemClick(items.get(pos));
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** 600 và "g" -> "600 g"; không có đơn vị thì chỉ ghi số. */
    private static String formatQuantity(Context context, ShoppingItem item) {
        String number = ServingConverter.formatQuantity(item.getQuantity());
        String unit = item.getUnit();
        if (unit == null || unit.trim().isEmpty()) {
            return number;
        }
        return context.getString(R.string.recipe_quantity_format, number, unit);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvQty;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_shop_name);
            tvQty = itemView.findViewById(R.id.tv_shop_qty);
        }
    }
}