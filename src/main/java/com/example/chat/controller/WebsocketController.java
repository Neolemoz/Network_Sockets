package com.example.chat.controller;

import com.example.chat.dto.*;
import com.example.chat.model.User;
import com.example.chat.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class WebsocketController {

    private final ChatRepository chatRepository;
    private final SimpMessageSendingOperations messagingTemplate;

    // /app/chat/message
    @MessageMapping("/chat/message")
    public void sendMessage(@Payload CreateMessage payload, Principal principal) {
        try {
            UUID userID = UUID.fromString(payload.getUserID());
            User user = chatRepository.findUser(userID)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            if (payload.getMessage() == null || payload.getMessage().isBlank()) {
                messagingTemplate.convertAndSendToUser(
                        principal.getName(), "/queue/errors", "Message cannot be empty");
                return;
            }

            chatRepository.addMessage(user, payload.getMessage());
            messagingTemplate.convertAndSend("/topic/messages", chatRepository.getMessages());

        } catch (IllegalArgumentException e) {
            messagingTemplate.convertAndSendToUser(
                    principal.getName(), "/queue/errors", e.getMessage());
        }
    }

    // /app/chat/delete-message
    @MessageMapping("/chat/delete-message")
    public void deleteMessage(@Payload DeleteMessage payload, Principal principal) {
        try {
            UUID userID = UUID.fromString(payload.getUserID());
            UUID messageID = UUID.fromString(payload.getMessageID());

            boolean success = chatRepository.deleteMessage(userID, messageID);
            if (!success) {
                messagingTemplate.convertAndSendToUser(
                        principal.getName(), "/queue/errors",
                        "Cannot delete: not found or not your message");
                return;
            }

            messagingTemplate.convertAndSend("/topic/messages", chatRepository.getMessages());

        } catch (IllegalArgumentException e) {
            messagingTemplate.convertAndSendToUser(
                    principal.getName(), "/queue/errors", "Invalid ID format");
        }
    }

    // /app/chat/edit-message
    @MessageMapping("/chat/edit-message")
    public void editMessage(@Payload EditMessage payload, Principal principal) {
        try {
            UUID userID = UUID.fromString(payload.getUserID());
            UUID messageID = UUID.fromString(payload.getMessageID());

            if (payload.getNewMessage() == null || payload.getNewMessage().isBlank()) {
                messagingTemplate.convertAndSendToUser(
                        principal.getName(), "/queue/errors", "New message cannot be empty");
                return;
            }

            boolean success = chatRepository.editMessage(userID, messageID, payload.getNewMessage());
            if (!success) {
                messagingTemplate.convertAndSendToUser(
                        principal.getName(), "/queue/errors",
                        "Cannot edit: not found, not your message, or already deleted");
                return;
            }

            messagingTemplate.convertAndSend("/topic/messages", chatRepository.getMessages());

        } catch (IllegalArgumentException e) {
            messagingTemplate.convertAndSendToUser(
                    principal.getName(), "/queue/errors", "Invalid ID format");
        }
    }

    // /app/chat/typing
    @MessageMapping("/chat/typing")
    public void updateTyping(@Payload TypingStatus payload) {
        try {
            UUID userID = UUID.fromString(payload.getUserID());
            chatRepository.setTyping(userID, payload.isTyping());
            messagingTemplate.convertAndSend("/topic/typing", chatRepository.getTypingUsers());
        } catch (IllegalArgumentException ignored) {}
    }
}
