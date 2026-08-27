package com.shimuappstudio.tubetask.models;

import java.util.List;

public class BidResponse {
    private boolean error;
    private String message;
    private List<BidItem> bids;

    public boolean isError() { return error; }
    public String getMessage() { return message; }
    public List<BidItem> getBids() { return bids; }
}