package org.example.chatapp.repository;

import org.example.chatapp.model.MessageModel;

import java.util.List;
import java.util.UUID;

public interface MessageRepository {
    List<MessageModel> getMessages();
    boolean sendMessage(UUID userID, String message);

    // soft delete
    boolean deleteMessage(UUID userID, UUID messageID);

    MessageModel getMessage(UUID userID, UUID messageID);

    // ✅ LAB: filter messages
    List<MessageModel> searchMessages(String filter);

    // ✅ LAB: edit message
    boolean editMessage(UUID userID, UUID messageID, String newMessage);
}