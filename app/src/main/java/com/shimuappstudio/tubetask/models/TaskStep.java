package com.shimuappstudio.tubetask.models;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class TaskStep implements Serializable {
    private String title;
    private String image;
    private String description;
    @SerializedName("step_number")
    private int stepNumber;
    private String color;

    public String getTitle() { return title; }
    public String getImage() { return image; }
    public String getDescription() { return description; }
    public int getStepNumber() { return stepNumber; }
    public String getColor() { return color; }
}