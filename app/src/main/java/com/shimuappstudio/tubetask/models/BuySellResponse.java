package com.shimuappstudio.tubetask.models;

import java.util.List;

public class BuySellResponse {
    private boolean error;
    private String message;
    private List<BuySellItem> listings;

    public boolean isError() { return error; }
    public String getMessage() { return message; }
    public List<BuySellItem> getListings() { return listings; }
}