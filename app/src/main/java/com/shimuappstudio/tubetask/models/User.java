package com.shimuappstudio.tubetask.models;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private int id;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("mobile")
    private String mobile;

    @SerializedName("refer_code")
    private String referCode;

    @SerializedName("member_id")
    private String memberId;

    @SerializedName("balance")
    private String balance;

    @SerializedName("image")
    private String image;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }

    public String getReferCode() {
        return referCode;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getBalance() {
        return balance;
    }

    public String getImage() {
        return image;
    }
}
