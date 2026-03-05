package org.example.chatapp.model;

import java.util.UUID;

public class UserModel {

    private UUID userID;
    private String name;

    public UserModel() {}

    public UserModel(UUID userID, String name) {
        this.userID = userID;
        this.name = name;
    }

    public UUID getUserID() {
        return userID;
    }

    public String getName() {
        return name;
    }
}
