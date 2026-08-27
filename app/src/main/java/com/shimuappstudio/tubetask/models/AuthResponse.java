package com.shimuappstudio.tubetask.models;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {
    @SerializedName("error")
    private boolean error;

    @SerializedName("message")
    private String message;

    @SerializedName("user")
    private User user;

    @SerializedName("youtube_connected")
    private boolean youtubeConnected;

    @SerializedName("youtube_channel_name")
    private String youtubeChannelName;

    @SerializedName("task_completed")
    private boolean taskCompleted;

    @SerializedName("mobile_required")
    private boolean mobileRequired;

    @SerializedName("is_new_user")
    private boolean isNewUser;

    public boolean isError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public User getUser() {
        return user;
    }

    public boolean isYoutubeConnected() {
        return youtubeConnected;
    }

    public String getYoutubeChannelName() {
        return youtubeChannelName;
    }

    public boolean isTaskCompleted() {
        return taskCompleted;
    }

    public boolean isMobileRequired() {
        return mobileRequired;
    }

    public boolean isNewUser() {
        return isNewUser;
    }
}
