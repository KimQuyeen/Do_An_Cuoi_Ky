package com.example.common;

public class LoginResult {
    private boolean success;
    private String message;
    private String username;

    public LoginResult() {
    }

    public LoginResult(boolean success, String message, String username) {
        this.success = success;
        this.message = message;
        this.username = username;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getUsername() { return username; }
}
