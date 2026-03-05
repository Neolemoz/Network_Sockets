package org.example.chatapp.ws;

import org.example.chatapp.dto.CreateMessage;
import org.example.chatapp.dto.DeleteMessage;
import org.example.chatapp.dto.EditMessage;
import org.example.chatapp.dto.ErrorPayload;
import org.example.chatapp.dto.TypingUpdate;
import org.example.chatapp.model.MessageModel;
import org.example.chatapp.model.UserModel;
import org.example.chatapp.repository.MessageRepository;
import org.example.chatapp.repository.UserRepository;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Controller
public class WebSocketController {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    private final Set<UUID> typingUsers = ConcurrentHashMap.newKeySet();

    public WebSocketController(
            MessageRepository messageRepository,
            UserRepository userRepository,
            SimpMessagingTemplate messagingTemplate
    ) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat/message")
    public void sendMessage(CreateMessage message, Principal principal) {
        if (message == null || message.getUserID() == null) {
            sendError(principal, "Missing userID");
            return;
        }
        if (!principalMatches(principal, message.getUserID())) {
            sendError(principal, "User ID does not match connection");
            return;
        }

        UserModel user = userRepository.getUserByID(message.getUserID());
        if (user == null) {
            sendError(principal, "Unknown user");
            return;
        }

        boolean ok = messageRepository.sendMessage(message.getUserID(), message.getMessage());
        if (!ok) {
            sendError(principal, "Failed to send message");
            return;
        }

        broadcastMessages();
    }

    @MessageMapping("/chat/delete-message")
    public void deleteMessage(DeleteMessage request, Principal principal) {
        if (request == null || request.getUserID() == null || request.getMessageID() == null) {
            sendError(principal, "Missing userID or messageID");
            return;
        }
        if (!principalMatches(principal, request.getUserID())) {
            sendError(principal, "User ID does not match connection");
            return;
        }

        UserModel user = userRepository.getUserByID(request.getUserID());
        if (user == null) {
            sendError(principal, "Unknown user");
            return;
        }

        MessageModel existing = messageRepository.getMessage(request.getUserID(), request.getMessageID());
        if (existing == null) {
            sendError(principal, "Message not found");
            return;
        }
        if (existing.isDeleted()) {
            sendError(principal, "Message already deleted");
            return;
        }
        if (existing.getUser() == null || !existing.getUser().getUserID().equals(request.getUserID())) {
            sendError(principal, "Cannot delete another user's message");
            return;
        }

        boolean ok = messageRepository.deleteMessage(request.getUserID(), request.getMessageID());
        if (!ok) {
            sendError(principal, "Failed to delete message");
            return;
        }

        broadcastMessages();
    }

    @MessageMapping("/chat/edit-message")
    public void editMessage(EditMessage request, Principal principal) {
        if (request == null || request.getUserID() == null || request.getMessageID() == null) {
            sendError(principal, "Missing userID or messageID");
            return;
        }
        if (!principalMatches(principal, request.getUserID())) {
            sendError(principal, "User ID does not match connection");
            return;
        }

        UserModel user = userRepository.getUserByID(request.getUserID());
        if (user == null) {
            sendError(principal, "Unknown user");
            return;
        }

        MessageModel existing = messageRepository.getMessage(request.getUserID(), request.getMessageID());
        if (existing == null) {
            sendError(principal, "Message not found");
            return;
        }
        if (existing.isDeleted()) {
            sendError(principal, "Message already deleted");
            return;
        }
        if (existing.getUser() == null || !existing.getUser().getUserID().equals(request.getUserID())) {
            sendError(principal, "Cannot edit another user's message");
            return;
        }

        boolean ok = messageRepository.editMessage(
                request.getUserID(),
                request.getMessageID(),
                request.getNewMessage()
        );
        if (!ok) {
            sendError(principal, "Failed to edit message");
            return;
        }

        broadcastMessages();
    }

    // ส่ง list คนที่กำลังพิมพ์ออก /topic/typing เป็น UserModel[]
    @MessageMapping("/chat/typing")
    public void typing(TypingUpdate update, Principal principal) {
        if (update == null || update.getUserID() == null) {
            sendError(principal, "Missing userID");
            return;
        }
        if (!principalMatches(principal, update.getUserID())) {
            sendError(principal, "User ID does not match connection");
            return;
        }

        UserModel user = userRepository.getUserByID(update.getUserID());
        if (user == null) {
            sendError(principal, "Unknown user");
            return;
        }

        if (update.isTyping()) typingUsers.add(update.getUserID());
        else typingUsers.remove(update.getUserID());

        broadcastTypingUsers();
    }

    private void broadcastMessages() {
        messagingTemplate.convertAndSend("/topic/messages", messageRepository.getMessages());
    }

    private void broadcastTypingUsers() {
        List<UserModel> usersTyping = new ArrayList<>();
        for (UUID id : typingUsers) {
            UserModel u = userRepository.getUserByID(id);
            if (u != null) usersTyping.add(u);
        }
        usersTyping.sort(Comparator.comparing(UserModel::getName, String.CASE_INSENSITIVE_ORDER));
        messagingTemplate.convertAndSend("/topic/typing", usersTyping);
    }

    private void sendError(Principal principal, String message) {
        if (principal == null || principal.getName() == null) return;
        messagingTemplate.convertAndSendToUser(
                principal.getName(),
                "/queue/errors",
                new ErrorPayload(message)
        );
    }

    private boolean principalMatches(Principal principal, UUID userId) {
        return principal != null
                && principal.getName() != null
                && principal.getName().equals(userId.toString());
    }
}