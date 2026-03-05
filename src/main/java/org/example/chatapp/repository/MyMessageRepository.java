package org.example.chatapp.repository;

import org.example.chatapp.model.MessageModel;
import org.example.chatapp.model.UserModel;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Repository
public class MyMessageRepository implements MessageRepository {

    private final List<MessageModel> messages = new ArrayList<>();
    private final UserRepository userRepository;

    public MyMessageRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<MessageModel> getMessages() {
        return messages;
    }

    @Override
    public boolean sendMessage(UUID userID, String message) {
        UserModel userModel = userRepository.getUserByID(userID);
        if (userModel == null) return false;

        MessageModel messageModel =
                new MessageModel(UUID.randomUUID(), userModel, message, false);

        messages.add(messageModel);
        return true;
    }

    @Override
    public boolean deleteMessage(UUID userID, UUID messageID) {
        UserModel userModel = userRepository.getUserByID(userID);
        if (userModel == null) return false;

        MessageModel messageModel = getMessage(userID, messageID);
        if (messageModel == null) return false;

        if (messageModel.isDeleted()) return false;
        if (messageModel.getUser() == null || !messageModel.getUser().getUserID().equals(userID)) {
            return false;
        }

        // ✅ soft delete (ห้าม remove)
        messageModel.setDeleted(true);
        return true;
    }

    @Override
    public MessageModel getMessage(UUID userID, UUID messageID) {
        for (MessageModel messageModel : messages) {
            if (messageModel.getMessageID().equals(messageID)) {
                return messageModel;
            }
        }
        return null;
    }

    // ✅ LAB: GET /message/search?filter=<keyword>
    @Override
    public List<MessageModel> searchMessages(String filter) {
        List<MessageModel> result = new ArrayList<>();
        String key = (filter == null) ? "" : filter;

        for (MessageModel m : messages) {
            if (!m.isDeleted() && m.getMessage() != null && m.getMessage().contains(key)) {
                result.add(m);
            }
        }
        return result;
    }

    // ✅ LAB: PUT /message/edit
    @Override
    public boolean editMessage(UUID userID, UUID messageID, String newMessage) {
        UserModel userModel = userRepository.getUserByID(userID);
        if (userModel == null) return false;

        MessageModel messageModel = getMessage(userID, messageID);
        if (messageModel == null) return false;

        if (messageModel.isDeleted()) return false;

        if (messageModel.getUser() == null || !messageModel.getUser().getUserID().equals(userID)) {
            return false;
        }

        messageModel.setMessage(newMessage);
        return true;
    }
}