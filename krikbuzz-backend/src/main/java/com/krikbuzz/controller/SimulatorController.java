package com.krikbuzz.controller;

import com.krikbuzz.service.MatchSimulatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class SimulatorController {

    private final MatchSimulatorService matchSimulatorService;

    @PostMapping("/{matchId}/simulate")
    public ResponseEntity<String> startSimulation(
            @PathVariable String matchId) {

        matchSimulatorService.startSimulation(matchId);

        return ResponseEntity.ok("Match simulation started");
    }
}
