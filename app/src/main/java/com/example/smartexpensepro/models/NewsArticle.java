package com.example.smartexpensepro.models;

/**
 * Model class representing a News Article
 * Used for displaying financial news from API
 * @author Member 4 - News Feed Module
 */
public class NewsArticle {
    private String title;           // Article headline
    private String description;     // Article summary
    private String url;             // Full article URL
    private String imageUrl;        // Thumbnail image URL
    private String publishedAt;     // Publication date
    private String source;          // News source name

    /**
     * Default constructor
     */
    public NewsArticle() {
    }

    /**
     * Constructor with all fields
     * @param title Article headline
     * @param description Article summary
     * @param url Link to full article
     * @param imageUrl Thumbnail image
     * @param publishedAt Publication timestamp
     * @param source News source
     */
    public NewsArticle(String title, String description, String url, String imageUrl, 
                      String publishedAt, String source) {
        this.title = title;
        this.description = description;
        this.url = url;
        this.imageUrl = imageUrl;
        this.publishedAt = publishedAt;
        this.source = source;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(String publishedAt) {
        this.publishedAt = publishedAt;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    @Override
    public String toString() {
        return "NewsArticle{" +
                "title='" + title + '\'' +
                ", source='" + source + '\'' +
                ", url='" + url + '\'' +
                '}';
    }
}
