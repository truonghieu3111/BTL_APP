package com.example.cookbook.ui.settings;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.cookbook.R;
import com.example.cookbook.ui.recipe.CategoryManageActivity;
import com.example.cookbook.utils.NotificationHelper;
import com.google.android.material.materialswitch.MaterialSwitch;

/**
 * [B] SettingsFragment: Tab Cài đặt (bật/tắt nhắc hạn sử dụng, quản lý danh mục, thông tin app).
 */
public class SettingsFragment extends Fragment {

    private MaterialSwitch switchExpiryNotif;
    private boolean updatingSwitch;

    private final ActivityResultLauncher<String> notifPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    NotificationHelper.setExpiryNotifEnabled(requireContext(), true);
                } else {
                    setSwitchCheckedSilently(false);
                    NotificationHelper.setExpiryNotifEnabled(requireContext(), false);
                    Toast.makeText(requireContext(), R.string.settings_expiry_notif_denied, Toast.LENGTH_LONG).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        switchExpiryNotif = view.findViewById(R.id.switch_expiry_notif);
        syncSwitchState();
        switchExpiryNotif.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (updatingSwitch) {
                return;
            }
            if (!isChecked) {
                NotificationHelper.setExpiryNotifEnabled(requireContext(), false);
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                return;
            }
            NotificationHelper.setExpiryNotifEnabled(requireContext(), true);
        });

        view.findViewById(R.id.btn_settings_category_manage).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), CategoryManageActivity.class)));

        TextView tvVersion = view.findViewById(R.id.tv_settings_version);
        tvVersion.setText(getAppVersionName());
    }

    @Override
    public void onResume() {
        super.onResume();
        syncSwitchState();
    }

    private void syncSwitchState() {
        boolean enabled = NotificationHelper.isExpiryNotifEnabled(requireContext());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            enabled = false;
        }
        setSwitchCheckedSilently(enabled);
    }

    private void setSwitchCheckedSilently(boolean checked) {
        updatingSwitch = true;
        switchExpiryNotif.setChecked(checked);
        updatingSwitch = false;
    }

    private String getAppVersionName() {
        try {
            PackageInfo info = requireContext().getPackageManager()
                    .getPackageInfo(requireContext().getPackageName(), 0);
            return info.versionName != null ? info.versionName : "1.0";
        } catch (PackageManager.NameNotFoundException e) {
            return "1.0";
        }
    }
}