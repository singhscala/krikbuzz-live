package com.krikbuzz.service;

import com.krikbuzz.dto.chat.ChatRequest;
import com.krikbuzz.dto.chat.ChatResponse;

import java.util.List;

public interface ChatService {
    ChatResponse sendMessage(
            String matchId,
            ChatRequest request,
            String email
    );

    List<ChatResponse> getChatHistory(String matchId);
}
