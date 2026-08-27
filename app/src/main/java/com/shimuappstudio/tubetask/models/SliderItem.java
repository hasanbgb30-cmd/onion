package com.shimuappstudio.tubetask.models;

public class SliderItem {
    private String imageUrl;
    private String title;
    private String description;
    private String btnText;
    private String actionUrl;

    public SliderItem(String imageUrl, String title, String description, String btnText, String actionUrl) {
        this.imageUrl = imageUrl;
        this.title = title;
        this.description = description;
        this.btnText = btnText;
        this.actionUrl = actionUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getBtnText() {
        return btnText;
    }

    public String getActionUrl() {
        return actionUrl;
    }
}