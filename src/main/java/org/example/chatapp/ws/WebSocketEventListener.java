package org.example.chatapp.ws;

import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketEventListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final Set<String> onlineUsers = ConcurrentHashMap.newKeySet();

    public WebSocketEventListener(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @EventListener
    public void handleConnect(SessionConnectedEvent event) {
        Principal user = event.getUser();
        if (user == null || user.getName() == null || user.getName().isBlank()) {
            return;
        }
        onlineUsers.add(user.getName());
        broadcastUsers();
    }

    @EventListener
    public void handleDisconnect(SessionDisconnectEvent event) {
        Principal user = event.getUser();
        if (user == null || user.getName() == null) {
            return;
        }
        onlineUsers.remove(user.getName());
        broadcastUsers();
    }

    private void broadcastUsers() {
        messagingTemplate.convertAndSend("/topic/user-number", onlineUsers.size());
        List<String> users = new ArrayList<>(onlineUsers);
        Collections.sort(users);
        messagingTemplate.convertAndSend("/topic/user-list", users);
    }
}
