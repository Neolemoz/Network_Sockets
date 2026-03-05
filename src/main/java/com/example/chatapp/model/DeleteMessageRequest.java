package com.example.chatapp.model;

import lombok.Data;

@Data
public class DeleteMessageRequest {
    private String userID;
    private String messageID;
}
