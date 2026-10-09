package com.example.silvercareapi.controller;

import com.example.silvercareapi.dto.ApiResponse;
import com.example.silvercareapi.dto.MessageRequest;
import com.example.silvercareapi.entity.Message;
import com.example.silvercareapi.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping
    public ApiResponse<List<Message>> getMessages() {
        return ApiResponse.success(messageService.getMessages());
    }

    @PostMapping
    public ApiResponse<Message> sendMessage(@Valid @RequestBody MessageRequest request) {
        return ApiResponse.success(messageService.sendMessage(request));
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Message> markRead(@PathVariable Long id) {
        return ApiResponse.success(messageService.markRead(id));
    }
}
