package com.shimuappstudio.tubetask.models;

import java.io.Serializable;

public class NotificationItem implements Serializable {
    private int id;
    private String title;
    private String message;
    private String image;
    private String link;
    private String created_at;

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getImage() { return image; }
    public String getLink() { return link; }
    public String getCreatedAt() { return created_at; }
}