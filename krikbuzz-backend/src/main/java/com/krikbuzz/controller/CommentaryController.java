package com.krikbuzz.controller;

import com.krikbuzz.dto.ai.CommentaryResponse;
import com.krikbuzz.repository.CommentaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/commentaries")
@RequiredArgsConstructor
public class CommentaryController {

    private final CommentaryRepository commentaryRepository;

    @GetMapping
    public List<CommentaryResponse> getCommentaries(
            @PathVariable String matchId) {

        return commentaryRepository
                .findByMatchIdOrderByCreatedAtDesc(matchId)
                .stream()
                .map(commentary -> new CommentaryResponse(
                        commentary.getId(),
                        commentary.getContent(),
                        commentary.getCreatedAt()
                ))
                .toList();
    }
}