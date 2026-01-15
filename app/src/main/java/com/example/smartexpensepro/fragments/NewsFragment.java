package com.example.smartexpensepro.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartexpensepro.R;
import com.example.smartexpensepro.adapters.NewsAdapter;
import com.example.smartexpensepro.api.ApiService;
import com.example.smartexpensepro.models.NewsArticle;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;

/**
 * Fragment for displaying financial news
 * Fetches latest business/finance news from News API
 * Displays articles in RecyclerView with click to open in browser
 * @author Member 4 - News Feed Module
 */
public class NewsFragment extends Fragment {

    private RecyclerView recyclerView;
    private NewsAdapter adapter;
    private Button refreshButton;
    private ProgressBar loadingProgress;
    private TextView emptyStateText;
    
    private ApiService apiService;

    public NewsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        apiService = ApiService.getInstance();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_news, container, false);
        
        initializeViews(view);
        setupRecyclerView();
        loadNews();
        
        return view;
    }

    /**
     * Initialize UI components
     */
    private void initializeViews(View view) {
        recyclerView = view.findViewById(R.id.recycler_news);
        refreshButton = view.findViewById(R.id.btn_refresh);
        loadingProgress = view.findViewById(R.id.progress_loading);
        emptyStateText = view.findViewById(R.id.text_empty_state);

        refreshButton.setOnClickListener(v -> loadNews());
    }

    /**
     * Set up RecyclerView with adapter
     */
    private void setupRecyclerView() {
        adapter = new NewsAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    /**
     * Load financial news from API
     * Fetches business category news
     */
    private void loadNews() {
        showLoading(true);
        showEmptyState(false);
        refreshButton.setEnabled(false);

        // Fetch business news
        apiService.getFinancialNews("business", new ApiService.NewsCallback() {
            @Override
            public void onSuccess(String jsonResponse) {
                if (isAdded()) {
                    showLoading(false);
                    refreshButton.setEnabled(true);
                    parseAndDisplayNews(jsonResponse);
                }
            }

            @Override
            public void onFailure(String error) {
                if (isAdded()) {
                    showLoading(false);
                    refreshButton.setEnabled(true);
                    showEmptyState(true);
                    
                    // Show error message
                    Toast.makeText(getContext(), "Failed to load news: " + error, 
                            Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    /**
     * Parse JSON response and display news articles
     * Extracts article data from News API response
     */
    private void parseAndDisplayNews(String jsonResponse) {
        try {
            JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();
            JsonArray articlesArray = jsonObject.getAsJsonArray("articles");

            List<NewsArticle> articles = new ArrayList<>();

            // Parse each article
            for (int i = 0; i < articlesArray.size(); i++) {
                JsonObject articleObj = articlesArray.get(i).getAsJsonObject();

                String title = getJsonString(articleObj, "title");
                String description = getJsonString(articleObj, "description");
                String url = getJsonString(articleObj, "url");
                String imageUrl = getJsonString(articleObj, "urlToImage");
                String publishedAt = getJsonString(articleObj, "publishedAt");

                // Extract source name
                String source = "";
                if (articleObj.has("source") && !articleObj.get("source").isJsonNull()) {
                    JsonObject sourceObj = articleObj.getAsJsonObject("source");
                    source = getJsonString(sourceObj, "name");
                }

                // Create article object
                NewsArticle article = new NewsArticle(title, description, url, 
                        imageUrl, publishedAt, source);
                articles.add(article);
            }

            // Update adapter
            adapter.setArticles(articles);

            // Show empty state if no articles
            if (articles.isEmpty()) {
                showEmptyState(true);
            } else {
                showEmptyState(false);
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error parsing news data", Toast.LENGTH_SHORT).show();
            showEmptyState(true);
        }
    }

    /**
     * Safely extract string from JSON object
     * Returns empty string if key doesn't exist or is null
     */
    private String getJsonString(JsonObject obj, String key) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return "";
    }

    /**
     * Show/hide loading indicator
     */
    private void showLoading(boolean show) {
        if (loadingProgress != null) {
            loadingProgress.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(show ? View.GONE : View.VISIBLE);
        }
    }

    /**
     * Show/hide empty state message
     */
    private void showEmptyState(boolean show) {
        if (emptyStateText != null) {
            emptyStateText.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }
}
