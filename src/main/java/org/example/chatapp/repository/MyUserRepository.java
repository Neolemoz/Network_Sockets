package org.example.chatapp.repository;

import org.example.chatapp.model.UserModel;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class MyUserRepository implements UserRepository {
    private Map<UUID, UserModel> users = new HashMap<>();

    @Override
    public UUID addUser(String username) {
        UserModel userModel = new UserModel(UUID.randomUUID(), username);
        users.put(userModel.getUserID(), userModel);
        return userModel.getUserID();
    }

    @Override
    public UserModel getUserByID(UUID id) {
        return users.get(id);
    }
}
