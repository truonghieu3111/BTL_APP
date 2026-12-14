package com.example.cookbook.ui.shopping;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.adapter.ShoppingAdapter;
import com.example.cookbook.database.ShoppingDAO;
import com.example.cookbook.model.ShoppingItem;
import com.example.cookbook.utils.ShoppingWeek;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * [A] Màn hình Đi chợ: thẻ tiến độ, danh sách "Cần mua" (chạm để đánh dấu đã mua, tủ lạnh tự được cộng)
 * và danh sách "Đã mua". Dữ liệu và việc cộng vào tủ do ShoppingDAO của B lo.
 */
public class ShoppingFragment extends Fragment {

    private static final int MENU_REGENERATE = 1;
    private static final int MENU_CLEAR_BOUGHT = 2;
    private static final DateTimeFormatter DAY_MONTH = DateTimeFormatter.ofPattern("dd/MM");

    private ShoppingDAO shoppingDAO;
    private ShoppingAdapter todoAdapter;
    private ShoppingAdapter doneAdapter;

    private View layoutHero;
    private View layoutEmpty;
    private TextView tvWeek;
    private TextView tvProgress;
    private LinearProgressIndicator progress;
    private TextView tvTodoTitle;
    private RecyclerView rvTodo;
    private TextView tvAllDone;
    private TextView tvDoneTitle;
    private RecyclerView rvDone;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_shopping, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View root, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(root, savedInstanceState);
        shoppingDAO = new ShoppingDAO(requireContext());

        layoutHero = root.findViewById(R.id.layout_shop_hero);
        layoutEmpty = root.findViewById(R.id.layout_shop_empty);
        tvWeek = root.findViewById(R.id.tv_shop_week);
        tvProgress = root.findViewById(R.id.tv_shop_progress);
        progress = root.findViewById(R.id.progress_shop);
        tvTodoTitle = root.findViewById(R.id.tv_shop_todo_title);
        rvTodo = root.findViewById(R.id.rv_shop_todo);
        tvAllDone = root.findViewById(R.id.tv_shop_all_done);
        tvDoneTitle = root.findViewById(R.id.tv_shop_done_title);
        rvDone = root.findViewById(R.id.rv_shop_done);

        todoAdapter = new ShoppingAdapter(false, this::onBought);
        doneAdapter = new ShoppingAdapter(true, null);
        rvTodo.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTodo.setAdapter(todoAdapter);
        rvDone.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvDone.setAdapter(doneAdapter);

        root.findViewById(R.id.btn_shop_menu).setOnClickListener(this::showMenu);
        root.findViewById(R.id.btn_shop_generate).setOnClickListener(v -> generateList());
    }

    /** Quay lại tab này (ví dụ vừa tạo danh sách ở tab Thực đơn) thì nạp lại. */
    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    // ------------------------------------------------------------ Hiển thị

    private void load() {
        List<ShoppingItem> todo = new ArrayList<>();
        List<ShoppingItem> done = new ArrayList<>();
        for (ShoppingItem item : shoppingDAO.getAll()) {
            (item.isBought() ? done : todo).add(item);
        }
        todoAdapter.setItems(todo);
        doneAdapter.setItems(done);

        int total = todo.size() + done.size();
        boolean empty = total == 0;
        layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        layoutHero.setVisibility(empty ? View.GONE : View.VISIBLE);

        LocalDate start = ShoppingWeek.getStart(requireContext());
        tvWeek.setText(getString(R.string.shoplist_week_format,
                start.format(DAY_MONTH), start.plusDays(6).format(DAY_MONTH)));
        tvProgress.setText(getString(R.string.shoplist_progress_format, done.size(), total));
        progress.setMax(Math.max(total, 1));
        progress.setProgressCompat(done.size(), true);

        boolean hasTodo = !todo.isEmpty();
        boolean hasDone = !done.isEmpty();
        tvTodoTitle.setVisibility(hasTodo ? View.VISIBLE : View.GONE);
        rvTodo.setVisibility(hasTodo ? View.VISIBLE : View.GONE);
        tvAllDone.setVisibility(!hasTodo && hasDone ? View.VISIBLE : View.GONE);
        tvDoneTitle.setVisibility(hasDone ? View.VISIBLE : View.GONE);
        rvDone.setVisibility(hasDone ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------ Hành động

    /** Chạm vào một dòng "Cần mua": đánh dấu đã mua, ShoppingDAO tự cộng vào tủ lạnh. */
    private void onBought(ShoppingItem item) {
        shoppingDAO.markBought(item.getId());
        Toast.makeText(requireContext(),
                getString(R.string.shoplist_bought_format, item.getIngredientName()), Toast.LENGTH_SHORT).show();
        load();
    }

    /** Tạo (hoặc tạo lại) danh sách cho tuần đang hiển thị. Các mục chưa mua được tính lại theo thực đơn và tủ lạnh. */
    private void generateList() {
        LocalDate start = ShoppingWeek.getStart(requireContext());
        shoppingDAO.generateForWeek(start.toString(), start.plusDays(6).toString());   // yyyy-MM-dd
        ShoppingWeek.save(requireContext(), start);
        load();
        int messageRes = todoAdapter.getItemCount() + doneAdapter.getItemCount() == 0
                ? R.string.shoplist_generated_empty : R.string.shoplist_generated;
        Toast.makeText(requireContext(), messageRes, Toast.LENGTH_SHORT).show();
    }

    private void showMenu(View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenu().add(0, MENU_REGENERATE, 0, R.string.shoplist_menu_regenerate);
        popup.getMenu().add(0, MENU_CLEAR_BOUGHT, 1, R.string.shoplist_menu_clear_bought);
        popup.setOnMenuItemClickListener(menuItem -> {
            if (menuItem.getItemId() == MENU_REGENERATE) {
                generateList();
            } else {
                shoppingDAO.deleteBought();
                Toast.makeText(requireContext(), R.string.shoplist_cleared, Toast.LENGTH_SHORT).show();
                load();
            }
            return true;
        });
        popup.show();
    }
}