package com.cybershield.ai.activities;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.cybershield.ai.R;
import com.cybershield.ai.fragments.AcademyFragment;
import com.cybershield.ai.fragments.AiAssistantFragment;
import com.cybershield.ai.fragments.DashboardFragment;
import com.cybershield.ai.fragments.DefenseHubFragment;
import com.cybershield.ai.fragments.ScannerHubFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Primary host activity managing BottomNavigationView across the 5 core tabs.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNavigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment target;
            if (id == R.id.nav_ai) {
                target = new AiAssistantFragment();
            } else if (id == R.id.nav_scanner) {
                target = new ScannerHubFragment();
            } else if (id == R.id.nav_defense) {
                target = new DefenseHubFragment();
            } else if (id == R.id.nav_academy) {
                target = new AcademyFragment();
            } else {
                target = new DashboardFragment();
            }
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragmentContainer, target)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    public void switchToTab(int menuItemId) {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(menuItemId);
        }
    }
}
