package com.shimuappstudio.tubetask.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;
import java.util.List;

public class Task implements Serializable {
    private int id;
    private String type; // subscribe, views, etc.
    private String title;
    @SerializedName("short_description")
    private String shortDescription;
    private String image;
    private double reward;
    @SerializedName("channel_name")
    private String channelName;
    @SerializedName("channel_link")
    private String channelLink;
    private String instructions;
    @SerializedName("tutorial_video_link")
    private String tutorialVideoLink;
    private List<String> screenshots;
    private List<TaskStep> steps;
    @SerializedName("require_secret_code")
    private boolean requireSecretCode;
    @SerializedName("video_link_optional")
    private String videoLinkOptional;
    @SerializedName("video_title")
    private String videoTitle;
    @SerializedName("is_completed")
    private boolean isCompleted;
    @SerializedName("time_estimate")
    private String timeEstimate;
    @SerializedName("subscriber_count")
    private String subscriberCount;
    private String difficulty;
    private String status; // For history: pending, approved, rejected
    @SerializedName("verification_method")
    private int verificationMethod; // 0=Screenshot, 1=API, 2=Both

    // Getters and Setters
    public int getId() { return id; }
    public String getType() { return type; }
    public String getTitle() { return title; }
    public String getShortDescription() { return shortDescription; }
    public String getImage() { return image; }
    public double getReward() { return reward; }
    public String getChannelName() { return channelName; }
    public String getChannelLink() { return channelLink; }
    public String getInstructions() { return instructions; }
    public String getTutorialVideoLink() { return tutorialVideoLink; }
    public List<String> getScreenshots() { return screenshots; }
    public List<TaskStep> getSteps() { return steps; }
    public boolean isRequireSecretCode() { return requireSecretCode; }
    public String getVideoLinkOptional() { return videoLinkOptional; }
    public String getVideoTitle() { return videoTitle; }
    public boolean isCompleted() { return isCompleted; }
    public String getTimeEstimate() { return timeEstimate; }
    public String getSubscriberCount() { return subscriberCount; }
    public String getDifficulty() { return difficulty; }
    public String getStatus() { return status; }
    public int getVerificationMethod() { return verificationMethod; }
}
