package com.shimuappstudio.tubetask.models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class TaskResponse {
    private boolean error;
    private String message;
    private List<Task> tasks;
    @SerializedName("total_tasks")
    private int totalTasks;
    @SerializedName("completed_tasks")
    private int completedTasks;
    @SerializedName("total_earned")
    private String totalEarned;

    public boolean isError() { return error; }
    public String getMessage() { return message; }
    public List<Task> getTasks() { return tasks; }
    public int getTotalTasks() { return totalTasks; }
    public int getCompletedTasks() { return completedTasks; }
    public String getTotalEarned() { return totalEarned; }
}