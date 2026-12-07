package com.example.cookbook.adapter;

import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Filter;

import androidx.annotation.NonNull;

import com.example.cookbook.utils.VietnameseUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * [A] Danh sách gợi ý cho AutoCompleteTextView, lọc không phân biệt dấu và hoa thường:
 * gõ "trung" vẫn gợi ý "Trứng gà".
 */
public class AccentInsensitiveAdapter extends ArrayAdapter<String> {

    private final List<String> allItems;

    private final Filter filter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            String needle = VietnameseUtils.normalizeForSearch(constraint == null ? "" : constraint.toString());
            List<String> matched = new ArrayList<>();
            for (String item : allItems) {
                if (needle.isEmpty() || VietnameseUtils.normalizeForSearch(item).contains(needle)) {
                    matched.add(item);
                }
            }
            FilterResults results = new FilterResults();
            results.values = matched;
            results.count = matched.size();
            return results;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected void publishResults(CharSequence constraint, FilterResults results) {
            clear();
            if (results.values != null) {
                addAll((List<String>) results.values);
            }
            notifyDataSetChanged();
        }
    };

    public AccentInsensitiveAdapter(Context context, List<String> items) {
        super(context, android.R.layout.simple_dropdown_item_1line, new ArrayList<>(items));
        allItems = new ArrayList<>(items);
    }

    @NonNull
    @Override
    public Filter getFilter() {
        return filter;
    }
}