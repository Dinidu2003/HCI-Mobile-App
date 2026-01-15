package com.example.smartexpensepro.adapters;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.smartexpensepro.R;
import com.example.smartexpensepro.models.NewsArticle;
import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView Adapter for displaying News Articles
 * Handles click events to open article URLs in browser
 * @author Member 4 - News Feed Module
 */
public class NewsAdapter extends RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {
    
    private List<NewsArticle> articleList;

    /**
     * Constructor
     */
    public NewsAdapter() {
        this.articleList = new ArrayList<>();
    }

    /**
     * Update the article list
     * @param articles New list of news articles
     */
    public void setArticles(List<NewsArticle> articles) {
        this.articleList = articles;
        notifyDataSetChanged();
    }

    /**
     * Add a single article
     * @param article Article to add
     */
    public void addArticle(NewsArticle article) {
        articleList.add(article);
        notifyItemInserted(articleList.size() - 1);
    }

    /**
     * Clear all articles
     */
    public void clearArticles() {
        articleList.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_news, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        NewsArticle article = articleList.get(position);
        holder.bind(article);
    }

    @Override
    public int getItemCount() {
        return articleList.size();
    }

    /**
     * ViewHolder class for news items
     */
    class NewsViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        TextView descriptionText;
        TextView sourceText;
        TextView dateText;
        ImageView thumbnailImage;

        NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.news_title);
            descriptionText = itemView.findViewById(R.id.news_description);
            sourceText = itemView.findViewById(R.id.news_source);
            dateText = itemView.findViewById(R.id.news_date);
            thumbnailImage = itemView.findViewById(R.id.news_image);
        }

        /**
         * Bind news article data to views
         * @param article NewsArticle object to display
         */
        void bind(NewsArticle article) {
            titleText.setText(article.getTitle());
            descriptionText.setText(article.getDescription());
            sourceText.setText(article.getSource());
            dateText.setText(article.getPublishedAt());

            // For simplicity, hide image if URL is null
            // In production, use Glide or Picasso to load images
            if (article.getImageUrl() != null && !article.getImageUrl().isEmpty()) {
                thumbnailImage.setVisibility(View.VISIBLE);
                // TODO: Use image loading library
                // Glide.with(itemView.getContext()).load(article.getImageUrl()).into(thumbnailImage);
            } else {
                thumbnailImage.setVisibility(View.GONE);
            }

            // Click listener to open article in browser
            itemView.setOnClickListener(v -> {
                if (article.getUrl() != null && !article.getUrl().isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse(article.getUrl()));
                    v.getContext().startActivity(intent);
                }
            });
        }
    }
}
