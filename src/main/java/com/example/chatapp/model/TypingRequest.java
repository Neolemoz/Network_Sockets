package com.example.chatapp.model;

import lombok.Data;

@Data
public class TypingRequest {
    private String userID;
    private boolean typing;
}
