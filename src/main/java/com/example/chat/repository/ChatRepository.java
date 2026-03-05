package com.example.chat.repository;

import com.example.chat.model.Message;
import com.example.chat.model.User;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ChatRepository {

    private final Map<UUID, User> users = new ConcurrentHashMap<>();
    private final List<Message> messages = Collections.synchronizedList(new ArrayList<>());
    private final Map<UUID, User> typingUsers = new ConcurrentHashMap<>();

    // ── Users ─────────────────────────────────────────────────────────────────

    public User addUser(String username) {
        UUID id = UUID.randomUUID();
        User user = new User(id, username);
        users.put(id, user);
        return user;
    }

    public Optional<User> findUser(UUID userID) {
        return Optional.ofNullable(users.get(userID));
    }

    public void removeUser(UUID userID) {
        users.remove(userID);
        typingUsers.remove(userID);
    }

    public List<User> getOnlineUsers() {
        return new ArrayList<>(users.values());
    }

    public int getOnlineUserCount() {
        return users.size();
    }

    // ── Messages ──────────────────────────────────────────────────────────────

    public Message addMessage(User user, String text) {
        Message msg = new Message(UUID.randomUUID(), user, text, false);
        messages.add(msg);
        return msg;
    }

    public List<Message> getMessages() {
        return new ArrayList<>(messages);
    }

    public List<Message> searchMessages(String filter) {
        if (filter == null || filter.isBlank()) return getMessages();
        String lower = filter.toLowerCase();
        return messages.stream()
                .filter(m -> m.getMessage() != null
                        && m.getMessage().toLowerCase().contains(lower))
                .toList();
    }

    public boolean deleteMessage(UUID userID, UUID messageID) {
        synchronized (messages) {
            for (Message m : messages) {
                if (m.getMessageID().equals(messageID)) {
                    if (!m.getUser().getUserID().equals(userID)) return false;
                    m.setDeleted(true);
                    m.setMessage("[deleted]");
                    return true;
                }
            }
        }
        return false;
    }

    public boolean editMessage(UUID userID, UUID messageID, String newText) {
        synchronized (messages) {
            for (Message m : messages) {
                if (m.getMessageID().equals(messageID)) {
                    if (!m.getUser().getUserID().equals(userID)) return false;
                    if (m.isDeleted()) return false;
                    m.setMessage(newText);
                    return true;
                }
            }
        }
        return false;
    }

    // ── Typing ────────────────────────────────────────────────────────────────

    public void setTyping(UUID userID, boolean typing) {
        User user = users.get(userID);
        if (user == null) return;
        if (typing) typingUsers.put(userID, user);
        else typingUsers.remove(userID);
    }

    public List<User> getTypingUsers() {
        return new ArrayList<>(typingUsers.values());
    }
}
