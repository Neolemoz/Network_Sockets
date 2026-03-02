package org.example.chatapp.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@AllArgsConstructor
@Getter
@Setter
public class MessageModel {
    private UUID messageID;
    private UserModel user;
    private String message;

    // ✅ เพิ่มสำหรับ Soft Delete
    private boolean deleted;
}