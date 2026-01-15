package com.example.smartexpensepro.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartexpensepro.R;
import com.example.smartexpensepro.models.Expense;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView Adapter for displaying Expense items
 * Handles item click events for edit and delete operations
 * @author Member 1 - Expense CRUD Module
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {
    
    private List<Expense> expenseList;
    private OnExpenseClickListener listener;
    private SimpleDateFormat dateFormat;

    /**
     * Constructor
     * @param listener Click listener for expense items
     */
    public ExpenseAdapter(OnExpenseClickListener listener) {
        this.expenseList = new ArrayList<>();
        this.listener = listener;
        this.dateFormat = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
    }

    /**
     * Update the entire expense list
     * @param expenses New list of expenses
     */
    public void setExpenses(List<Expense> expenses) {
        this.expenseList = expenses;
        notifyDataSetChanged();
    }

    /**
     * Add a single expense to the list
     * @param expense Expense to add
     */
    public void addExpense(Expense expense) {
        expenseList.add(0, expense); // Add to top
        notifyItemInserted(0);
    }

    /**
     * Remove an expense at specific position
     * @param position Position to remove
     */
    public void removeExpense(int position) {
        expenseList.remove(position);
        notifyItemRemoved(position);
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.bind(expense);
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    /**
     * ViewHolder class for expense items
     */
    class ExpenseViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        TextView categoryText;
        TextView amountText;
        TextView dateText;
        ImageButton editButton;
        ImageButton deleteButton;

        ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.expense_title);
            categoryText = itemView.findViewById(R.id.expense_category);
            amountText = itemView.findViewById(R.id.expense_amount);
            dateText = itemView.findViewById(R.id.expense_date);
            editButton = itemView.findViewById(R.id.btn_edit);
            deleteButton = itemView.findViewById(R.id.btn_delete);
        }

        /**
         * Bind expense data to views
         * @param expense Expense object to display
         */
        void bind(Expense expense) {
            titleText.setText(expense.getTitle());
            categoryText.setText(expense.getCategory());
            amountText.setText(String.format(Locale.getDefault(), "$%.2f", expense.getAmount()));
            
            // Format timestamp to readable date
            String dateStr = dateFormat.format(new Date(expense.getTimestamp()));
            dateText.setText(dateStr);

            // Set click listeners
            editButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditClick(expense, getAdapterPosition());
                }
            });

            deleteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteClick(expense, getAdapterPosition());
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(expense);
                }
            });
        }
    }

    /**
     * Interface for handling click events on expense items
     */
    public interface OnExpenseClickListener {
        void onItemClick(Expense expense);
        void onEditClick(Expense expense, int position);
        void onDeleteClick(Expense expense, int position);
    }
}
