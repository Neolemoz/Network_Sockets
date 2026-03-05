package com.example.chatapp.repository;

import com.example.chatapp.model.Message;
import com.example.chatapp.model.User;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ChatRepository {

    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, User> connectedUsers = new ConcurrentHashMap<>();
    private final Map<String, User> typingUsers = new ConcurrentHashMap<>();
    private final List<Message> messages = Collections.synchronizedList(new ArrayList<>());

    // ── User ──────────────────────────────────────────────────────────────────

    public User addUser(String username) {
        String userID = UUID.randomUUID().toString();
        User user = new User(userID, username);
        users.put(userID, user);
        return user;
    }

    public void connectUser(String userID) {
        User user = users.get(userID);
        if (user != null) connectedUsers.put(userID, user);
    }

    public void disconnectUser(String userID) {
        connectedUsers.remove(userID);
        typingUsers.remove(userID);
    }

    public List<User> getConnectedUsers() {
        return new ArrayList<>(connectedUsers.values());
    }

    // ── Typing ────────────────────────────────────────────────────────────────

    public void setTyping(String userID, boolean isTyping) {
        User user = users.get(userID);
        if (user == null) return;
        if (isTyping) typingUsers.put(userID, user);
        else typingUsers.remove(userID);
    }

    public List<User> getTypingUsers() {
        return new ArrayList<>(typingUsers.values());
    }

    // ── Messages ──────────────────────────────────────────────────────────────

    public boolean sendMessage(String userID, String text) {
        User user = users.get(userID);
        if (user == null || text == null || text.isBlank()) return false;
        messages.add(new Message(UUID.randomUUID().toString(), user, text, false));
        return true;
    }

    public List<Message> getMessages() {
        return new ArrayList<>(messages);
    }

    public List<Message> searchMessages(String filter) {
        if (filter == null || filter.isBlank()) return getMessages();
        String lower = filter.toLowerCase();
        return messages.stream()
                .filter(m -> m.getMessage() != null && m.getMessage().toLowerCase().contains(lower))
                .toList();
    }

    public boolean deleteMessage(String userID, String messageID) {
        for (Message m : messages) {
            if (m.getMessageID().equals(messageID) && m.getUser().getUserID().equals(userID)) {
                m.setDeleted(true);
                m.setMessage("[deleted]");
                return true;
            }
        }
        return false;
    }

    public boolean editMessage(String userID, String messageID, String newMessage) {
        if (newMessage == null || newMessage.isBlank()) return false;
        for (Message m : messages) {
            if (m.getMessageID().equals(messageID) && m.getUser().getUserID().equals(userID) && !m.isDeleted()) {
                m.setMessage(newMessage);
                return true;
            }
        }
        return false;
    }
}
