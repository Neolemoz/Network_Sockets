package org.example.chatapp.repository;

import org.example.chatapp.model.UserModel;

import java.util.UUID;

public interface UserRepository {
    UUID addUser(String username);
    UserModel getUserByID(UUID id);
}
