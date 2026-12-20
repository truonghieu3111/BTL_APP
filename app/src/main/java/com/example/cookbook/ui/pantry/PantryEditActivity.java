package com.example.cookbook.ui.pantry;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cookbook.R;
import com.example.cookbook.database.IngredientDAO;
import com.example.cookbook.database.PantryDAO;
import com.example.cookbook.model.Ingredient;
import com.example.cookbook.model.PantryItem;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** [B] Form thêm / sửa nguyên liệu trong tủ lạnh (màn 09). Có EXTRA_PANTRY_ID thì là chế độ sửa. */
public class PantryEditActivity extends AppCompatActivity {

    public static final String EXTRA_PANTRY_ID = "pantry_id";

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private PantryDAO dao;
    private long pantryId = -1;          // -1 = thêm mới
    private String expiryDate = null;    // yyyy-MM-dd hoặc null
    private boolean updatingSwitch;

    private TextView tvErrorName, tvErrorQuantity, tvErrorUnit;
    private MaterialAutoCompleteTextView etName;
    private EditText etQuantity, etUnit, etExpiry;
    private MaterialSwitch switchNoExpiry;
    private View layoutPreview;
    private TextView tvPreviewTitle, tvPreviewSub;

    /** Tên nguyên liệu gợi ý -> đơn vị mặc định. */
    private final Map<String, String> defaultUnits = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pantry_edit);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.pantry_edit_root), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        dao = new PantryDAO(this);
        tvErrorName = findViewById(R.id.tv_pantry_error_name);
        tvErrorQuantity = findViewById(R.id.tv_pantry_error_quantity);
        tvErrorUnit = findViewById(R.id.tv_pantry_error_unit);
        etName = findViewById(R.id.et_pantry_name);
        etQuantity = findViewById(R.id.et_pantry_quantity);
        etUnit = findViewById(R.id.et_pantry_unit);
        etExpiry = findViewById(R.id.et_pantry_expiry);
        switchNoExpiry = findViewById(R.id.switch_pantry_no_expiry);
        layoutPreview = findViewById(R.id.layout_pantry_preview);
        tvPreviewTitle = findViewById(R.id.tv_pantry_preview_title);
        tvPreviewSub = findViewById(R.id.tv_pantry_preview_sub);

        findViewById(R.id.btn_pantry_back).setOnClickListener(v -> finish());
        setupNameSuggestions();

        etExpiry.setOnClickListener(v -> {
            if (!switchNoExpiry.isChecked()) {
                showDatePicker();
            }
        });
        switchNoExpiry.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (updatingSwitch) return;
            if (isChecked) {
                expiryDate = null;
            }
            updateExpiryUi();
        });
        findViewById(R.id.btn_pantry_save).setOnClickListener(v -> save());

        pantryId = getIntent().getLongExtra(EXTRA_PANTRY_ID, -1);
        if (pantryId > 0) {
            ((TextView) findViewById(R.id.tv_pantry_edit_title)).setText(R.string.pantry_edit_title_edit);
            loadItem();
        } else {
            updateExpiryUi();
        }
    }

    /** Gợi ý tên từ bảng Ingredient (dùng chung với công thức của A), chọn gợi ý thì tự điền đơn vị. */
    private void setupNameSuggestions() {
        List<String> names = new ArrayList<>();
        for (Ingredient ing : new IngredientDAO(this).getAll()) {
            names.add(ing.getName());
            defaultUnits.put(ing.getName(), ing.getDefaultUnit());
        }
        etName.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, names));
        etName.setThreshold(1);
        etName.setOnItemClickListener((parent, view, position, id) -> {
            String unit = defaultUnits.get((String) parent.getItemAtPosition(position));
            if (unit != null && etUnit.getText().toString().trim().isEmpty()) {
                etUnit.setText(unit);
            }
        });
    }

    private void loadItem() {
        PantryItem item = dao.getById(pantryId);
        if (item == null) {   // dòng đã bị xóa
            finish();
            return;
        }
        etName.setText(item.getIngredientName());
        etName.dismissDropDown();
        double q = item.getQuantity();
        etQuantity.setText(q == Math.rint(q) ? String.valueOf((long) q) : String.valueOf(q));
        etUnit.setText(item.getUnit());
        expiryDate = item.getExpiryDate();
        updatingSwitch = true;
        switchNoExpiry.setChecked(expiryDate == null || expiryDate.isEmpty());
        updatingSwitch = false;
        updateExpiryUi();
    }

    private void updateExpiryUi() {
        boolean noExpiry = expiryDate == null || expiryDate.isEmpty();
        etExpiry.setText(noExpiry ? "" : LocalDate.parse(expiryDate).format(DISPLAY));
        etExpiry.setAlpha(switchNoExpiry.isChecked() ? 0.5f : 1f);

        if (noExpiry) {
            setPreviewStyle(R.drawable.pantry_banner_ok_bg, R.color.pantry_ok_text, R.color.pantry_ok_text);
            tvPreviewTitle.setText(R.string.pantry_edit_preview_no_expiry_title);
            tvPreviewSub.setText(R.string.pantry_edit_preview_no_expiry_sub);
            return;
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(expiryDate));
        if (days < 0) {
            setPreviewStyle(R.drawable.pantry_banner_danger_bg, R.color.pantry_danger_text, R.color.pantry_danger_text);
            tvPreviewTitle.setText(getString(R.string.pantry_edit_preview_red_title, -days));
            tvPreviewSub.setText(R.string.pantry_edit_preview_red_sub);
        } else if (days == 0) {
            setPreviewStyle(R.drawable.pantry_banner_warn_bg, R.color.pantry_warn_title, R.color.pantry_warn_text);
            tvPreviewTitle.setText(R.string.pantry_edit_preview_today_title);
            tvPreviewSub.setText(R.string.pantry_edit_preview_warn_sub);
        } else if (days <= 3) {
            setPreviewStyle(R.drawable.pantry_banner_warn_bg, R.color.pantry_warn_title, R.color.pantry_warn_text);
            tvPreviewTitle.setText(getString(R.string.pantry_edit_preview_warn_title, days));
            tvPreviewSub.setText(R.string.pantry_edit_preview_warn_sub);
        } else {
            setPreviewStyle(R.drawable.pantry_banner_ok_bg, R.color.pantry_ok_text, R.color.pantry_ok_text);
            tvPreviewTitle.setText(getString(R.string.pantry_edit_preview_ok_title, days));
            tvPreviewSub.setText(R.string.pantry_edit_preview_ok_sub);
        }
    }

    private void setPreviewStyle(int bgRes, int titleColorRes, int subColorRes) {
        layoutPreview.setBackgroundResource(bgRes);
        tvPreviewTitle.setTextColor(ContextCompat.getColor(this, titleColorRes));
        tvPreviewSub.setTextColor(ContextCompat.getColor(this, subColorRes));
    }

    private void showDatePicker() {
        LocalDate d = (expiryDate == null || expiryDate.isEmpty())
                ? LocalDate.now() : LocalDate.parse(expiryDate);
        new DatePickerDialog(this, (view, year, month, day) -> {
            expiryDate = LocalDate.of(year, month + 1, day).toString();
            updatingSwitch = true;
            switchNoExpiry.setChecked(false);
            updatingSwitch = false;
            updateExpiryUi();
        }, d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth()).show();
    }

    private void save() {
        String name = IngredientDAO.normalizeName(etName.getText().toString());
        String unit = etUnit.getText().toString().trim();
        double quantity = parseQuantity(etQuantity.getText().toString());

        setFieldError(etName, tvErrorName, name.isEmpty());
        setFieldError(etQuantity, tvErrorQuantity, quantity <= 0);
        setFieldError(etUnit, tvErrorUnit, unit.isEmpty());
        if (name.isEmpty() || quantity <= 0 || unit.isEmpty()) {
            return;
        }

        PantryItem item = new PantryItem(name, quantity, unit,
                switchNoExpiry.isChecked() ? null : expiryDate);
        if (pantryId > 0) {
            item.setId(pantryId);
            dao.update(item);
        } else {
            dao.insert(item);
        }
        finish();
    }

    private static void setFieldError(View input, TextView errorView, boolean hasError) {
        input.setBackgroundResource(hasError ? R.drawable.recipe_input_error_bg : R.drawable.recipe_input_bg);
        errorView.setVisibility(hasError ? View.VISIBLE : View.GONE);
    }

    /** Trả về 0 nếu nhập sai hoặc để trống. Chấp nhận cả dấu phẩy "0,5". */
    private static double parseQuantity(String raw) {
        try {
            return Double.parseDouble(raw.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
