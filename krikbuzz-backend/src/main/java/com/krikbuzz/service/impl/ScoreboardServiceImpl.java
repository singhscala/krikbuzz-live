package com.krikbuzz.service.impl;

import com.krikbuzz.dto.match.InningsScoreResponse;
import com.krikbuzz.dto.match.ScoreboardResponse;
import com.krikbuzz.entity.innings.Innings;
import com.krikbuzz.entity.match.Match;
import com.krikbuzz.repository.InningsRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.service.ScoreboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ScoreboardServiceImpl implements ScoreboardService {

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;


    @Override
    @Transactional(readOnly = true)
    public ScoreboardResponse getScoreboard(String matchId) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"
                ));

        Integer currentCycle = match.getCurrentCycle() == null
                ? 1 : match.getCurrentCycle();

        List<Innings> currentCycleInnings =
                inningsRepository.findByMatchIdAndCycleNumberOrderByInningsNumberAsc(
                        matchId, currentCycle
                );

        Innings currentInnings = currentCycleInnings.stream()
                .filter(i -> i.getInningsNumber()
                        .equals(match.getCurrentInnings()))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Current innings not found"
                ));

        List<InningsScoreResponse> inningsScores =
                currentCycleInnings.stream()
                        .map(this::mapInnings)
                        .toList();

        InningsScoreResponse current = mapInnings(currentInnings);

        return new ScoreboardResponse(
                match.getId(),
                currentCycle,
                current.getInningsNumber(),
                current.getBattingTeam(),
                current.getBowlingTeam(),
                current.getTotalRuns(),
                current.getWickets(),
                current.getOvers(),
                current.getRunRate(),
                current.getStatus(),
                inningsScores
        );
    }

    private InningsScoreResponse mapInnings(Innings innings) {

        int legalBalls = innings.getLegalBalls();

        String overs = (legalBalls / 6) + "." + (legalBalls % 6);

        double runRate = legalBalls == 0
                ? 0.0
                : (innings.getTotalRuns() * 6.0) / legalBalls;

        runRate = Math.round(runRate * 100.0) / 100.0;

        return new InningsScoreResponse(
                innings.getInningsNumber(),
                innings.getBattingTeam(),
                innings.getBowlingTeam(),
                innings.getTotalRuns(),
                innings.getWickets(),
                overs,
                runRate,
                innings.getStatus().name()
        );
    }
}
