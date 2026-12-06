package com.example.cookbook.ui.recipe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.adapter.CategoryAdapter;
import com.example.cookbook.database.CategoryDAO;
import com.example.cookbook.model.Category;
import com.example.cookbook.utils.SimpleTextWatcher;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** [A] Quản lý danh mục: xem, thêm, đổi tên, xóa. */
public class CategoryManageActivity extends AppCompatActivity {

    private static final int MENU_RENAME = 1;
    private static final int MENU_DELETE = 2;
    private static final int MENU_ADD = 3;

    private CategoryDAO categoryDAO;
    private CategoryAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_manage);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.category_root), (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return windowInsets;
        });

        categoryDAO = new CategoryDAO(this);
        tvEmpty = findViewById(R.id.tv_category_empty);

        RecyclerView rv = findViewById(R.id.rv_categories);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryAdapter(this::showCategoryMenu);
        rv.setAdapter(adapter);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_add_category).setOnClickListener(v -> showNameDialog(null));
        findViewById(R.id.btn_menu).setOnClickListener(this::showTopMenu);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCategories();
    }

    private void loadCategories() {
        List<Category> categories = categoryDAO.getAllWithCount();
        adapter.setItems(categories);
        tvEmpty.setVisibility(categories.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------ Menu

    /** Menu "···" ở thanh trên. */
    private void showTopMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add(0, MENU_ADD, 0, R.string.recipe_category_dialog_add_title);
        popup.setOnMenuItemClickListener(item -> {
            showNameDialog(null);
            return true;
        });
        popup.show();
    }

    /** Menu "···" của từng thẻ danh mục: Đổi tên, Xóa. */
    private void showCategoryMenu(Category category, View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        Menu menu = popup.getMenu();
        menu.add(0, MENU_RENAME, 0, R.string.recipe_category_menu_rename);
        menu.add(0, MENU_DELETE, 1, R.string.recipe_category_menu_delete);
        popup.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case MENU_RENAME:
                    showNameDialog(category);
                    return true;
                case MENU_DELETE:
                    confirmDelete(category);
                    return true;
                default:
                    return false;
            }
        });
        popup.show();
    }

    // ------------------------------------------------------------ Thêm / đổi tên

    /**
     * Hộp thoại nhập tên. category == null là thêm mới, khác null là đổi tên danh mục đó.
     * Nút Lưu được gắn lại sau khi hiện hộp thoại để khi tên sai thì hộp thoại KHÔNG tự đóng.
     */
    private void showNameDialog(@Nullable Category category) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_category_name, null);
        EditText etName = view.findViewById(R.id.et_category_name);
        TextView tvError = view.findViewById(R.id.tv_category_error);
        if (category != null) {
            etName.setText(category.getName());
            etName.setSelection(etName.getText().length());
        }
        etName.addTextChangedListener(new SimpleTextWatcher() {
            @Override
            public void onTextEdited(String text) {
                etName.setBackgroundResource(R.drawable.recipe_input_bg);
                tvError.setVisibility(View.GONE);
            }
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(category == null
                        ? R.string.recipe_category_dialog_add_title
                        : R.string.recipe_category_dialog_rename_title)
                .setView(view)
                .setNegativeButton(R.string.recipe_cancel, null)
                .setPositiveButton(R.string.recipe_save, null)
                .create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }
        dialog.setOnShowListener(d -> {
            etName.requestFocus();
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                long excludeId = category == null ? 0 : category.getId();
                if (name.isEmpty()) {
                    showNameError(etName, tvError, R.string.recipe_category_error_empty);
                    return;
                }
                if (categoryDAO.nameExists(name, excludeId)) {
                    showNameError(etName, tvError, R.string.recipe_category_error_duplicate);
                    return;
                }
                if (category == null) {
                    if (categoryDAO.insert(name) < 0) {
                        showNameError(etName, tvError, R.string.recipe_category_error_duplicate);
                        return;
                    }
                    Toast.makeText(this, R.string.recipe_category_added, Toast.LENGTH_SHORT).show();
                } else {
                    categoryDAO.rename(category.getId(), name);
                    Toast.makeText(this, R.string.recipe_category_renamed, Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
                loadCategories();
            });
        });
        dialog.show();
    }

    private void showNameError(EditText field, TextView errorView, int messageRes) {
        field.setBackgroundResource(R.drawable.recipe_input_error_bg);
        errorView.setText(messageRes);
        errorView.setVisibility(View.VISIBLE);
    }

    // ------------------------------------------------------------ Xóa

    private void confirmDelete(Category category) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.recipe_category_delete_title, category.getName()))
                .setMessage(R.string.recipe_category_delete_message)
                .setNegativeButton(R.string.recipe_cancel, null)
                .setPositiveButton(R.string.recipe_delete_confirm, (dialog, which) -> {
                    if (categoryDAO.delete(category.getId())) {
                        Toast.makeText(this, R.string.recipe_category_deleted, Toast.LENGTH_SHORT).show();
                        loadCategories();
                    }
                })
                .show();
    }
}