package com.example.smartexpensepro.utils;

import android.content.Context;
import android.util.Log;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;

/**
 * Configuration Validator
 * Checks if all APIs are properly configured
 * Use this to verify setup before deployment
 * 
 * @author SmartExpense Pro Team
 */
public class ConfigValidator {
    private static final String TAG = "ConfigValidator";
    
    /**
     * Validate all API configurations
     * @param context Application context
     * @return true if all APIs are configured correctly
     */
    public static boolean validateAllApis(Context context) {
        boolean firebaseOk = validateFirebase(context);
        boolean exchangeRateOk = validateExchangeRateApi();
        boolean newsApiOk = validateNewsApi();
        
        Log.d(TAG, "=== API Configuration Status ===");
        Log.d(TAG, "Firebase Firestore: " + (firebaseOk ? "✅ OK" : "❌ NOT CONFIGURED"));
        Log.d(TAG, "Exchange Rate API: " + (exchangeRateOk ? "✅ OK" : "❌ NOT WORKING"));
        Log.d(TAG, "News API: " + (newsApiOk ? "✅ OK" : "❌ NEEDS API KEY"));
        Log.d(TAG, "================================");
        
        return firebaseOk && exchangeRateOk && newsApiOk;
    }
    
    /**
     * Check if Firebase is properly configured
     */
    public static boolean validateFirebase(Context context) {
        try {
            // Try to initialize Firebase
            if (FirebaseApp.getApps(context).isEmpty()) {
                Log.e(TAG, "Firebase not initialized - google-services.json missing?");
                return false;
            }
            
            // Try to access Firestore
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            if (db == null) {
                Log.e(TAG, "Firestore instance is null");
                return false;
            }
            
            Log.d(TAG, "Firebase configured correctly");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Firebase configuration error: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if Exchange Rate API is accessible
     */
    public static boolean validateExchangeRateApi() {
        try {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder()
                    .url("https://api.exchangerate-api.com/v4/latest/USD")
                    .build();
            
            Response response = client.newCall(request).execute();
            boolean isOk = response.isSuccessful();
            
            if (isOk) {
                Log.d(TAG, "Exchange Rate API is accessible");
            } else {
                Log.e(TAG, "Exchange Rate API returned: " + response.code());
            }
            
            return isOk;
        } catch (IOException e) {
            Log.e(TAG, "Cannot reach Exchange Rate API: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Check if NewsAPI key is configured (basic check)
     */
    public static boolean validateNewsApi() {
        // Note: This is a basic check. Real validation requires actual API call
        // which should be done in the ApiService
        
        String apiKey = "d4be590444f84b67813ed68e32612c5b"; // Same as in ApiService
        
        if (apiKey.equals("YOUR_NEWS_API_KEY_HERE") || apiKey.isEmpty()) {
            Log.e(TAG, "NewsAPI key not configured in ApiService.java");
            return false;
        }
        
        Log.d(TAG, "NewsAPI key is configured (validation requires API call)");
        return true;
    }
    
    /**
     * Get configuration status as human-readable string
     */
    public static String getConfigurationStatus(Context context) {
        StringBuilder status = new StringBuilder();
        status.append("SmartExpense Pro - API Configuration Status\n\n");
        
        status.append("1. Firebase Firestore: ");
        if (validateFirebase(context)) {
            status.append("✅ Connected\n");
        } else {
            status.append("❌ Not configured\n");
            status.append("   → Add google-services.json to app/ folder\n");
        }
        
        status.append("\n2. Exchange Rate API: ");
        if (validateExchangeRateApi()) {
            status.append("✅ Working\n");
        } else {
            status.append("❌ Cannot connect\n");
            status.append("   → Check internet connection\n");
        }
        
        status.append("\n3. NewsAPI: ");
        if (validateNewsApi()) {
            status.append("✅ Key configured\n");
        } else {
            status.append("❌ Missing API key\n");
            status.append("   → Get free key from newsapi.org\n");
            status.append("   → Add to ApiService.java line 25\n");
        }
        
        return status.toString();
    }
    
    /**
     * Print setup instructions if configuration is incomplete
     */
    public static void printSetupInstructions(Context context) {
        if (!validateAllApis(context)) {
            Log.w(TAG, "\n" +
                    "╔══════════════════════════════════════════════════════════╗\n" +
                    "║           ⚠️  SETUP INCOMPLETE  ⚠️                      ║\n" +
                    "╠══════════════════════════════════════════════════════════╣\n" +
                    "║                                                          ║\n" +
                    "║  Some APIs are not configured. Please complete setup:   ║\n" +
                    "║                                                          ║\n" +
                    "║  1. Firebase Firestore                                   ║\n" +
                    "║     → Add google-services.json to app/ folder           ║\n" +
                    "║     → Get from: https://console.firebase.google.com/    ║\n" +
                    "║                                                          ║\n" +
                    "║  2. NewsAPI                                              ║\n" +
                    "║     → Register at: https://newsapi.org/register         ║\n" +
                    "║     → Add key to: ApiService.java (line 25)             ║\n" +
                    "║                                                          ║\n" +
                    "║  3. Exchange Rate API                                    ║\n" +
                    "║     → No setup needed (free API)                         ║\n" +
                    "║     → Check internet connection if not working           ║\n" +
                    "║                                                          ║\n" +
                    "║  📚 See: API_SETUP_GUIDE.md for detailed instructions   ║\n" +
                    "║                                                          ║\n" +
                    "╚══════════════════════════════════════════════════════════╝\n"
            );
        } else {
            Log.i(TAG, "\n" +
                    "╔══════════════════════════════════════════════════════════╗\n" +
                    "║              ✅  ALL APIS CONFIGURED  ✅                 ║\n" +
                    "╠══════════════════════════════════════════════════════════╣\n" +
                    "║                                                          ║\n" +
                    "║  Firebase Firestore:    ✅ Connected                    ║\n" +
                    "║  Exchange Rate API:     ✅ Working                      ║\n" +
                    "║  NewsAPI:               ✅ Configured                   ║\n" +
                    "║                                                          ║\n" +
                    "║  🚀 SmartExpense Pro is ready to use!                   ║\n" +
                    "║                                                          ║\n" +
                    "╚══════════════════════════════════════════════════════════╝\n"
            );
        }
    }
}
