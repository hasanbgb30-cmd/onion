package com.shimuappstudio.tubetask.models;

import java.io.Serializable;

public class MessageItem implements Serializable {
    private int id;
    private int senderId;
    private int receiverId;
    private String message;
    private String timestamp;
    private boolean isSentByMe;

    public MessageItem(String message, boolean isSentByMe, String timestamp) {
        this.message = message;
        this.isSentByMe = isSentByMe;
        this.timestamp = timestamp;
    }

    public int getId() { return id; }
    public int getSenderId() { return senderId; }
    public int getReceiverId() { return receiverId; }
    public String getMessage() { return message; }
    public String getTimestamp() { return timestamp; }
    public boolean isSentByMe() { return isSentByMe; }

    public void setSentByMe(boolean sentByMe) { isSentByMe = sentByMe; }
}
