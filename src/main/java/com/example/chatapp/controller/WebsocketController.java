package com.example.chatapp.controller;

import com.example.chatapp.model.*;
import com.example.chatapp.repository.ChatRepository;
import lombok.AllArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Controller;

@Controller
@AllArgsConstructor
public class WebsocketController {

    private final SimpMessageSendingOperations messagingTemplate;
    private final ChatRepository chatRepository;

    @MessageMapping("/chat/message")
    public void sendMessage(@Payload SendMessageRequest req) {
        if (chatRepository.sendMessage(req.getUserID(), req.getMessage()))
            messagingTemplate.convertAndSend("/topic/messages", chatRepository.getMessages());
    }

    @MessageMapping("/chat/delete-message")
    public void deleteMessage(@Payload DeleteMessageRequest req) {
        if (chatRepository.deleteMessage(req.getUserID(), req.getMessageID()))
            messagingTemplate.convertAndSend("/topic/messages", chatRepository.getMessages());
    }

    @MessageMapping("/chat/edit-message")
    public void editMessage(@Payload EditMessageRequest req) {
        if (chatRepository.editMessage(req.getUserID(), req.getMessageID(), req.getNewMessage()))
            messagingTemplate.convertAndSend("/topic/messages", chatRepository.getMessages());
    }

    @MessageMapping("/chat/typing")
    public void updateTyping(@Payload TypingRequest req) {
        chatRepository.setTyping(req.getUserID(), req.isTyping());
        messagingTemplate.convertAndSend("/topic/typing", chatRepository.getTypingUsers());
    }
}
