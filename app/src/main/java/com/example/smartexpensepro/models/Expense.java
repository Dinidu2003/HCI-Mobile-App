package com.example.smartexpensepro.models;

/**
 * Model class representing an Expense
 * Used for storing and retrieving expense data from Firebase
 * @author Member 1 - Expense CRUD Module
 */
public class Expense {
    private String id;              // Unique Firebase document ID
    private String title;           // Expense title/description
    private String category;        // Category (Food, Transport, Shopping, Bills, etc.)
    private double amount;          // Expense amount
    private long timestamp;         // Date/time in milliseconds
    private String userId;          // User ID for multi-user support

    /**
     * Default constructor required for Firebase Firestore
     */
    public Expense() {
    }

    /**
     * Constructor with all fields
     * @param id Unique identifier
     * @param title Expense description
     * @param category Expense category
     * @param amount Expense amount
     * @param timestamp Date in milliseconds
     * @param userId User who created this expense
     */
    public Expense(String id, String title, String category, double amount, long timestamp, String userId) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.timestamp = timestamp;
        this.userId = userId;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Override
    public String toString() {
        return "Expense{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", category='" + category + '\'' +
                ", amount=" + amount +
                ", timestamp=" + timestamp +
                '}';
    }
}
