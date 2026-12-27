package com.krikbuzz.controller;

import com.krikbuzz.dto.chat.ChatRequest;
import com.krikbuzz.dto.chat.ChatResponse;
import com.krikbuzz.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChatResponse sendMessage(
            @PathVariable String matchId,
            @Valid @RequestBody ChatRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return chatService.sendMessage(
                matchId,
                request,
                userDetails.getUsername()
        );
    }

    @GetMapping
    public List<ChatResponse> getChatHistory(
            @PathVariable String matchId
    ) {
        return chatService.getChatHistory(matchId);
    }
}