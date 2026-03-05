package com.example.chat.dto;

import lombok.Data;

@Data
public class SendMessageRest {
    private String userID;
    private String userName;
    private String message;
}
