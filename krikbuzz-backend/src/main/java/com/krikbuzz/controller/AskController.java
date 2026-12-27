package com.krikbuzz.controller;

import com.krikbuzz.dto.ai.AskRequest;
import com.krikbuzz.dto.ai.AskResponse;
import com.krikbuzz.service.AskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches/{matchId}/ask")
@RequiredArgsConstructor
public class AskController {

    private final AskService askService;

    @PostMapping
    public ResponseEntity<AskResponse> ask(
            @PathVariable String matchId,
            @Valid @RequestBody AskRequest request) {

        return ResponseEntity.ok(
                askService.ask(matchId, request)
        );
    }
}