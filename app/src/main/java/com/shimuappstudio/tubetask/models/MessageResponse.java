package com.shimuappstudio.tubetask.models;

import java.util.List;

public class MessageResponse {
    private boolean error;
    private String message;
    private List<MessageItem> messages;

    public boolean isError() { return error; }
    public String getMessage() { return message; }
    public List<MessageItem> getMessages() { return messages; }
}
