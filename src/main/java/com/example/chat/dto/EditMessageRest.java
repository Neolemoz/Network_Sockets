package com.example.chat.dto;

import lombok.Data;

@Data
public class EditMessageRest {
    private String userID;
    private String messageID;
    private String newMessage;
}
