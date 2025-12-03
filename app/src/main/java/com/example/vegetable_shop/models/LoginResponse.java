package com.example.vegetable_shop.models;

public class LoginResponse {
    private boolean status;
    private String message;
    private String token;
    private User user;

    public boolean isStatus() { return status; }
    public String getMessage() { return message; }
    public String getToken() { return token; }
    public User getUser() { return user; }
}
