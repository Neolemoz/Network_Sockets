package org.example.chatapp.controller;

import org.example.chatapp.dto.CreateMessage;
import org.example.chatapp.dto.EditMessage;
import org.example.chatapp.model.MessageModel;
import org.example.chatapp.repository.MessageRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/message")
public class MessageController {

    private final MessageRepository messageRepository;

    public MessageController(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @GetMapping
    public List<MessageModel> getMessages() {
        return messageRepository.getMessages();
    }

    @PostMapping("/send")
    public boolean sendMessage(@RequestBody CreateMessage message) {
        return messageRepository.sendMessage(
                message.getUserID(),
                message.getMessage()
        );
    }

    @DeleteMapping("/{userID}/{messageID}")
    public boolean deleteMessage(
            @PathVariable UUID userID,
            @PathVariable UUID messageID
    ) {
        return messageRepository.deleteMessage(userID, messageID);
    }

    // ✅ GET /message/search?filter=<keyword>
    @GetMapping("/search")
    public List<MessageModel> searchMessages(@RequestParam String filter) {
        return messageRepository.searchMessages(filter);
    }

    // ✅ PUT /message/edit
    @PutMapping("/edit")
    public boolean editMessage(@RequestBody EditMessage req) {
        return messageRepository.editMessage(
                req.getUserID(),
                req.getMessageID(),
                req.getNewMessage()
        );
    }
}