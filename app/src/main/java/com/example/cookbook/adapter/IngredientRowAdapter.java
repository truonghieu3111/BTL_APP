package com.example.cookbook.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.model.Ingredient;
import com.example.cookbook.utils.KeyboardUtils;
import com.example.cookbook.utils.SimpleTextWatcher;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * [A] Các dòng nguyên liệu trong form Thêm/Sửa công thức (thêm, xóa động).
 *
 * Dữ liệu người dùng nhập được giữ trong danh sách Row, không giữ trong View. Nhờ vậy dòng bị
 * RecyclerView tái sử dụng cũng không làm mất nội dung đã gõ.
 */
public class IngredientRowAdapter extends RecyclerView.Adapter<IngredientRowAdapter.ViewHolder> {

    /** Dữ liệu một dòng nguyên liệu trong form. */
    public static class Row {
        public String name = "";
        public String quantity = "";
        public String unit = "";
        /** null = không lỗi. */
        public String nameError;
        public String quantityError;
    }

    /** Dùng khi chỉ cần cập nhật số thứ tự "Nguyên liệu N", không dựng lại cả dòng. */
    private static final String PAYLOAD_LABEL = "label";

    private final List<Row> rows = new ArrayList<>();
    private final String[] nameSuggestions;
    private final String[] unitSuggestions;
    /** Tên nguyên liệu (viết thường) -> đơn vị mặc định, để tự điền đơn vị khi chọn gợi ý. */
    private final Map<String, String> defaultUnits = new HashMap<>();

    public IngredientRowAdapter(List<Ingredient> knownIngredients, String[] unitSuggestions) {
        this.unitSuggestions = unitSuggestions;
        nameSuggestions = new String[knownIngredients.size()];
        for (int i = 0; i < knownIngredients.size(); i++) {
            Ingredient ingredient = knownIngredients.get(i);
            nameSuggestions[i] = ingredient.getName();
            if (ingredient.getDefaultUnit() != null) {
                defaultUnits.put(ingredient.getName().toLowerCase(Locale.ROOT), ingredient.getDefaultUnit());
            }
        }
    }

    // ------------------------------------------------------------ API cho Activity

    public List<Row> getRows() {
        return rows;
    }

    public void setRows(List<Row> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    /** Thêm một dòng trống ở cuối, trả về vị trí của dòng đó. */
    public int addRow() {
        rows.add(new Row());
        int position = rows.size() - 1;
        notifyItemInserted(position);
        return position;
    }

    /** Xóa dòng. Luôn giữ lại ít nhất một dòng: nếu chỉ còn một dòng thì chỉ làm trống dòng đó. */
    public void removeRow(int position) {
        if (rows.size() == 1) {
            rows.set(0, new Row());
            notifyItemChanged(0);
            return;
        }
        rows.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, rows.size() - position, PAYLOAD_LABEL);
    }

    /** Đưa con trỏ vào ô tên nguyên liệu của dòng và mở bàn phím. */
    public void requestFocusOnRow(RecyclerView recyclerView, int position) {
        RecyclerView.ViewHolder holder = recyclerView.findViewHolderForAdapterPosition(position);
        if (holder instanceof ViewHolder) {
            KeyboardUtils.focusAndShow(((ViewHolder) holder).etName);
        }
    }

    // ------------------------------------------------------------ RecyclerView

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_ingredient_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Row row = rows.get(position);
        holder.binding = true;
        holder.bindLabel(position);
        holder.etName.setText(row.name, false);     // false = không bật danh sách gợi ý
        holder.etQuantity.setText(row.quantity);
        holder.etUnit.setText(row.unit, false);
        holder.binding = false;
        holder.showErrors(row);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position,
                                 @NonNull List<Object> payloads) {
        if (!payloads.isEmpty()) {
            holder.bindLabel(position);
            return;
        }
        super.onBindViewHolder(holder, position, payloads);
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvLabel;
        final AutoCompleteTextView etName;
        final TextView tvNameError;
        final EditText etQuantity;
        final TextView tvQuantityError;
        final AutoCompleteTextView etUnit;

        /** true khi đang tự đổ dữ liệu vào ô: lúc đó không coi là người dùng gõ. */
        boolean binding;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLabel = itemView.findViewById(R.id.tv_row_label);
            etName = itemView.findViewById(R.id.et_ing_name);
            tvNameError = itemView.findViewById(R.id.tv_ing_name_error);
            etQuantity = itemView.findViewById(R.id.et_ing_quantity);
            tvQuantityError = itemView.findViewById(R.id.tv_ing_quantity_error);
            etUnit = itemView.findViewById(R.id.et_ing_unit);

            Context context = itemView.getContext();
            etName.setAdapter(new ArrayAdapter<>(context,
                    android.R.layout.simple_dropdown_item_1line, nameSuggestions));
            etName.setThreshold(1);
            etUnit.setAdapter(new ArrayAdapter<>(context,
                    android.R.layout.simple_dropdown_item_1line, unitSuggestions));
            etUnit.setThreshold(1);
            etUnit.setOnClickListener(v -> etUnit.showDropDown());

            // Mỗi lần gõ thì ghi ngay vào Row và xóa báo lỗi của ô đó
            etName.addTextChangedListener(new SimpleTextWatcher() {
                @Override
                public void onTextEdited(String text) {
                    Row row = currentRow();
                    if (row == null || binding) {
                        return;
                    }
                    row.name = text;
                    if (row.nameError != null) {
                        row.nameError = null;
                        showErrors(row);
                    }
                }
            });
            etQuantity.addTextChangedListener(new SimpleTextWatcher() {
                @Override
                public void onTextEdited(String text) {
                    Row row = currentRow();
                    if (row == null || binding) {
                        return;
                    }
                    row.quantity = text;
                    if (row.quantityError != null) {
                        row.quantityError = null;
                        showErrors(row);
                    }
                }
            });
            etUnit.addTextChangedListener(new SimpleTextWatcher() {
                @Override
                public void onTextEdited(String text) {
                    Row row = currentRow();
                    if (row != null && !binding) {
                        row.unit = text;
                    }
                }
            });

            // Chọn một nguyên liệu đã có trong gợi ý: tự điền đơn vị mặc định nếu ô đơn vị còn trống
            etName.setOnItemClickListener((parent, view, position, id) -> {
                String chosen = (String) parent.getItemAtPosition(position);
                Row row = currentRow();
                String unit = defaultUnits.get(chosen.toLowerCase(Locale.ROOT));
                if (row != null && row.unit.trim().isEmpty() && unit != null && !unit.isEmpty()) {
                    row.unit = unit;
                    binding = true;
                    etUnit.setText(unit, false);
                    binding = false;
                }
            });

            itemView.findViewById(R.id.btn_row_delete).setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    removeRow(position);
                }
            });
        }

        private Row currentRow() {
            int position = getBindingAdapterPosition();
            if (position == RecyclerView.NO_POSITION || position >= rows.size()) {
                return null;
            }
            return rows.get(position);
        }

        void bindLabel(int position) {
            tvLabel.setText(itemView.getContext()
                    .getString(R.string.recipe_ingredient_row_label, position + 1));
        }

        void showErrors(Row row) {
            boolean nameError = row.nameError != null;
            tvNameError.setText(row.nameError);
            tvNameError.setVisibility(nameError ? View.VISIBLE : View.GONE);
            etName.setBackgroundResource(nameError
                    ? R.drawable.recipe_input_error_bg : R.drawable.recipe_input_bg);

            boolean quantityError = row.quantityError != null;
            tvQuantityError.setText(row.quantityError);
            tvQuantityError.setVisibility(quantityError ? View.VISIBLE : View.GONE);
            etQuantity.setBackgroundResource(quantityError
                    ? R.drawable.recipe_input_error_bg : R.drawable.recipe_input_bg);
        }
    }
}