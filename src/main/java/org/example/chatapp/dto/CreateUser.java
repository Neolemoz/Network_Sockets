package org.example.chatapp.dto;

public class CreateUser {

    private String username;

    public CreateUser() {}

    public CreateUser(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}