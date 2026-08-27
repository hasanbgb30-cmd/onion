package com.shimuappstudio.tubetask.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class BuySellItem implements Serializable {
    private int id;
    @SerializedName("seller_id")
    private int sellerId;
    private String sku;
    private String title;
    private String description;
    private String thumbnail;
    private List<String> screenshots;
    private double price;
    private String category;
    private String subscribers;
    @SerializedName("views_count")
    private String viewsCount;
    @SerializedName("videos_count")
    private String videosCount;
    @SerializedName("likes_count")
    private String likesCount;
    @SerializedName("account_age")
    private String accountAge;
    @SerializedName("is_monetized")
    private boolean isMonetized;
    private String link;
    @SerializedName("saved_count")
    private int savedCount;
    private String status;
    @SerializedName("created_at")
    private String createdAt;
    @SerializedName("time_ago")
    private String timeAgo;

    // Seller Info
    @SerializedName("seller_name")
    private String sellerName;
    @SerializedName("seller_image")
    private String sellerImage;
    @SerializedName("seller_rating")
    private double sellerRating;
    @SerializedName("seller_reviews")
    private int sellerReviews;
    @SerializedName("is_seller_verified")
    private boolean isSellerVerified;
    @SerializedName("seller_last_active")
    private String sellerLastActive;

    public int getId() { return id; }
    public int getSellerId() { return sellerId; }
    public String getSku() { return sku; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getThumbnail() { return thumbnail; }
    public List<String> getScreenshots() { return screenshots; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public String getSubscribers() { return subscribers; }
    public String getViewsCount() { return viewsCount; }
    public String getVideosCount() { return videosCount; }
    public String getLikesCount() { return likesCount; }
    public String getAccountAge() { return accountAge; }
    public boolean isMonetized() { return isMonetized; }
    public String getLink() { return link; }
    public int getSavedCount() { return savedCount; }
    public String getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
    public String getTimeAgo() { return timeAgo; }
    public String getSellerName() { return sellerName; }
    public String getSellerImage() { return sellerImage; }
    public double getSellerRating() { return sellerRating; }
    public int getSellerReviews() { return sellerReviews; }
    public boolean isSellerVerified() { return isSellerVerified; }
    public String getSellerLastActive() { return sellerLastActive; }
}
