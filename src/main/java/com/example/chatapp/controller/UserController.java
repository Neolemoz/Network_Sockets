package com.example.chatapp.controller;

import com.example.chatapp.model.User;
import com.example.chatapp.repository.ChatRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/user")
public class UserController {

    private final ChatRepository chatRepository;

    @PostMapping("/add")
    public ResponseEntity<String> addUser(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        if (username == null || username.isBlank()) return ResponseEntity.badRequest().build();
        return ResponseEntity.ok(chatRepository.addUser(username.trim()).getUserID());
    }

    @GetMapping("/user-list")
    public ResponseEntity<List<User>> getUserList() {
        return ResponseEntity.ok(chatRepository.getConnectedUsers());
    }

    @GetMapping("/user-number")
    public ResponseEntity<Integer> getUserNumber() {
        return ResponseEntity.ok(chatRepository.getConnectedUsers().size());
    }

    @GetMapping("/typing")
    public ResponseEntity<List<User>> getTypingUsers() {
        return ResponseEntity.ok(chatRepository.getTypingUsers());
    }
}
