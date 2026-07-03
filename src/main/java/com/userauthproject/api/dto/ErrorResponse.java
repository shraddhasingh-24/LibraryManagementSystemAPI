package com.userauthproject.api.dto;
public class ErrorResponse {
    private int status;
    private String message;
    private boolean success;
    public ErrorResponse(int status, String message, boolean success) {
        this.status = status;
        this.message = message;
        this.success = success;
    }
    public int getStatus() {
        return status;
    }
    public String getMessage() {
        return message;
    }
    public boolean isSuccess() {
        return success;
    }
}
