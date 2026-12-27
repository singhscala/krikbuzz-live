package com.krikbuzz.controller;

import com.krikbuzz.dto.prediction.PredictionHistoryResponse;
import com.krikbuzz.service.PredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/predictions")
@RequiredArgsConstructor
public class MyPredictionController {

    private final PredictionService predictionService;

    @GetMapping("/my")
    public List<PredictionHistoryResponse> getMyPredictions(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return predictionService.getMyPredictions(
                userDetails.getUsername()
        );
    }
}