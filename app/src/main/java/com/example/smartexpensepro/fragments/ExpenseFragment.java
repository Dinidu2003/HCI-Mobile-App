package com.example.smartexpensepro.fragments;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartexpensepro.R;
import com.example.smartexpensepro.adapters.ExpenseAdapter;
import com.example.smartexpensepro.firebase.FirebaseService;
import com.example.smartexpensepro.models.Expense;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.Calendar;
import java.util.List;

/**
 * Fragment for managing expenses (CRUD operations)
 * Displays list of expenses in RecyclerView
 * Allows adding, editing, and deleting expenses
 * @author Member 1 - Expense CRUD Module
 */
public class ExpenseFragment extends Fragment implements ExpenseAdapter.OnExpenseClickListener {

    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private FloatingActionButton fabAdd;
    private FirebaseService firebaseService;

    // Expense categories
    private static final String[] CATEGORIES = {
            "Food", "Transport", "Shopping", "Bills", 
            "Entertainment", "Healthcare", "Education", "Other"
    };

    public ExpenseFragment() {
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
        View view = inflater.inflate(R.layout.fragment_expense, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        loadExpenses();
        
        return view;
    }

    /**
     * Initialize UI components
     */
    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_expenses);
        fabAdd = view.findViewById(R.id.fab_add_expense);

        fabAdd.setOnClickListener(v -> showAddExpenseDialog());
    }

    /**
     * Set up RecyclerView with adapter
     */
    private void setupRecyclerView() {
        adapter = new ExpenseAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    /**
     * Load expenses from Firebase
     */
    private void loadExpenses() {
        firebaseService.listenToExpenses(new FirebaseService.ExpenseListCallback() {
            @Override
            public void onExpensesFetched(List<Expense> expenses) {
                if (isAdded()) {
                    adapter.setExpenses(expenses);
                    
                    // Show empty state if no expenses
                    if (expenses.isEmpty()) {
                        Toast.makeText(getContext(), "No expenses yet. Add your first expense!", 
                                Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onError(String error) {
                if (isAdded()) {
                    Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Show dialog to add new expense
     */
    private void showAddExpenseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_add_expense, null);

        EditText titleInput = dialogView.findViewById(R.id.input_title);
        EditText amountInput = dialogView.findViewById(R.id.input_amount);
        Spinner categorySpinner = dialogView.findViewById(R.id.spinner_category);
        Button btnDate = dialogView.findViewById(R.id.btn_select_date);

        // Set up category spinner
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, CATEGORIES);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        // Date selection
        final long[] selectedTimestamp = {System.currentTimeMillis()};
        btnDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(),
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        selectedTimestamp[0] = calendar.getTimeInMillis();
                        btnDate.setText(dayOfMonth + "/" + (month + 1) + "/" + year);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });

        builder.setView(dialogView)
                .setTitle("Add New Expense")
                .setPositiveButton("Add", (dialog, which) -> {
                    String title = titleInput.getText().toString().trim();
                    String amountStr = amountInput.getText().toString().trim();
                    String category = categorySpinner.getSelectedItem().toString();

                    if (validateInput(title, amountStr)) {
                        double amount = Double.parseDouble(amountStr);
                        addExpense(title, category, amount, selectedTimestamp[0]);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Show dialog to edit existing expense
     */
    private void showEditExpenseDialog(Expense expense, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_add_expense, null);

        EditText titleInput = dialogView.findViewById(R.id.input_title);
        EditText amountInput = dialogView.findViewById(R.id.input_amount);
        Spinner categorySpinner = dialogView.findViewById(R.id.spinner_category);

        // Pre-fill current values
        titleInput.setText(expense.getTitle());
        amountInput.setText(String.valueOf(expense.getAmount()));

        // Set up category spinner
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, CATEGORIES);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        // Set current category
        int categoryPosition = getCategoryPosition(expense.getCategory());
        categorySpinner.setSelection(categoryPosition);

        builder.setView(dialogView)
                .setTitle("Edit Expense")
                .setPositiveButton("Update", (dialog, which) -> {
                    String title = titleInput.getText().toString().trim();
                    String amountStr = amountInput.getText().toString().trim();
                    String category = categorySpinner.getSelectedItem().toString();

                    if (validateInput(title, amountStr)) {
                        double amount = Double.parseDouble(amountStr);
                        updateExpense(expense.getId(), title, category, amount, 
                                expense.getTimestamp());
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Validate user input
     */
    private boolean validateInput(String title, String amountStr) {
        if (title.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a title", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (amountStr.isEmpty()) {
            Toast.makeText(getContext(), "Please enter an amount", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                Toast.makeText(getContext(), "Amount must be greater than 0", 
                        Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid amount format", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    /**
     * Add new expense to Firebase
     */
    private void addExpense(String title, String category, double amount, long timestamp) {
        Expense expense = new Expense(null, title, category, amount, timestamp, "default_user");
        
        firebaseService.addExpense(expense, new FirebaseService.FirebaseCallback() {
            @Override
            public void onSuccess(String message) {
                if (isAdded()) {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(String error) {
                if (isAdded()) {
                    Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Update existing expense in Firebase
     */
    private void updateExpense(String id, String title, String category, 
                              double amount, long timestamp) {
        Expense expense = new Expense(id, title, category, amount, timestamp, "default_user");
        
        firebaseService.updateExpense(expense, new FirebaseService.FirebaseCallback() {
            @Override
            public void onSuccess(String message) {
                if (isAdded()) {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(String error) {
                if (isAdded()) {
                    Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Delete expense from Firebase
     */
    private void deleteExpense(Expense expense) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete this expense?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    firebaseService.deleteExpense(expense.getId(), 
                            new FirebaseService.FirebaseCallback() {
                        @Override
                        public void onSuccess(String message) {
                            if (isAdded()) {
                                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(String error) {
                            if (isAdded()) {
                                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Get category position in array
     */
    private int getCategoryPosition(String category) {
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(category)) {
                return i;
            }
        }
        return 0;
    }

    // Adapter click listeners
    @Override
    public void onItemClick(Expense expense) {
        // Handle item click if needed
    }

    @Override
    public void onEditClick(Expense expense, int position) {
        showEditExpenseDialog(expense, position);
    }

    @Override
    public void onDeleteClick(Expense expense, int position) {
        deleteExpense(expense);
    }
}
