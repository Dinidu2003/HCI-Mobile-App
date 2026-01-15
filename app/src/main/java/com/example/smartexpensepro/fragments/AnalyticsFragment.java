package com.example.smartexpensepro.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.smartexpensepro.R;
import com.example.smartexpensepro.firebase.FirebaseService;
import com.example.smartexpensepro.models.Expense;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Fragment for displaying expense analytics by category
 * Shows category-wise totals with progress bars (simple charts)
 * @author Member 2 - Analytics Module
 */
public class AnalyticsFragment extends Fragment {

    private LinearLayout categoriesContainer;
    private TextView totalExpensesText;
    private TextView monthlyTotalText;
    private ProgressBar loadingProgress;
    private FirebaseService firebaseService;

    private static final String[] CATEGORIES = {
            "Food", "Transport", "Shopping", "Bills", 
            "Entertainment", "Healthcare", "Education", "Other"
    };

    private static final int[] CATEGORY_COLORS = {
            Color.parseColor("#FF6B6B"),  // Food - Red
            Color.parseColor("#4ECDC4"),  // Transport - Teal
            Color.parseColor("#95E1D3"),  // Shopping - Mint
            Color.parseColor("#F38181"),  // Bills - Pink
            Color.parseColor("#AA96DA"),  // Entertainment - Purple
            Color.parseColor("#FCBAD3"),  // Healthcare - Light Pink
            Color.parseColor("#FFFFD2"),  // Education - Yellow
            Color.parseColor("#A8D8EA")   // Other - Blue
    };

    public AnalyticsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        firebaseService = FirebaseService.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);
        
        initializeViews(view);
        loadAnalytics();
        
        return view;
    }

    /**
     * Initialize UI components
     */
    private void initializeViews(View view) {
        categoriesContainer = view.findViewById(R.id.categories_container);
        totalExpensesText = view.findViewById(R.id.text_total_expenses);
        monthlyTotalText = view.findViewById(R.id.text_monthly_total);
        loadingProgress = view.findViewById(R.id.progress_loading);
    }

    /**
     * Load expenses and calculate analytics
     */
    private void loadAnalytics() {
        showLoading(true);
        
        firebaseService.getAllExpenses(new FirebaseService.ExpenseListCallback() {
            @Override
            public void onExpensesFetched(List<Expense> expenses) {
                if (isAdded()) {
                    showLoading(false);
                    calculateAndDisplayAnalytics(expenses);
                }
            }

            @Override
            public void onError(String error) {
                if (isAdded()) {
                    showLoading(false);
                    Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Calculate analytics from expense list
     * Groups expenses by category and calculates totals
     */
    private void calculateAndDisplayAnalytics(List<Expense> expenses) {
        // Calculate category totals
        Map<String, Double> categoryTotals = new HashMap<>();
        double grandTotal = 0.0;

        // Initialize all categories with 0
        for (String category : CATEGORIES) {
            categoryTotals.put(category, 0.0);
        }

        // Sum up expenses by category
        for (Expense expense : expenses) {
            String category = expense.getCategory();
            double amount = expense.getAmount();
            
            if (categoryTotals.containsKey(category)) {
                categoryTotals.put(category, categoryTotals.get(category) + amount);
            }
            grandTotal += amount;
        }

        // Display totals
        displayTotals(expenses.size(), grandTotal);
        
        // Display category breakdown
        displayCategoryBreakdown(categoryTotals, grandTotal);
    }

    /**
     * Display total expense count and amount
     */
    private void displayTotals(int count, double total) {
        totalExpensesText.setText(String.format(Locale.getDefault(), 
                "Total Expenses: %d", count));
        monthlyTotalText.setText(String.format(Locale.getDefault(), 
                "Total Amount: $%.2f", total));
    }

    /**
     * Display category breakdown with progress bars
     * Creates a simple bar chart effect using ProgressBars
     */
    private void displayCategoryBreakdown(Map<String, Double> categoryTotals, double grandTotal) {
        categoriesContainer.removeAllViews();

        if (grandTotal == 0) {
            TextView emptyText = new TextView(getContext());
            emptyText.setText("No expenses to analyze yet!");
            emptyText.setTextSize(16);
            emptyText.setPadding(16, 32, 16, 32);
            categoriesContainer.addView(emptyText);
            return;
        }

        // Create visual representation for each category
        for (int i = 0; i < CATEGORIES.length; i++) {
            String category = CATEGORIES[i];
            double amount = categoryTotals.get(category);
            
            if (amount > 0) {
                View categoryView = createCategoryView(category, amount, grandTotal, 
                        CATEGORY_COLORS[i]);
                categoriesContainer.addView(categoryView);
            }
        }
    }

    /**
     * Create a visual representation for a category
     * Shows category name, amount, percentage, and progress bar
     */
    private View createCategoryView(String category, double amount, 
                                    double grandTotal, int color) {
        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.item_category_analytics, categoriesContainer, false);

        TextView categoryName = view.findViewById(R.id.category_name);
        TextView categoryAmount = view.findViewById(R.id.category_amount);
        TextView categoryPercentage = view.findViewById(R.id.category_percentage);
        ProgressBar progressBar = view.findViewById(R.id.category_progress);

        // Calculate percentage
        double percentage = (amount / grandTotal) * 100;

        // Set data
        categoryName.setText(category);
        categoryAmount.setText(String.format(Locale.getDefault(), "$%.2f", amount));
        categoryPercentage.setText(String.format(Locale.getDefault(), "%.1f%%", percentage));
        
        // Set progress (0-100)
        progressBar.setProgress((int) percentage);
        progressBar.getProgressDrawable().setColorFilter(color, 
                android.graphics.PorterDuff.Mode.SRC_IN);

        return view;
    }

    /**
     * Show/hide loading indicator
     */
    private void showLoading(boolean show) {
        if (loadingProgress != null) {
            loadingProgress.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh analytics when fragment becomes visible
        loadAnalytics();
    }
}
