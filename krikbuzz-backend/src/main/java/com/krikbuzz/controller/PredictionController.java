package com.krikbuzz.controller;

import com.krikbuzz.dto.prediction.PredictionRequest;
import com.krikbuzz.dto.prediction.PredictionResponse;
import com.krikbuzz.service.PredictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches/{matchId}/predictions")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService predictionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PredictionResponse submitPrediction(
            @PathVariable String matchId,
            @Valid @RequestBody PredictionRequest request,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return predictionService.submitPrediction(
                matchId,
                request,
                userDetails.getUsername()
        );
    }
}
