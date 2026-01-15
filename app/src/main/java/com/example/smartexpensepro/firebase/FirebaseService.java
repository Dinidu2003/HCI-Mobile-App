package com.example.smartexpensepro.firebase;

import android.util.Log;
import com.example.smartexpensepro.models.Expense;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

/**
 * Firebase Service for managing Expense data
 * Handles all CRUD operations with Firebase Firestore
 * @author Member 1 - Expense CRUD Module
 */
public class FirebaseService {
    private static final String TAG = "FirebaseService";
    private static final String COLLECTION_EXPENSES = "expenses";
    
    private FirebaseFirestore db;
    private static FirebaseService instance;

    /**
     * Singleton pattern to ensure single Firebase instance
     */
    private FirebaseService() {
        db = FirebaseFirestore.getInstance();
    }

    /**
     * Get singleton instance of FirebaseService
     * @return FirebaseService instance
     */
    public static synchronized FirebaseService getInstance() {
        if (instance == null) {
            instance = new FirebaseService();
        }
        return instance;
    }

    /**
     * Add a new expense to Firebase
     * @param expense Expense object to add
     * @param callback Callback for success/failure
     */
    public void addExpense(Expense expense, FirebaseCallback callback) {
        // Generate unique ID if not present
        if (expense.getId() == null || expense.getId().isEmpty()) {
            expense.setId(db.collection(COLLECTION_EXPENSES).document().getId());
        }

        db.collection(COLLECTION_EXPENSES)
                .document(expense.getId())
                .set(expense)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Expense added successfully: " + expense.getId());
                    callback.onSuccess("Expense added successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error adding expense", e);
                    callback.onFailure("Failed to add expense: " + e.getMessage());
                });
    }

    /**
     * Update an existing expense in Firebase
     * @param expense Updated expense object
     * @param callback Callback for success/failure
     */
    public void updateExpense(Expense expense, FirebaseCallback callback) {
        if (expense.getId() == null || expense.getId().isEmpty()) {
            callback.onFailure("Invalid expense ID");
            return;
        }

        db.collection(COLLECTION_EXPENSES)
                .document(expense.getId())
                .set(expense)
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Expense updated successfully: " + expense.getId());
                    callback.onSuccess("Expense updated successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error updating expense", e);
                    callback.onFailure("Failed to update expense: " + e.getMessage());
                });
    }

    /**
     * Delete an expense from Firebase
     * @param expenseId ID of expense to delete
     * @param callback Callback for success/failure
     */
    public void deleteExpense(String expenseId, FirebaseCallback callback) {
        db.collection(COLLECTION_EXPENSES)
                .document(expenseId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "Expense deleted successfully: " + expenseId);
                    callback.onSuccess("Expense deleted successfully");
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error deleting expense", e);
                    callback.onFailure("Failed to delete expense: " + e.getMessage());
                });
    }

    /**
     * Fetch all expenses from Firebase
     * Orders by timestamp (newest first)
     * @param callback Callback with list of expenses
     */
    public void getAllExpenses(ExpenseListCallback callback) {
        db.collection(COLLECTION_EXPENSES)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Expense> expenses = new ArrayList<>();
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        Expense expense = document.toObject(Expense.class);
                        if (expense != null) {
                            expenses.add(expense);
                        }
                    }
                    Log.d(TAG, "Fetched " + expenses.size() + " expenses");
                    callback.onExpensesFetched(expenses);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching expenses", e);
                    callback.onError("Failed to fetch expenses: " + e.getMessage());
                });
    }

    /**
     * Fetch expenses by category
     * @param category Category to filter by
     * @param callback Callback with filtered list
     */
    public void getExpensesByCategory(String category, ExpenseListCallback callback) {
        db.collection(COLLECTION_EXPENSES)
                .whereEqualTo("category", category)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Expense> expenses = new ArrayList<>();
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        Expense expense = document.toObject(Expense.class);
                        if (expense != null) {
                            expenses.add(expense);
                        }
                    }
                    callback.onExpensesFetched(expenses);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching expenses by category", e);
                    callback.onError("Failed to fetch expenses: " + e.getMessage());
                });
    }

    /**
     * Listen for real-time updates to expenses
     * @param callback Callback invoked when data changes
     */
    public void listenToExpenses(ExpenseListCallback callback) {
        db.collection(COLLECTION_EXPENSES)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e(TAG, "Listen failed", error);
                        callback.onError("Real-time update failed: " + error.getMessage());
                        return;
                    }

                    if (value != null) {
                        List<Expense> expenses = new ArrayList<>();
                        for (DocumentSnapshot document : value) {
                            Expense expense = document.toObject(Expense.class);
                            if (expense != null) {
                                expenses.add(expense);
                            }
                        }
                        Log.d(TAG, "Real-time update: " + expenses.size() + " expenses");
                        callback.onExpensesFetched(expenses);
                    }
                });
    }

    /**
     * Callback interface for Firebase operations
     */
    public interface FirebaseCallback {
        void onSuccess(String message);
        void onFailure(String error);
    }

    /**
     * Callback interface for fetching expense lists
     */
    public interface ExpenseListCallback {
        void onExpensesFetched(List<Expense> expenses);
        void onError(String error);
    }
}
