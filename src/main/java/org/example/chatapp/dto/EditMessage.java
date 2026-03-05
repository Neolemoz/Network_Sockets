package org.example.chatapp.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.util.UUID;

public class EditMessage {

    @JsonAlias({"userId", "userID"})
    private UUID userID;

    @JsonAlias({"messageId", "messageID"})
    private UUID messageID;

    @JsonAlias({"newMessage"})
    private String newMessage;

    public EditMessage() {}

    public EditMessage(UUID userID, UUID messageID, String newMessage) {
        this.userID = userID;
        this.messageID = messageID;
        this.newMessage = newMessage;
    }

    public UUID getUserID() {
        return userID;
    }

    public UUID getMessageID() {
        return messageID;
    }

    public String getNewMessage() {
        return newMessage;
    }
}