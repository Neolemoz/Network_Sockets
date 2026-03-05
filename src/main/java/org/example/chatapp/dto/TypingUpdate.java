package org.example.chatapp.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import java.util.UUID;

public class TypingUpdate {

    @JsonAlias({"userId", "userID"})
    private UUID userID;

    private boolean typing;

    public TypingUpdate() {}

    public TypingUpdate(UUID userID, boolean typing) {
        this.userID = userID;
        this.typing = typing;
    }

    public UUID getUserID() {
        return userID;
    }

    public boolean isTyping() {
        return typing;
    }
}