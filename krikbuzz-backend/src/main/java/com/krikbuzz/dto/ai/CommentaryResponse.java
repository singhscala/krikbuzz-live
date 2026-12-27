package com.krikbuzz.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CommentaryResponse {

    private Long id;
    private String content;
    private LocalDateTime createdAt;
}