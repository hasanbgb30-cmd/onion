package com.shimuappstudio.tubetask.models;

import java.util.List;

public class ChatListResponse {
    private boolean error;
    private List<ChatItem> chats;

    public boolean isError() { return error; }
    public List<ChatItem> getChats() { return chats; }
}
