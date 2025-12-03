package com.example.vegetable_shop.models;

public class ProfileResponse {
    private boolean status;
    private String message;
    private User data;

    public boolean isStatus() { return status; }
    public String getMessage() { return message; }
    public User getData() { return data; }
}
