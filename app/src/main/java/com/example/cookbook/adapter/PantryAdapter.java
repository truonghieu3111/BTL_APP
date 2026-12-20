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

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** [B] Danh sách nguyên liệu trong tủ lạnh với badge màu theo hạn sử dụng (màn 08). */
public class PantryAdapter extends RecyclerView.Adapter<PantryAdapter.ViewHolder> {

    public interface Listener {
        void onClick(PantryItem item);
        void onLongClick(PantryItem item);
    }

    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd/MM");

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
        h.tvQuantity.setText(formatMeta(ctx, item));

        int bgRes;
        int textColorRes;
        switch (item.getStatus()) {
            case PantryItem.STATUS_RED:
                bgRes = R.drawable.pantry_badge_red;
                textColorRes = R.color.pantry_danger_text;
                break;
            case PantryItem.STATUS_YELLOW:
                bgRes = R.drawable.pantry_badge_yellow;
                textColorRes = R.color.pantry_warn_text;
                break;
            default:
                bgRes = R.drawable.pantry_badge_green;
                textColorRes = R.color.pantry_ok_text;
                break;
        }
        h.tvExpiry.setBackgroundResource(bgRes);
        h.tvExpiry.setTextColor(ContextCompat.getColor(ctx, textColorRes));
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

    private static String formatMeta(Context ctx, PantryItem item) {
        String unit = item.getUnit() == null ? "" : item.getUnit().trim();
        String qty = unit.isEmpty()
                ? formatQuantity(item.getQuantity())
                : formatQuantity(item.getQuantity()) + " " + unit;
        String expiry = item.getExpiryDate();
        if (expiry == null || expiry.isEmpty()) {
            return qty;
        }
        try {
            String shortDate = LocalDate.parse(expiry).format(SHORT_DATE);
            return ctx.getString(R.string.pantry_meta_with_expiry, qty, shortDate);
        } catch (Exception e) {
            return qty;
        }
    }

    private static String expiryText(Context ctx, PantryItem item) {
        Long days = item.getDaysLeft();
        if (days == null) return ctx.getString(R.string.pantry_badge_no_expiry);
        if (days < 0) return ctx.getString(R.string.pantry_badge_expired, -days);
        if (days == 0) return ctx.getString(R.string.pantry_badge_today);
        return ctx.getString(R.string.pantry_badge_days_left, days);
    }

    /** 2.0 hiển thị "2", 0.5 hiển thị "0.5". */
    private static String formatQuantity(double q) {
        return q == Math.rint(q) ? String.valueOf((long) q) : String.valueOf(q);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName, tvQuantity, tvExpiry;

        ViewHolder(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tv_pantry_name);
            tvQuantity = v.findViewById(R.id.tv_pantry_quantity);
            tvExpiry = v.findViewById(R.id.tv_pantry_expiry);
        }
    }
}
