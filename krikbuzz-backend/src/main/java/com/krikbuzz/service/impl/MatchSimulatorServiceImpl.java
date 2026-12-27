package com.krikbuzz.service.impl;

import com.krikbuzz.dto.ball.BallRequest;
import com.krikbuzz.entity.ball.ExtraType;
import com.krikbuzz.entity.ball.WicketType;
import com.krikbuzz.entity.innings.Innings;
import com.krikbuzz.entity.match.Match;
import com.krikbuzz.repository.InningsRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.service.BallService;
import com.krikbuzz.service.MatchSimulatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class MatchSimulatorServiceImpl implements MatchSimulatorService {

    private final BallService ballService;
    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;

    private final Random random = new Random();

    private final Set<String> activeMatches =
            ConcurrentHashMap.newKeySet();

    @Override
    public void startSimulation(String matchId) {
        activeMatches.add(matchId);
    }

    @Scheduled(fixedDelay = 3000)
    public void simulateBall() {

        for (String matchId : activeMatches) {

            try {
                Match match = matchRepository.findById(matchId)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Match not found"));

                if (match.getCurrentInnings() == null) {
                    continue;
                }

                Innings innings = inningsRepository
                        .findByMatchIdAndInningsNumber(
                                matchId,
                                match.getCurrentInnings()
                        )
                        .orElseThrow(() ->
                                new IllegalStateException("Innings not found"));

                if (!innings.getStatus().name().equals("IN_PROGRESS")) {
                    continue;
                }

                BallRequest request = generateBall(
                        innings.getBattingTeam(),
                        innings.getBowlingTeam()
                );

                ballService.addBall(matchId, request);

            } catch (Exception e) {
                System.err.println(
                        "Simulation error for match " + matchId
                                + ": " + e.getMessage()
                );
            }
        }
    }

    private BallRequest generateBall(
            String battingTeam,
            String bowlingTeam) {

        BallRequest request = new BallRequest();

        request.setBatter(
                battingTeam.equalsIgnoreCase("Australia")
                        ? "Steve Smith" : "Virat Kohli"
        );

        request.setBowler(
                bowlingTeam.equalsIgnoreCase("India")
                        ? "Jasprit Bumrah" : "Pat Cummins"
        );

        int[] possibleRuns = {0, 0, 1, 1, 2, 3, 4, 6};

        request.setBatterRuns(
                possibleRuns[random.nextInt(possibleRuns.length)]
        );

        request.setExtraRuns(0);
        request.setExtraType(ExtraType.NONE);

        boolean wicket = random.nextInt(20) == 0;

        request.setWicket(wicket);
        request.setWicketType(
                wicket ? WicketType.BOWLED : null
        );

        return request;
    }
}