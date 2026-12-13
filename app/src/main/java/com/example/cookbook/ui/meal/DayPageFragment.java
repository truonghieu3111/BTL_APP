package com.example.cookbook.ui.meal;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cookbook.R;
import com.example.cookbook.adapter.MealSlotAdapter;
import com.example.cookbook.database.MealPlanDAO;
import com.example.cookbook.model.MealPlan;

/** [B] Một trang trong ViewPager2: 3 bữa của một ngày. */
public class DayPageFragment extends Fragment {

    private static final String ARG_DATE = "date";

    private MealPlanDAO dao;
    private MealSlotAdapter adapter;
    private String date;

    public static DayPageFragment newInstance(String date) {
        DayPageFragment f = new DayPageFragment();
        Bundle args = new Bundle();
        args.putString(ARG_DATE, date);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_meal_day, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        date = requireArguments().getString(ARG_DATE);
        dao = new MealPlanDAO(requireContext());

        adapter = new MealSlotAdapter(new MealSlotAdapter.Listener() {
            @Override
            public void onAddDish(String mealType) {
                Intent intent = new Intent(requireContext(), PickRecipeActivity.class);
                intent.putExtra(PickRecipeActivity.EXTRA_DATE, date);
                intent.putExtra(PickRecipeActivity.EXTRA_MEAL_TYPE, mealType);
                startActivity(intent);
            }

            @Override
            public void onDeleteDish(MealPlan meal) {
                confirmDelete(meal);
            }
        });
        RecyclerView rv = (RecyclerView) view;
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);
    }

    /** Quay lại từ màn chọn món thì tải lại. */
    @Override
    public void onResume() {
        super.onResume();
        adapter.setMeals(dao.getByDate(date));
    }

    private void confirmDelete(MealPlan meal) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.meal_delete_title)
                .setMessage(getString(R.string.meal_delete_message, meal.getRecipeName()))
                .setPositiveButton(R.string.meal_delete_confirm, (d, w) -> {
                    dao.delete(meal.getId());
                    adapter.setMeals(dao.getByDate(date));
                })
                .setNegativeButton(R.string.meal_cancel, null)
                .show();
    }
}