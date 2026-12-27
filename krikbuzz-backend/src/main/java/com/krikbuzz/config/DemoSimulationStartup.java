package com.krikbuzz.config;

import com.krikbuzz.entity.match.MatchStatus;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.service.MatchSimulatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DemoSimulationStartup {

    private final MatchRepository matchRepository;
    private final MatchSimulatorService matchSimulatorService;

    @EventListener(ApplicationReadyEvent.class)
    public void startDemoSimulation() {

        matchRepository.findById("demo")
                .filter(match -> match.getStatus() == MatchStatus.LIVE)
                .ifPresent(match -> {
                    matchSimulatorService.startSimulation("demo");
                    System.out.println(
                            "Krikbuzz demo simulation started successfully!"
                    );
                });
    }
}
