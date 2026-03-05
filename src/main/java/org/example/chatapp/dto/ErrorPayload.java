package org.example.chatapp.dto;

public class ErrorPayload {

    private String error;

    public ErrorPayload() {}

    public ErrorPayload(String error) {
        this.error = error;
    }

    public String getError() {
        return error;
    }
}