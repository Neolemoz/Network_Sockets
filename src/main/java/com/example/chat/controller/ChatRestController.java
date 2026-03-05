package com.example.chat.controller;

import com.example.chat.dto.*;
import com.example.chat.model.Message;
import com.example.chat.model.User;
import com.example.chat.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ChatRestController {

    private final ChatRepository chatRepository;
    private final SimpMessageSendingOperations messagingTemplate;

    @GetMapping("/message")
    public List<Message> getMessages() {
        return chatRepository.getMessages();
    }

    @GetMapping("/message/search")
    public List<Message> searchMessages(@RequestParam(required = false) String filter) {
        return chatRepository.searchMessages(filter);
    }

    @PostMapping("/message/send")
    public boolean sendMessage(@RequestBody SendMessageRest body) {
        try {
            UUID userID = UUID.fromString(body.getUserID());
            User user = chatRepository.findUser(userID).orElse(null);
            if (user == null) return false;
            chatRepository.addMessage(user, body.getMessage());
            messagingTemplate.convertAndSend("/topic/messages", chatRepository.getMessages());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @DeleteMapping("/message/{userID}/{messageID}")
    public boolean deleteMessage(@PathVariable String userID, @PathVariable String messageID) {
        try {
            boolean result = chatRepository.deleteMessage(
                    UUID.fromString(userID), UUID.fromString(messageID));
            if (result) {
                messagingTemplate.convertAndSend("/topic/messages", chatRepository.getMessages());
            }
            return result;
        } catch (Exception e) {
            return false;
        }
    }

    @PutMapping("/message/edit")
    public boolean editMessage(@RequestBody EditMessageRest body) {
        try {
            boolean result = chatRepository.editMessage(
                    UUID.fromString(body.getUserID()),
                    UUID.fromString(body.getMessageID()),
                    body.getNewMessage());
            if (result) {
                messagingTemplate.convertAndSend("/topic/messages", chatRepository.getMessages());
            }
            return result;
        } catch (Exception e) {
            return false;
        }
    }

    @PostMapping("/user/add")
    public String addUser(@RequestBody AddUser body) {
        User user = chatRepository.addUser(body.getUsername());
        messagingTemplate.convertAndSend("/topic/user-list", chatRepository.getOnlineUsers());
        messagingTemplate.convertAndSend("/topic/user-number", chatRepository.getOnlineUserCount());
        return user.getUserID().toString();
    }

    @GetMapping("/user/user-list")
    public List<User> getUserList() {
        return chatRepository.getOnlineUsers();
    }

    @GetMapping("/user/user-number")
    public int getUserNumber() {
        return chatRepository.getOnlineUserCount();
    }

    @GetMapping("/user/typing")
    public List<User> getTypingUsers() {
        return chatRepository.getTypingUsers();
    }
}
