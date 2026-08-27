package com.shimuappstudio.tubetask.models;

import java.util.List;

public class NotificationResponse {
    private boolean error;
    private String message;
    private List<NotificationItem> notifications;

    public boolean isError() { return error; }
    public String getMessage() { return message; }
    public List<NotificationItem> getNotifications() { return notifications; }
}