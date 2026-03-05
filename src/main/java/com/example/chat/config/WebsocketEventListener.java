package com.example.chat.config;

import com.example.chat.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class WebsocketEventListener {

    private final ChatRepository chatRepository;
    private final SimpMessageSendingOperations messagingTemplate;

    @EventListener
    public void onConnect(SessionConnectedEvent event) {
        // user registers via POST /user/add, nothing needed here
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        Principal principal = event.getUser();
        if (principal == null) return;

        try {
            UUID userID = UUID.fromString(principal.getName());
            chatRepository.setTyping(userID, false);
            chatRepository.removeUser(userID);

            messagingTemplate.convertAndSend("/topic/user-list",
                    chatRepository.getOnlineUsers());
            messagingTemplate.convertAndSend("/topic/user-number",
                    chatRepository.getOnlineUserCount());
            messagingTemplate.convertAndSend("/topic/typing",
                    chatRepository.getTypingUsers());
        } catch (IllegalArgumentException ignored) {}
    }
}
