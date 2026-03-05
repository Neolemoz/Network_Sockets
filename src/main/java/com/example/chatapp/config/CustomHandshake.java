package com.example.chatapp.config;

import org.springframework.http.server.ServerHttpRequest;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

public class CustomHandshake extends DefaultHandshakeHandler {

    @Override
    protected Principal determineUser(ServerHttpRequest request,
                                      WebSocketHandler wsHandler,
                                      Map<String, Object> attributes) {
        String queryString = request.getURI().getQuery();
        String userID = null;
        if (queryString != null) {
            for (String param : queryString.split("&")) {
                String[] kv = param.split("=", 2);
                if (kv.length == 2 && kv[0].equals("userID")) {
                    userID = kv[1];
                    break;
                }
            }
        }
        return new StompPrincipal(userID != null ? userID : UUID.randomUUID().toString());
    }
}
