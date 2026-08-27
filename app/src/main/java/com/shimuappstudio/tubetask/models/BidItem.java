package com.shimuappstudio.tubetask.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class BidItem implements Serializable {
    private int id;
    @SerializedName("listing_id")
    private int listingId;
    @SerializedName("user_id")
    private int userId;
    @SerializedName("user_name")
    private String userName;
    private double amount;
    @SerializedName("created_at")
    private String createdAt;

    public int getId() { return id; }
    public int getListingId() { return listingId; }
    public int getUserId() { return userId; }
    public String getUserName() { return userName; }
    public double getAmount() { return amount; }
    public String getCreatedAt() { return createdAt; }
}