package org.example.chatapp.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.util.UUID;

public class DeleteMessage {

    @JsonAlias({"userId", "userID"})
    private UUID userID;

    @JsonAlias({"messageId", "messageID"})
    private UUID messageID;

    public DeleteMessage() {}

    public DeleteMessage(UUID userID, UUID messageID) {
        this.userID = userID;
        this.messageID = messageID;
    }

    public UUID getUserID() {
        return userID;
    }

    public UUID getMessageID() {
        return messageID;
    }
}