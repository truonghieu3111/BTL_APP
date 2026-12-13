package com.example.cookbook.ui.pantry;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cookbook.R;
import com.example.cookbook.database.IngredientDAO;
import com.example.cookbook.database.PantryDAO;
import com.example.cookbook.model.Ingredient;
import com.example.cookbook.model.PantryItem;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** [B] Form thêm / sửa nguyên liệu trong tủ lạnh. Có EXTRA_PANTRY_ID thì là chế độ sửa. */
public class PantryEditActivity extends AppCompatActivity {

    public static final String EXTRA_PANTRY_ID = "pantry_id";

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private PantryDAO dao;
    private long pantryId = -1;          // -1 = thêm mới
    private String expiryDate = null;    // yyyy-MM-dd hoặc null

    private TextInputLayout tilName, tilQuantity, tilUnit;
    private MaterialAutoCompleteTextView etName;
    private EditText etQuantity, etUnit, etExpiry;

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
        tilName = findViewById(R.id.til_pantry_name);
        tilQuantity = findViewById(R.id.til_pantry_quantity);
        tilUnit = findViewById(R.id.til_pantry_unit);
        etName = findViewById(R.id.et_pantry_name);
        etQuantity = findViewById(R.id.et_pantry_quantity);
        etUnit = findViewById(R.id.et_pantry_unit);
        etExpiry = findViewById(R.id.et_pantry_expiry);

        setupNameSuggestions();

        etExpiry.setOnClickListener(v -> showDatePicker());
        findViewById(R.id.btn_pantry_clear_expiry).setOnClickListener(v -> {
            expiryDate = null;
            showExpiry();
        });
        findViewById(R.id.btn_pantry_save).setOnClickListener(v -> save());

        pantryId = getIntent().getLongExtra(EXTRA_PANTRY_ID, -1);
        if (pantryId > 0) {
            ((TextView) findViewById(R.id.tv_pantry_edit_title)).setText(R.string.pantry_edit_title_edit);
            loadItem();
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
        showExpiry();
    }

    private void showExpiry() {
        etExpiry.setText(expiryDate == null || expiryDate.isEmpty()
                ? "" : LocalDate.parse(expiryDate).format(DISPLAY));
    }

    private void showDatePicker() {
        LocalDate d = (expiryDate == null || expiryDate.isEmpty())
                ? LocalDate.now() : LocalDate.parse(expiryDate);
        new DatePickerDialog(this, (view, year, month, day) -> {
            expiryDate = LocalDate.of(year, month + 1, day).toString();   // month của DatePicker bắt đầu từ 0
            showExpiry();
        }, d.getYear(), d.getMonthValue() - 1, d.getDayOfMonth()).show();
    }

    private void save() {
        String name = IngredientDAO.normalizeName(etName.getText().toString());
        String unit = etUnit.getText().toString().trim();
        double quantity = parseQuantity(etQuantity.getText().toString());

        tilName.setError(null);
        tilQuantity.setError(null);
        tilUnit.setError(null);
        boolean ok = true;
        if (name.isEmpty()) {
            tilName.setError(getString(R.string.pantry_error_name));
            ok = false;
        }
        if (quantity <= 0) {
            tilQuantity.setError(getString(R.string.pantry_error_quantity));
            ok = false;
        }
        if (unit.isEmpty()) {
            tilUnit.setError(getString(R.string.pantry_error_unit));   // cần đơn vị để cộng/trừ khi đi chợ
            ok = false;
        }
        if (!ok) return;

        PantryItem item = new PantryItem(name, quantity, unit, expiryDate);
        if (pantryId > 0) {
            item.setId(pantryId);
            dao.update(item);
        } else {
            dao.insert(item);
        }
        finish();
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