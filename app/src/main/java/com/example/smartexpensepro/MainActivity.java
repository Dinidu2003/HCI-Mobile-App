package com.example.smartexpensepro;

import android.os.Bundle;
import android.view.MenuItem;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.smartexpensepro.fragments.AnalyticsFragment;
import com.example.smartexpensepro.fragments.CurrencyFragment;
import com.example.smartexpensepro.fragments.ExpenseFragment;
import com.example.smartexpensepro.fragments.NewsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Main Activity with BottomNavigationView
 * Manages navigation between 4 main fragments:
 * - ExpenseFragment (Member 1)
 * - AnalyticsFragment (Member 2)
 * - CurrencyFragment (Member 3)
 * - NewsFragment (Member 4)
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize BottomNavigationView
        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(navigationItemSelectedListener);

        // Load default fragment (ExpenseFragment)
        if (savedInstanceState == null) {
            loadFragment(new ExpenseFragment());
        }
    }

    /**
     * Navigation item click listener
     * Switches between fragments based on menu item selection
     */
    private BottomNavigationView.OnItemSelectedListener navigationItemSelectedListener =
            new BottomNavigationView.OnItemSelectedListener() {
        @Override
        public boolean onNavigationItemSelected(@NonNull MenuItem item) {
            Fragment selectedFragment = null;

            int itemId = item.getItemId();
            if (itemId == R.id.nav_expenses) {
                selectedFragment = new ExpenseFragment();
            } else if (itemId == R.id.nav_analytics) {
                selectedFragment = new AnalyticsFragment();
            } else if (itemId == R.id.nav_currency) {
                selectedFragment = new CurrencyFragment();
            } else if (itemId == R.id.nav_news) {
                selectedFragment = new NewsFragment();
            }

            if (selectedFragment != null) {
                loadFragment(selectedFragment);
                return true;
            }
            return false;
        }
    };

    /**
     * Load fragment into container
     * @param fragment Fragment to display
     */
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
