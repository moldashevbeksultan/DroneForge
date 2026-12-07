package com.example.droneforge.activities;

import android.content.Context;
import android.content.IntentFilter;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.OnBackPressedCallback;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Lifecycle;

import com.example.droneforge.R;
import com.example.droneforge.databinding.ActivityMainBinding;
import com.example.droneforge.fragments.BuilderFragment;
import com.example.droneforge.fragments.CatalogFragment;
import com.example.droneforge.fragments.MyBuildsFragment;
import com.example.droneforge.fragments.ProfileFragment;
import com.example.droneforge.fragments.SimulatorFragment;
import com.example.droneforge.receivers.BatteryReceiver;
import com.example.droneforge.utils.LanguageManager;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    private static final String STATE_SELECTED_NAVIGATION_ITEM_ID =
            "selectedNavigationItemId";
    private static final String STATE_DEVICE_STATUS_RESOURCE = "deviceStatusResource";

    private ActivityMainBinding binding;
    private Fragment currentFragment;
    private BatteryReceiver batteryReceiver;
    private boolean batteryReceiverRegistered;
    private int selectedNavigationItemId = R.id.nav_catalog;
    private int deviceStatusResource = R.string.device_events_default;
    private OnBackPressedCallback navigationBackCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.mainToolbar);
        MenuHost menuHost = this;
        menuHost.addMenuProvider(new MenuProvider() {
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
                menuInflater.inflate(R.menu.menu_language, menu);
            }

            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.action_language) {
                    LanguageManager.showLanguageDialog(MainActivity.this);
                    return true;
                }
                return false;
            }
        }, this, Lifecycle.State.RESUMED);
        batteryReceiver = new BatteryReceiver(new BatteryReceiver.StatusListener() {
            @Override
            public void onDeviceStatusChanged(int messageResource) {
                deviceStatusResource = messageResource;
                if (binding != null) {
                    binding.textSystemStatus.setText(messageResource);
                    binding.textSystemStatus.setVisibility(android.view.View.VISIBLE);
                }
            }
        });
        binding.textSystemStatus.setText(deviceStatusResource);

        if (savedInstanceState == null) {
            showFragment(new CatalogFragment());
        } else {
            deviceStatusResource = savedInstanceState.getInt(
                    STATE_DEVICE_STATUS_RESOURCE, R.string.device_events_default);
            binding.textSystemStatus.setText(deviceStatusResource);
            binding.textSystemStatus.setVisibility(android.view.View.VISIBLE);
            selectedNavigationItemId = savedInstanceState.getInt(
                    STATE_SELECTED_NAVIGATION_ITEM_ID, R.id.nav_catalog);
            currentFragment = getSupportFragmentManager().findFragmentById(
                    R.id.mainFragmentContainer);
            if (currentFragment == null) {
                selectedNavigationItemId = R.id.nav_catalog;
                showFragment(new CatalogFragment());
            }
        }
        binding.bottomNavigation.setSelectedItemId(selectedNavigationItemId);

        binding.bottomNavigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_catalog) {
                    showFragment(new CatalogFragment());
                } else if (itemId == R.id.nav_builder) {
                    showFragment(new BuilderFragment());
                } else if (itemId == R.id.nav_simulator) {
                    showFragment(new SimulatorFragment());
                } else if (itemId == R.id.nav_builds) {
                    showFragment(new MyBuildsFragment());
                } else if (itemId == R.id.nav_profile) {
                    showFragment(new ProfileFragment());
                }
                selectedNavigationItemId = itemId;
                navigationBackCallback.setEnabled(itemId != R.id.nav_catalog);
                return true;
            }
        });

        navigationBackCallback = new OnBackPressedCallback(
                selectedNavigationItemId != R.id.nav_catalog) {
            @Override
            public void handleOnBackPressed() {
                if (selectedNavigationItemId != R.id.nav_catalog) {
                    binding.bottomNavigation.setSelectedItemId(R.id.nav_catalog);
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, navigationBackCallback);
    }

    @Override
    protected void onStart() {
        super.onStart();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(android.content.Intent.ACTION_BATTERY_LOW);
        intentFilter.addAction(android.content.Intent.ACTION_AIRPLANE_MODE_CHANGED);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(batteryReceiver, intentFilter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(batteryReceiver, intentFilter);
        }
        batteryReceiverRegistered = true;
        Log.d("DroneBattery", "Динамический BatteryReceiver зарегистрирован.");
    }

    @Override
    protected void onStop() {
        if (batteryReceiverRegistered) {
            unregisterReceiver(batteryReceiver);
            batteryReceiverRegistered = false;
            Log.d("DroneBattery", "Динамический BatteryReceiver снят с регистрации.");
        }
        super.onStop();
    }

    private void showFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        if (currentFragment != null
                && currentFragment.getClass().equals(fragment.getClass())) {
            return;
        }
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.mainFragmentContainer, fragment,
                fragment.getClass().getSimpleName()).commit();
        currentFragment = fragment;
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putInt(STATE_SELECTED_NAVIGATION_ITEM_ID, selectedNavigationItemId);
        outState.putInt(STATE_DEVICE_STATUS_RESOURCE, deviceStatusResource);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        binding = null;
        super.onDestroy();
    }
}
