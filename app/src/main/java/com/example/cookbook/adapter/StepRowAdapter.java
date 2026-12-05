package com.example.cookbook.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.utils.KeyboardUtils;
import com.example.cookbook.utils.SimpleTextWatcher;

import java.util.ArrayList;
import java.util.List;

/**
 * [A] Các dòng "bước thực hiện" trong form Thêm/Sửa công thức (thêm, xóa động).
 * Cách hoạt động giống IngredientRowAdapter: dữ liệu giữ trong Row, không giữ trong View.
 */
public class StepRowAdapter extends RecyclerView.Adapter<StepRowAdapter.ViewHolder> {

    /** Dữ liệu một bước trong form. */
    public static class Row {
        public String content = "";
        /** Số phút hẹn giờ dạng chuỗi; để trống nếu không hẹn giờ. */
        public String timer = "";
        /** null = không lỗi. */
        public String contentError;
        public String timerError;
    }

    private static final String PAYLOAD_LABEL = "label";

    private final List<Row> rows = new ArrayList<>();

    // ------------------------------------------------------------ API cho Activity

    public List<Row> getRows() {
        return rows;
    }

    public void setRows(List<Row> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    public int addRow() {
        rows.add(new Row());
        int position = rows.size() - 1;
        notifyItemInserted(position);
        return position;
    }

    /** Luôn giữ lại ít nhất một dòng: nếu chỉ còn một dòng thì chỉ làm trống dòng đó. */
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

    /** Đưa con trỏ vào ô nội dung của dòng và mở bàn phím. */
    public void requestFocusOnRow(RecyclerView recyclerView, int position) {
        RecyclerView.ViewHolder holder = recyclerView.findViewHolderForAdapterPosition(position);
        if (holder instanceof ViewHolder) {
            KeyboardUtils.focusAndShow(((ViewHolder) holder).etContent);
        }
    }

    // ------------------------------------------------------------ RecyclerView

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_step_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Row row = rows.get(position);
        holder.binding = true;
        holder.bindLabel(position);
        holder.etContent.setText(row.content);
        holder.etTimer.setText(row.timer);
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
        final EditText etContent;
        final TextView tvContentError;
        final EditText etTimer;
        final TextView tvTimerError;

        boolean binding;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvLabel = itemView.findViewById(R.id.tv_row_label);
            etContent = itemView.findViewById(R.id.et_step_content);
            tvContentError = itemView.findViewById(R.id.tv_step_content_error);
            etTimer = itemView.findViewById(R.id.et_step_timer);
            tvTimerError = itemView.findViewById(R.id.tv_step_timer_error);

            etContent.addTextChangedListener(new SimpleTextWatcher() {
                @Override
                public void onTextEdited(String text) {
                    Row row = currentRow();
                    if (row == null || binding) {
                        return;
                    }
                    row.content = text;
                    if (row.contentError != null) {
                        row.contentError = null;
                        showErrors(row);
                    }
                }
            });
            etTimer.addTextChangedListener(new SimpleTextWatcher() {
                @Override
                public void onTextEdited(String text) {
                    Row row = currentRow();
                    if (row == null || binding) {
                        return;
                    }
                    row.timer = text;
                    if (row.timerError != null) {
                        row.timerError = null;
                        showErrors(row);
                    }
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
            tvLabel.setText(itemView.getContext().getString(R.string.recipe_step_row_label, position + 1));
        }

        void showErrors(Row row) {
            boolean contentError = row.contentError != null;
            tvContentError.setText(row.contentError);
            tvContentError.setVisibility(contentError ? View.VISIBLE : View.GONE);
            etContent.setBackgroundResource(contentError
                    ? R.drawable.recipe_input_error_bg : R.drawable.recipe_input_bg);

            boolean timerError = row.timerError != null;
            tvTimerError.setText(row.timerError);
            tvTimerError.setVisibility(timerError ? View.VISIBLE : View.GONE);
            etTimer.setBackgroundResource(timerError
                    ? R.drawable.recipe_input_error_bg : R.drawable.recipe_input_bg);
        }
    }
}