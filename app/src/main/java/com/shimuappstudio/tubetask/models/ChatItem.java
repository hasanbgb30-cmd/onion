package com.shimuappstudio.tubetask.models;

import java.io.Serializable;

public class ChatItem implements Serializable {
    private int otherId;
    private String name;
    private String lastMessage;
    private String timestamp;

    public int getOtherId() { return otherId; }
    public String getName() { return name; }
    public String getLastMessage() { return lastMessage; }
    public String getTimestamp() { return timestamp; }
}
