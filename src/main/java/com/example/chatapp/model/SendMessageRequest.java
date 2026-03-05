package com.example.chatapp.model;

import lombok.Data;

@Data
public class SendMessageRequest {
    private String userID;
    private String message;
}
