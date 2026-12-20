package com.example.cookbook.ui.meal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.cookbook.R;
import com.example.cookbook.adapter.MealPlanPagerAdapter;
import com.example.cookbook.utils.ShoppingWeek;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import android.widget.Toast;
import com.example.cookbook.database.MealPlanDAO;
import com.example.cookbook.database.ShoppingDAO;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** [B] Tab Thực đơn: chọn tuần, mỗi ngày một tab (ViewPager2 + TabLayoutMediator). */
public class MealPlanFragment extends Fragment {

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd/MM");
    private static final String STATE_WEEK_START = "week_start";

    private LocalDate weekStart;   // thứ Hai của tuần đang xem
    private ViewPager2 pager;
    private TabLayout tabs;
    private TextView tvRange;
    private TabLayoutMediator mediator;
    private String[] weekdays;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_meal_plan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        view.findViewById(R.id.btn_meal_generate_shopping)
                .setOnClickListener(v -> generateShoppingList());
        view.findViewById(R.id.btn_meal_copy_week)
                .setOnClickListener(v -> confirmCopyWeek());
        super.onViewCreated(view, savedInstanceState);
        pager = view.findViewById(R.id.pager_meal_days);
        tabs = view.findViewById(R.id.tab_meal_days);
        tvRange = view.findViewById(R.id.tv_meal_week_range);
        weekdays = getResources().getStringArray(R.array.meal_weekday_short);

        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_WEEK_START)) {
            weekStart = LocalDate.parse(savedInstanceState.getString(STATE_WEEK_START));
        }
        if (weekStart == null) {
            weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        }
        view.findViewById(R.id.btn_meal_prev_week).setOnClickListener(v -> {
            weekStart = weekStart.minusWeeks(1);
            showWeek();
        });
        view.findViewById(R.id.btn_meal_next_week).setOnClickListener(v -> {
            weekStart = weekStart.plusWeeks(1);
            showWeek();
        });
        showWeek();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (weekStart != null) {
            outState.putString(STATE_WEEK_START, weekStart.toString());
        }
    }

    /** B-15: Xác nhận và sao chép toàn bộ món của tuần đang xem sang tuần sau. */
    private void confirmCopyWeek() {
        String start = weekStart.toString();
        String end = weekStart.plusDays(6).toString();
        MealPlanDAO mealPlanDAO = new MealPlanDAO(requireContext());
        if (mealPlanDAO.getByRange(start, end).isEmpty()) {
            Toast.makeText(requireContext(), R.string.meal_copy_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.meal_copy_confirm_title)
                .setMessage(R.string.meal_copy_confirm_message)
                .setPositiveButton(R.string.meal_copy_confirm_action, (d, w) -> {
                    int copied = mealPlanDAO.copyWeekToNext(start, end);
                    if (copied == 0) {
                        Toast.makeText(requireContext(), R.string.meal_copy_none_added, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(requireContext(),
                                getString(R.string.meal_copy_done, copied), Toast.LENGTH_SHORT).show();
                        weekStart = weekStart.plusWeeks(1);
                        showWeek();
                    }
                })
                .setNegativeButton(R.string.meal_cancel, null)
                .show();
    }
    /** Tạo danh sách đi chợ cho tuần đang xem rồi chuyển sang tab Đi chợ. */
    private void generateShoppingList() {
        String start = weekStart.toString();
        String end = weekStart.plusDays(6).toString();
        if (new MealPlanDAO(requireContext()).getByRange(start, end).isEmpty()) {
            Toast.makeText(requireContext(), R.string.meal_shopping_no_meals, Toast.LENGTH_SHORT).show();
            return;
        }
        ShoppingDAO dao = new ShoppingDAO(requireContext());
        dao.generateForWeek(start, end);
        ShoppingWeek.save(requireContext(), weekStart);
        int missing = dao.countUnbought();
        if (missing == 0) {
            Toast.makeText(requireContext(), R.string.meal_shopping_enough, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(requireContext(),
                getString(R.string.meal_shopping_done, missing), Toast.LENGTH_SHORT).show();
        BottomNavigationView nav = requireActivity().findViewById(R.id.bottom_nav);
        nav.setSelectedItemId(R.id.nav_shopping);
    }

    private void showWeek() {
        LocalDate weekEnd = weekStart.plusDays(6);
        tvRange.setText(getString(R.string.meal_week_range,
                weekStart.format(SHORT), weekEnd.format(SHORT)));

        pager.setAdapter(new MealPlanPagerAdapter(this, weekStart));
        if (mediator != null) {
            mediator.detach();
        }
        mediator = new TabLayoutMediator(tabs, pager, (tab, position) ->
                tab.setText(weekdays[position] + "\n" + weekStart.plusDays(position).format(SHORT)));
        mediator.attach();

        // Tuần hiện tại thì mở sẵn ngày hôm nay, tuần khác thì mở thứ Hai
        long offset = ChronoUnit.DAYS.between(weekStart, LocalDate.now());
        pager.setCurrentItem(offset >= 0 && offset < 7 ? (int) offset : 0, false);
    }
}