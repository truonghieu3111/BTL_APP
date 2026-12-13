package com.example.cookbook.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.cookbook.ui.meal.DayPageFragment;

import java.time.LocalDate;

/** [B] ViewPager2: 7 trang, mỗi trang là một ngày của tuần bắt đầu từ weekStart. */
public class MealPlanPagerAdapter extends FragmentStateAdapter {

    private final LocalDate weekStart;

    public MealPlanPagerAdapter(@NonNull Fragment host, LocalDate weekStart) {
        super(host);
        this.weekStart = weekStart;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return DayPageFragment.newInstance(weekStart.plusDays(position).toString());
    }

    @Override
    public int getItemCount() {
        return 7;
    }

    // Id theo ngày thực tế (không theo vị trí) để đổi tuần thì trang cũ không bị dùng lại
    @Override
    public long getItemId(int position) {
        return weekStart.plusDays(position).toEpochDay();
    }

    @Override
    public boolean containsItem(long itemId) {
        long start = weekStart.toEpochDay();
        return itemId >= start && itemId < start + 7;
    }
}