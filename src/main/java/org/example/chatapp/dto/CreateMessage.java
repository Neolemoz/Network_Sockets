package org.example.chatapp.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.util.UUID;

public class CreateMessage {

    @JsonAlias({"userId", "userID"})
    private UUID userID;

    private String message;

    public CreateMessage() {}

    public CreateMessage(UUID userID, String message) {
        this.userID = userID;
        this.message = message;
    }

    public UUID getUserID() {
        return userID;
    }

    public String getMessage() {
        return message;
    }
}