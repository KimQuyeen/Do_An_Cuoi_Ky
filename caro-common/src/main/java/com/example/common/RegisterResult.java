package com.example.common;

public class RegisterResult {
    private boolean success;
    private String message;
    private String username;

    public RegisterResult() {
    }

    public RegisterResult(boolean success, String message, String username) {
        this.success = success;
        this.message = message;
        this.username = username;
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public String getUsername() { return username; }
}
