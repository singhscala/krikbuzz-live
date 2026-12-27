package com.krikbuzz.service.impl;

import com.krikbuzz.dto.match.MatchRequest;
import com.krikbuzz.dto.match.MatchResponse;
import com.krikbuzz.entity.ai.MatchSequence;
import com.krikbuzz.entity.innings.Innings;
import com.krikbuzz.entity.innings.InningsStatus;
import com.krikbuzz.entity.match.Match;
import com.krikbuzz.entity.match.MatchStatus;
import com.krikbuzz.repository.InningsRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.MatchSequenceRepository;
import com.krikbuzz.service.MatchService;
import com.krikbuzz.service.MatchSimulatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final MatchSequenceRepository matchSequenceRepository;
    private final MatchSimulatorService matchSimulatorService;

    public List<MatchResponse> getAllMatches() {
        return matchRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public MatchResponse createMatch(MatchRequest request) {

        if (request.getTeam1().equalsIgnoreCase(request.getTeam2())) {
            throw new IllegalArgumentException("Both teams cannot be the same");
        }

        Match match = new Match();
        match.setId(UUID.randomUUID().toString());
        match.setName(request.getName().trim());
        match.setTeam1(request.getTeam1().trim());
        match.setTeam2(request.getTeam2().trim());
        match.setStatus(MatchStatus.LIVE);
        match.setCurrentInnings(1);
        match.setCurrentCycle(1);

        Match savedMatch = matchRepository.save(match);

        // First innings
        createInnings(savedMatch, 1,
                savedMatch.getTeam1(), savedMatch.getTeam2(),
                InningsStatus.IN_PROGRESS);

        // Second innings
        createInnings(savedMatch, 2,
                savedMatch.getTeam2(), savedMatch.getTeam1(),
                InningsStatus.NOT_STARTED);

        // Initialize sequence
        MatchSequence sequence = new MatchSequence();
        sequence.setMatchId(savedMatch.getId());
        sequence.setLastSequence(0L);
        matchSequenceRepository.save(sequence);

        String matchId = savedMatch.getId();

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        matchSimulatorService.startSimulation(matchId);
                    }
                }
        );

        return mapToResponse(savedMatch);
    }

    private void createInnings(
            Match match,
            int number,
            String battingTeam,
            String bowlingTeam,
            InningsStatus status) {

        Innings innings = new Innings();
        innings.setMatch(match);
        innings.setCycleNumber(1);
        innings.setInningsNumber(number);
        innings.setBattingTeam(battingTeam);
        innings.setBowlingTeam(bowlingTeam);
        innings.setTotalRuns(0);
        innings.setWickets(0);
        innings.setLegalBalls(0);
        innings.setStatus(status);

        inningsRepository.save(innings);
    }

    private MatchResponse mapToResponse(Match match) {
        return new MatchResponse(
                match.getId(),
                match.getName(),
                match.getTeam1(),
                match.getTeam2(),
                match.getStatus().name(),
                match.getCurrentInnings()
        );
    }
}
