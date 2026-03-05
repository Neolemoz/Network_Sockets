package com.example.chatapp.controller;

import com.example.chatapp.model.Message;
import com.example.chatapp.repository.ChatRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/message")
public class MessageController {

    private final ChatRepository chatRepository;

    @GetMapping
    public ResponseEntity<List<Message>> getMessages() {
        return ResponseEntity.ok(chatRepository.getMessages());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Message>> searchMessages(@RequestParam(required = false) String filter) {
        return ResponseEntity.ok(chatRepository.searchMessages(filter));
    }

    @PostMapping("/send")
    public ResponseEntity<Boolean> sendMessage(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(chatRepository.sendMessage(body.get("userID"), body.get("message")));
    }

    @DeleteMapping("/{userID}/{messageID}")
    public ResponseEntity<Boolean> deleteMessage(@PathVariable String userID, @PathVariable String messageID) {
        return ResponseEntity.ok(chatRepository.deleteMessage(userID, messageID));
    }

    @PutMapping("/edit")
    public ResponseEntity<Boolean> editMessage(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(chatRepository.editMessage(body.get("userID"), body.get("messageID"), body.get("newMessage")));
    }
}
