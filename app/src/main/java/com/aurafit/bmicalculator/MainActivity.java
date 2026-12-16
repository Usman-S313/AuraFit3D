package com.aurafit.bmicalculator;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.aurafit.bmicalculator.databinding.ActivityMainBinding;
import com.aurafit.bmicalculator.fragment.BmiCalculatorFragment;
import com.aurafit.bmicalculator.fragment.HistoryFragment;
import com.aurafit.bmicalculator.fragment.HomeFragment;
import com.aurafit.bmicalculator.fragment.PlanFragment;
import com.aurafit.bmicalculator.fragment.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Default fragment: HomeFragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                selectedFragment = new HomeFragment();
            } else if (itemId == R.id.nav_calculator) {
                selectedFragment = new BmiCalculatorFragment();
            } else if (itemId == R.id.nav_plan) {
                selectedFragment = new PlanFragment();
            } else if (itemId == R.id.nav_history) {
                selectedFragment = new HistoryFragment();
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = new ProfileFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        });
    }

    public void selectBottomNavItem(int navItemId) {
        binding.bottomNavigation.setSelectedItemId(navItemId);
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
