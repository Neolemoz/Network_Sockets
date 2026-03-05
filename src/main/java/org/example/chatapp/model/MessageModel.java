package org.example.chatapp.model;

import java.util.UUID;

public class MessageModel {

    private UUID messageID;
    private UserModel user;
    private String message;
    private boolean deleted;

    public MessageModel() {}

    public MessageModel(UUID messageID, UserModel user, String message, boolean deleted) {
        this.messageID = messageID;
        this.user = user;
        this.message = message;
        this.deleted = deleted;
    }

    public UUID getMessageID() {
        return messageID;
    }

    public UserModel getUser() {
        return user;
    }

    public String getMessage() {
        return message;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}