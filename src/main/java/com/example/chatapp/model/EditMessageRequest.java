package com.example.chatapp.model;

import lombok.Data;

@Data
public class EditMessageRequest {
    private String userID;
    private String messageID;
    private String newMessage;
}
