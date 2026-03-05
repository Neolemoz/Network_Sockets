package com.example.chat.dto;

import lombok.Data;

@Data
public class DeleteMessage {
    private String userID;
    private String messageID;
}
