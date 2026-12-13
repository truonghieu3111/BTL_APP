package com.example.cookbook.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.model.PantryItem;

import java.util.ArrayList;
import java.util.List;

/** [B] Danh sách nguyên liệu trong tủ lạnh, tô màu theo hạn sử dụng. */
public class PantryAdapter extends RecyclerView.Adapter<PantryAdapter.ViewHolder> {

    public interface Listener {
        void onClick(PantryItem item);
        void onLongClick(PantryItem item);
    }

    private final List<PantryItem> items = new ArrayList<>();
    private final Listener listener;

    public PantryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<PantryItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pantry, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        PantryItem item = items.get(position);
        Context ctx = h.itemView.getContext();

        h.tvName.setText(item.getIngredientName());
        h.tvQuantity.setText(formatQuantity(item.getQuantity()) + " " + (item.getUnit() == null ? "" : item.getUnit()));

        int colorRes;
        switch (item.getStatus()) {
            case PantryItem.STATUS_RED:    colorRes = R.color.pantry_status_red; break;
            case PantryItem.STATUS_YELLOW: colorRes = R.color.pantry_status_yellow; break;
            default:                       colorRes = R.color.pantry_status_green; break;
        }
        int color = ContextCompat.getColor(ctx, colorRes);
        h.viewStatus.setBackgroundColor(color);
        h.tvExpiry.setTextColor(color);
        h.tvExpiry.setText(expiryText(ctx, item));

        h.itemView.setOnClickListener(v -> listener.onClick(item));
        h.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(item);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private static String expiryText(Context ctx, PantryItem item) {
        Long days = item.getDaysLeft();
        if (days == null) return ctx.getString(R.string.pantry_no_expiry);
        if (days < 0) return ctx.getString(R.string.pantry_expired_days, -days);
        if (days == 0) return ctx.getString(R.string.pantry_expires_today);
        return ctx.getString(R.string.pantry_days_left, days);
    }

    /** 2.0 hiển thị "2", 0.5 hiển thị "0.5". */
    private static String formatQuantity(double q) {
        return q == Math.rint(q) ? String.valueOf((long) q) : String.valueOf(q);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final View viewStatus;
        final TextView tvName, tvQuantity, tvExpiry;

        ViewHolder(@NonNull View v) {
            super(v);
            viewStatus = v.findViewById(R.id.view_pantry_status);
            tvName = v.findViewById(R.id.tv_pantry_name);
            tvQuantity = v.findViewById(R.id.tv_pantry_quantity);
            tvExpiry = v.findViewById(R.id.tv_pantry_expiry);
        }
    }
}