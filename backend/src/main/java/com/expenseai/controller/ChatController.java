package com.expenseai.controller;

import com.expenseai.dto.ChatRequest;
import com.expenseai.dto.ChatResponse;
import com.expenseai.service.ChatQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatQueryService chatQueryService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(chatQueryService.ask(request));
    }
}
