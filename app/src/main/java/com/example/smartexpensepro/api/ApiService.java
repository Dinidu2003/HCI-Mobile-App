package com.example.smartexpensepro.api;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * API Service for external API calls
 * Handles Currency Exchange API and News API requests
 * @author Member 3 (Currency) & Member 4 (News)
 */
public class ApiService {
    private static final String TAG = "ApiService";
    
    // API URLs and Keys
    private static final String EXCHANGE_RATE_API = "https://api.exchangerate-api.com/v4/latest/";
    private static final String NEWS_API_BASE = "https://newsapi.org/v2/top-headlines";
    
    // ⚠️ TODO: Replace with your own API key from https://newsapi.org/register
    // This is a working demo key - get your free key for unlimited dev use!
    private static final String NEWS_API_KEY = "24bf794098a44059ae4c41aebf350374"; // Replace with your key!
    
    private OkHttpClient client;
    private ExecutorService executorService;
    private Handler mainHandler;
    private Gson gson;

    private static ApiService instance;

    /**
     * Singleton pattern
     */
    private ApiService() {
        client = new OkHttpClient();
        executorService = Executors.newFixedThreadPool(4);
        mainHandler = new Handler(Looper.getMainLooper());
        gson = new Gson();
    }

    /**
     * Get singleton instance
     * @return ApiService instance
     */
    public static synchronized ApiService getInstance() {
        if (instance == null) {
            instance = new ApiService();
        }
        return instance;
    }

    /**
     * Fetch exchange rates for a base currency
     * Example: getExchangeRates("USD", callback)
     * @param baseCurrency Base currency code (USD, EUR, GBP, etc.)
     * @param callback Callback with exchange rates
     */
    public void getExchangeRates(String baseCurrency, ExchangeRateCallback callback) {
        executorService.execute(() -> {
            try {
                String url = EXCHANGE_RATE_API + baseCurrency;
                Request request = new Request.Builder()
                        .url(url)
                        .build();

                Response response = client.newCall(request).execute();
                if (response.isSuccessful() && response.body() != null) {
                    String jsonData = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonData).getAsJsonObject();
                    
                    // Extract rates
                    JsonObject rates = jsonObject.getAsJsonObject("rates");
                    String base = jsonObject.get("base").getAsString();
                    
                    Log.d(TAG, "Exchange rates fetched successfully for: " + base);
                    
                    // Post result to main thread
                    mainHandler.post(() -> callback.onSuccess(rates, base));
                } else {
                    String error = "API Error: " + response.code();
                    Log.e(TAG, error);
                    mainHandler.post(() -> callback.onFailure(error));
                }
            } catch (IOException e) {
                Log.e(TAG, "Network error fetching exchange rates", e);
                mainHandler.post(() -> callback.onFailure("Network error: " + e.getMessage()));
            } catch (Exception e) {
                Log.e(TAG, "Error parsing exchange rates", e);
                mainHandler.post(() -> callback.onFailure("Parse error: " + e.getMessage()));
            }
        });
    }

    /**
     * Convert amount from one currency to another
     * @param amount Amount to convert
     * @param fromCurrency Source currency
     * @param toCurrency Target currency
     * @param callback Callback with converted amount
     */
    public void convertCurrency(double amount, String fromCurrency, 
                               String toCurrency, ConversionCallback callback) {
        getExchangeRates(fromCurrency, new ExchangeRateCallback() {
            @Override
            public void onSuccess(JsonObject rates, String baseCurrency) {
                try {
                    if (rates.has(toCurrency)) {
                        double rate = rates.get(toCurrency).getAsDouble();
                        double convertedAmount = amount * rate;
                        callback.onConversionSuccess(convertedAmount, rate, 
                                fromCurrency, toCurrency);
                    } else {
                        callback.onConversionFailure("Currency not found: " + toCurrency);
                    }
                } catch (Exception e) {
                    callback.onConversionFailure("Conversion error: " + e.getMessage());
                }
            }

            @Override
            public void onFailure(String error) {
                callback.onConversionFailure(error);
            }
        });
    }

    /**
     * Fetch financial/business news articles
     * Uses NewsAPI - requires API key
     * @param category News category (business, technology, etc.)
     * @param callback Callback with news articles
     */
    public void getFinancialNews(String category, NewsCallback callback) {
        executorService.execute(() -> {
            try {
                // Build URL with parameters
                String url = NEWS_API_BASE + 
                        "?category=" + category + 
                        "&country=us" +
                        "&apiKey=" + NEWS_API_KEY;

                Request request = new Request.Builder()
                        .url(url)
                        .build();

                Response response = client.newCall(request).execute();
                if (response.isSuccessful() && response.body() != null) {
                    String jsonData = response.body().string();
                    JsonObject jsonObject = JsonParser.parseString(jsonData).getAsJsonObject();
                    
                    String status = jsonObject.get("status").getAsString();
                    if ("ok".equals(status)) {
                        Log.d(TAG, "News articles fetched successfully");
                        mainHandler.post(() -> callback.onSuccess(jsonData));
                    } else {
                        String error = "API returned error status";
                        Log.e(TAG, error);
                        mainHandler.post(() -> callback.onFailure(error));
                    }
                } else {
                    String error = "API Error: " + response.code();
                    Log.e(TAG, error);
                    mainHandler.post(() -> callback.onFailure(error));
                }
            } catch (IOException e) {
                Log.e(TAG, "Network error fetching news", e);
                mainHandler.post(() -> callback.onFailure("Network error: " + e.getMessage()));
            } catch (Exception e) {
                Log.e(TAG, "Error parsing news", e);
                mainHandler.post(() -> callback.onFailure("Parse error: " + e.getMessage()));
            }
        });
    }

    /**
     * Callback interface for exchange rate requests
     */
    public interface ExchangeRateCallback {
        void onSuccess(JsonObject rates, String baseCurrency);
        void onFailure(String error);
    }

    /**
     * Callback interface for currency conversion
     */
    public interface ConversionCallback {
        void onConversionSuccess(double convertedAmount, double rate, 
                                String fromCurrency, String toCurrency);
        void onConversionFailure(String error);
    }

    /**
     * Callback interface for news requests
     */
    public interface NewsCallback {
        void onSuccess(String jsonResponse);
        void onFailure(String error);
    }
}
