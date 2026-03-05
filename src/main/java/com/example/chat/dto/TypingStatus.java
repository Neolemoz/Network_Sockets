package com.example.chat.dto;

import lombok.Data;

@Data
public class TypingStatus {
    private String userID;
    private boolean typing;
}
