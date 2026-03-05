package com.example.chat.dto;

import lombok.Data;

@Data
public class EditMessage {
    private String userID;
    private String messageID;
    private String newMessage;
}
