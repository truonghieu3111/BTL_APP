package com.example.cookbook.ui;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.cookbook.ui.recipe.HomeFragment;
import com.example.cookbook.ui.meal.MealPlanFragment;
import com.example.cookbook.ui.pantry.PantryFragment;
import com.example.cookbook.ui.shopping.ShoppingFragment;
import com.example.cookbook.ui.settings.SettingsFragment;
import com.example.cookbook.utils.NotificationHelper;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.cookbook.R;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });   // <-- lambda kết thúc ở đây

        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setOnItemSelectedListener(item -> {
            Fragment f;
            int id = item.getItemId();
            if (id == R.id.nav_recipe) f = new HomeFragment();
            else if (id == R.id.nav_meal) f = new MealPlanFragment();
            else if (id == R.id.nav_pantry) f = new PantryFragment();
            else if (id == R.id.nav_shopping) f = new ShoppingFragment();
            else f = new SettingsFragment();
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, f).commit();
            return true;
        });
        // Chạm lại tab đang mở thì giữ nguyên Fragment (không tải lại mất vị trí cuộn/bộ lọc)
        nav.setOnItemReselectedListener(item -> { });

        if (NotificationHelper.isExpiryNotifEnabled(this)) {
            NotificationHelper.scheduleExpiryCheck(this);
        }

        if (savedInstanceState == null) {
            boolean openPantry = getIntent().getBooleanExtra(NotificationHelper.EXTRA_OPEN_PANTRY, false);
            nav.setSelectedItemId(openPantry ? R.id.nav_pantry : R.id.nav_recipe); // mặc định HomeFragment
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent.getBooleanExtra(NotificationHelper.EXTRA_OPEN_PANTRY, false)) {
            BottomNavigationView nav = findViewById(R.id.bottom_nav);
            nav.setSelectedItemId(R.id.nav_pantry);
        }
    }
}