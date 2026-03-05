package com.example.chatapp.config;

import com.example.chatapp.model.User;
import com.example.chatapp.repository.ChatRepository;
import lombok.AllArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.List;

@Component
@AllArgsConstructor
public class WebsocketEventListener {

    private final ChatRepository chatRepository;
    private final SimpMessageSendingOperations messagingTemplate;

    @EventListener
    public void onConnect(SessionConnectedEvent event) {
        Principal principal = event.getUser();
        if (principal == null) return;
        chatRepository.connectUser(principal.getName());
        broadcastUserUpdates();
    }

    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        Principal principal = event.getUser();
        if (principal == null) return;
        chatRepository.disconnectUser(principal.getName());
        broadcastUserUpdates();
        messagingTemplate.convertAndSend("/topic/typing", chatRepository.getTypingUsers());
    }

    private void broadcastUserUpdates() {
        List<User> users = chatRepository.getConnectedUsers();
        messagingTemplate.convertAndSend("/topic/user-list", users);
        messagingTemplate.convertAndSend("/topic/user-number", users.size());
    }
}
