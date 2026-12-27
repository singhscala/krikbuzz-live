package com.krikbuzz.dto.chat;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class ChatResponse {

    private Long id;
    private Long userId;
    private String name;
    private String text;
    private LocalDateTime createdAt;
}