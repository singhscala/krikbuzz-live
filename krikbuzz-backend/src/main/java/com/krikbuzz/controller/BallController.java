package com.krikbuzz.controller;

import com.krikbuzz.dto.ball.BallsResponse;
import com.krikbuzz.service.BallService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/matches/{matchId}/balls")
@RequiredArgsConstructor
public class BallController {

    private final BallService ballService;

    @GetMapping
    public BallsResponse getBalls(
            @PathVariable String matchId,
            @RequestParam(defaultValue = "0") Long since) {

        if (since < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "since must be zero or greater"
            );
        }

        return new BallsResponse(
                ballService.getBalls(matchId, since)
        );
    }
}