package com.example.cookbook.ui.meal;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.cookbook.R;
import com.example.cookbook.adapter.MealPlanPagerAdapter;
import com.example.cookbook.database.MealPlanDAO;
import com.example.cookbook.database.ShoppingDAO;
import com.example.cookbook.utils.ShoppingWeek;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

/** [B] Tab Thực đơn tuần (màn 06): dải 7 ô ngày đồng bộ ViewPager2, sao chép tuần, tạo đi chợ. */
public class MealPlanFragment extends Fragment {

    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("dd/MM");
    private static final DateTimeFormatter DAY_ONLY = DateTimeFormatter.ofPattern("dd");
    private static final String STATE_WEEK_START = "week_start";
    private static final String STATE_DAY_INDEX = "day_index";
    private static final int MENU_COPY_WEEK = 1;

    private LocalDate weekStart;   // thứ Hai của tuần đang xem
    private ViewPager2 pager;
    private LinearLayout dayStrip;
    private TextView tvRange;
    private String[] weekdays;
    private final LinearLayout[] dayCells = new LinearLayout[7];
    private final TextView[] dayLabels = new TextView[7];
    private final TextView[] dayNumbers = new TextView[7];
    private int selectedDayIndex = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_meal_plan, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        pager = view.findViewById(R.id.pager_meal_days);
        dayStrip = view.findViewById(R.id.ll_meal_day_strip);
        tvRange = view.findViewById(R.id.tv_meal_week_range);
        weekdays = getResources().getStringArray(R.array.meal_weekday_short);

        view.findViewById(R.id.btn_meal_generate_shopping)
                .setOnClickListener(v -> generateShoppingList());
        view.findViewById(R.id.btn_meal_menu).setOnClickListener(this::showMenu);

        if (savedInstanceState != null) {
            if (savedInstanceState.containsKey(STATE_WEEK_START)) {
                weekStart = LocalDate.parse(savedInstanceState.getString(STATE_WEEK_START));
            }
            selectedDayIndex = savedInstanceState.getInt(STATE_DAY_INDEX, -1);
        }
        if (weekStart == null) {
            weekStart = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        }
        view.findViewById(R.id.btn_meal_prev_week).setOnClickListener(v -> {
            weekStart = weekStart.minusWeeks(1);
            selectedDayIndex = -1;
            showWeek();
        });
        view.findViewById(R.id.btn_meal_next_week).setOnClickListener(v -> {
            weekStart = weekStart.plusWeeks(1);
            selectedDayIndex = -1;
            showWeek();
        });

        buildDayStrip();
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                highlightDay(position);
            }
        });
        showWeek();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (weekStart != null) {
            outState.putString(STATE_WEEK_START, weekStart.toString());
        }
        outState.putInt(STATE_DAY_INDEX, selectedDayIndex);
    }

    private void buildDayStrip() {
        dayStrip.removeAllViews();
        int margin = dp(3);
        int vPad = dp(10);
        for (int i = 0; i < 7; i++) {
            final int index = i;
            LinearLayout cell = new LinearLayout(requireContext());
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(margin, 0, margin, 0);
            cell.setLayoutParams(lp);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(0, vPad, 0, vPad);
            cell.setClickable(true);
            cell.setFocusable(true);
            cell.setOnClickListener(v -> pager.setCurrentItem(index, true));

            TextView tvWeekday = new TextView(requireContext());
            tvWeekday.setText(weekdays[i]);
            tvWeekday.setTextSize(12);
            tvWeekday.setGravity(Gravity.CENTER);

            TextView tvDay = new TextView(requireContext());
            tvDay.setTextSize(16);
            tvDay.setTypeface(null, Typeface.BOLD);
            tvDay.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams dayLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dayLp.topMargin = dp(2);
            tvDay.setLayoutParams(dayLp);

            cell.addView(tvWeekday);
            cell.addView(tvDay);
            dayStrip.addView(cell);
            dayCells[i] = cell;
            dayLabels[i] = tvWeekday;
            dayNumbers[i] = tvDay;
        }
    }

    private void highlightDay(int index) {
        if (!isAdded() || index < 0 || index >= 7) {
            return;
        }
        selectedDayIndex = index;
        int white = ContextCompat.getColor(requireContext(), R.color.white);
        int primaryText = ContextCompat.getColor(requireContext(), R.color.recipe_text_primary);
        int secondaryText = ContextCompat.getColor(requireContext(), R.color.recipe_text_secondary);
        for (int i = 0; i < 7; i++) {
            boolean selected = i == index;
            dayCells[i].setBackgroundResource(selected
                    ? R.drawable.meal_day_selected_bg : R.drawable.meal_day_unselected_bg);
            dayLabels[i].setTextColor(selected ? white : secondaryText);
            dayNumbers[i].setTextColor(selected ? white : primaryText);
        }
    }

    private void showMenu(View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenu().add(0, MENU_COPY_WEEK, 0, R.string.meal_copy_next_week);
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == MENU_COPY_WEEK) {
                confirmCopyWeek();
                return true;
            }
            return false;
        });
        popup.show();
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
                        selectedDayIndex = -1;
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

        for (int i = 0; i < 7; i++) {
            dayNumbers[i].setText(weekStart.plusDays(i).format(DAY_ONLY));
        }

        pager.setAdapter(new MealPlanPagerAdapter(this, weekStart));

        // Khôi phục ngày đang chọn khi xoay màn hình; tuần mới thì mở hôm nay hoặc thứ Hai
        int initialIndex;
        if (selectedDayIndex >= 0 && selectedDayIndex < 7) {
            initialIndex = selectedDayIndex;
        } else {
            long offset = ChronoUnit.DAYS.between(weekStart, LocalDate.now());
            initialIndex = offset >= 0 && offset < 7 ? (int) offset : 0;
        }
        pager.setCurrentItem(initialIndex, false);
        highlightDay(initialIndex);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
