package com.example.smartexpensepro.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.smartexpensepro.R;
import com.example.smartexpensepro.api.ApiService;
import com.example.smartexpensepro.firebase.FirebaseService;
import com.example.smartexpensepro.models.Expense;
import com.google.gson.JsonObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Fragment for currency conversion
 * Converts total monthly expenses to different currencies
 * Uses Exchange Rate API for live conversion rates
 * @author Member 3 - Currency Converter Module
 */
public class CurrencyFragment extends Fragment {

    private TextView totalExpensesText;
    private TextView convertedAmountText;
    private TextView exchangeRateText;
    private TextView lastUpdatedText;
    private Spinner currencySpinner;
    private Button convertButton;
    private ProgressBar loadingProgress;

    private ApiService apiService;
    private FirebaseService firebaseService;
    private double totalExpenses = 0.0;

    // Supported currencies
    private static final String[] CURRENCIES = {
            "USD", "EUR", "GBP", "JPY", "AUD", "CAD", 
            "CHF", "CNY", "INR", "SGD", "HKD", "NZD"
    };

    private static final String[] CURRENCY_NAMES = {
            "US Dollar", "Euro", "British Pound", "Japanese Yen", 
            "Australian Dollar", "Canadian Dollar", "Swiss Franc", 
            "Chinese Yuan", "Indian Rupee", "Singapore Dollar",
            "Hong Kong Dollar", "New Zealand Dollar"
    };

    public CurrencyFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiService = ApiService.getInstance();
        firebaseService = FirebaseService.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_currency, container, false);
        
        initializeViews(view);
        setupCurrencySpinner();
        loadTotalExpenses();
        
        return view;
    }

    /**
     * Initialize UI components
     */
    private void initializeViews(View view) {
        totalExpensesText = view.findViewById(R.id.text_total_expenses);
        convertedAmountText = view.findViewById(R.id.text_converted_amount);
        exchangeRateText = view.findViewById(R.id.text_exchange_rate);
        lastUpdatedText = view.findViewById(R.id.text_last_updated);
        currencySpinner = view.findViewById(R.id.spinner_currency);
        convertButton = view.findViewById(R.id.btn_convert);
        loadingProgress = view.findViewById(R.id.progress_loading);

        convertButton.setOnClickListener(v -> performConversion());
    }

    /**
     * Set up currency spinner with currency codes and names
     */
    private void setupCurrencySpinner() {
        // Create display strings (e.g., "USD - US Dollar")
        String[] displayItems = new String[CURRENCIES.length];
        for (int i = 0; i < CURRENCIES.length; i++) {
            displayItems[i] = CURRENCIES[i] + " - " + CURRENCY_NAMES[i];
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, displayItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        currencySpinner.setAdapter(adapter);

        // Auto-convert when currency is selected
        currencySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                // Auto-convert after initial load
                if (totalExpenses > 0) {
                    performConversion();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    /**
     * Load total expenses from Firebase
     * Calculates sum of all expenses
     */
    private void loadTotalExpenses() {
        showLoading(true);
        
        firebaseService.getAllExpenses(new FirebaseService.ExpenseListCallback() {
            @Override
            public void onExpensesFetched(List<Expense> expenses) {
                if (isAdded()) {
                    showLoading(false);
                    calculateTotal(expenses);
                }
            }

            @Override
            public void onError(String error) {
                if (isAdded()) {
                    showLoading(false);
                    Toast.makeText(getContext(), "Error loading expenses: " + error, 
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Calculate total of all expenses
     */
    private void calculateTotal(List<Expense> expenses) {
        totalExpenses = 0.0;
        for (Expense expense : expenses) {
            totalExpenses += expense.getAmount();
        }

        // Display total in USD (base currency)
        totalExpensesText.setText(String.format(Locale.getDefault(), 
                "Total Expenses: $%.2f USD", totalExpenses));

        // If expenses exist and currency is selected, auto-convert
        if (totalExpenses > 0 && currencySpinner.getSelectedItemPosition() >= 0) {
            performConversion();
        }
    }

    /**
     * Perform currency conversion using API
     * Converts from USD to selected currency
     */
    private void performConversion() {
        if (totalExpenses <= 0) {
            Toast.makeText(getContext(), "No expenses to convert", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPosition = currencySpinner.getSelectedItemPosition();
        String targetCurrency = CURRENCIES[selectedPosition];

        showLoading(true);
        convertButton.setEnabled(false);

        // Convert from USD to target currency
        apiService.convertCurrency(totalExpenses, "USD", targetCurrency, 
                new ApiService.ConversionCallback() {
            @Override
            public void onConversionSuccess(double convertedAmount, double rate, 
                                          String fromCurrency, String toCurrency) {
                if (isAdded()) {
                    showLoading(false);
                    convertButton.setEnabled(true);
                    displayConversionResult(convertedAmount, rate, toCurrency);
                }
            }

            @Override
            public void onConversionFailure(String error) {
                if (isAdded()) {
                    showLoading(false);
                    convertButton.setEnabled(true);
                    Toast.makeText(getContext(), "Conversion failed: " + error, 
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Display conversion results
     * Shows converted amount, exchange rate, and timestamp
     */
    private void displayConversionResult(double convertedAmount, double rate, String currency) {
        // Display converted amount
        convertedAmountText.setText(String.format(Locale.getDefault(), 
                "%.2f %s", convertedAmount, currency));
        convertedAmountText.setVisibility(View.VISIBLE);

        // Display exchange rate
        exchangeRateText.setText(String.format(Locale.getDefault(), 
                "Exchange Rate: 1 USD = %.4f %s", rate, currency));
        exchangeRateText.setVisibility(View.VISIBLE);

        // Display timestamp
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm:ss", 
                Locale.getDefault());
        String timestamp = dateFormat.format(new Date());
        lastUpdatedText.setText("Last updated: " + timestamp);
        lastUpdatedText.setVisibility(View.VISIBLE);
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
        // Refresh total when fragment becomes visible
        loadTotalExpenses();
    }
}
