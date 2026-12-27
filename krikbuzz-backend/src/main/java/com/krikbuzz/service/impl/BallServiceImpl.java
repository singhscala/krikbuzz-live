
package com.krikbuzz.service.impl;

import com.krikbuzz.dto.ball.BallRequest;
import com.krikbuzz.dto.ball.BallResponse;
import com.krikbuzz.entity.ai.MatchSequence;
import com.krikbuzz.entity.ball.Ball;
import com.krikbuzz.entity.ball.ExtraType;
import com.krikbuzz.entity.innings.Innings;
import com.krikbuzz.entity.innings.InningsStatus;
import com.krikbuzz.entity.match.Match;
import com.krikbuzz.entity.match.MatchStatus;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.InningsRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.MatchSequenceRepository;
import com.krikbuzz.service.BallService;
import com.krikbuzz.service.CommentaryService;
import com.krikbuzz.service.PredictionScoringService;
import com.krikbuzz.websocket.MatchWebSocketBroadcaster;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BallServiceImpl implements BallService {

    private final BallRepository ballRepository;
    private final InningsRepository inningsRepository;
    private final MatchSequenceRepository matchSequenceRepository;
    private final MatchWebSocketBroadcaster matchWebSocketBroadcaster;
    private final PredictionScoringService predictionScoringService;
    private final CommentaryService commentaryService;
    private final MatchRepository matchRepository;

    @Transactional
    public BallResponse addBall(String matchId, BallRequest request) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found"));

        Integer currentCycle = match.getCurrentCycle() == null
                ? 1 : match.getCurrentCycle();

        Integer currentInnings = match.getCurrentInnings();

        Innings innings = inningsRepository
                .findByMatchIdAndCycleNumberAndInningsNumber(
                        matchId, currentCycle, currentInnings)
                .orElseThrow(() -> new IllegalArgumentException("Innings not found"));

        if (innings.getStatus() != InningsStatus.IN_PROGRESS) {
            throw new IllegalStateException("Innings is not in progress");
        }

        // Allocate continuous match-wide sequence
        MatchSequence matchSequence = matchSequenceRepository
                .lockByMatchId(matchId)
                .orElseThrow(() ->
                        new IllegalStateException("Match sequence not initialized"));

        Long seq = matchSequence.getLastSequence() + 1;
        matchSequence.setLastSequence(seq);
        matchSequenceRepository.save(matchSequence);

        ExtraType extraType = request.getExtraType();

        boolean legal = extraType != ExtraType.WIDE
                && extraType != ExtraType.NO_BALL;

        int batterRuns = request.getBatterRuns();
        int extraRuns = request.getExtraRuns();
        int totalRuns = batterRuns + extraRuns;

        int legalBallsBefore = innings.getLegalBalls();
        int overNumber = legalBallsBefore / 6 + 1;
        int ballNumber = legalBallsBefore % 6 + 1;

        Ball ball = new Ball();

        ball.setMatchId(matchId);
        ball.setInnings(innings);
        ball.setSeq(seq);
        ball.setOverNumber(overNumber);
        ball.setBallNumber(ballNumber);
        ball.setBatter(request.getBatter());
        ball.setBowler(request.getBowler());
        ball.setBatterRuns(batterRuns);
        ball.setExtraRuns(extraRuns);
        ball.setTotalRuns(totalRuns);
        ball.setExtraType(extraType);
        ball.setLegal(legal);
        ball.setWicket(request.isWicket());
        ball.setWicketType(request.getWicketType());

        ballRepository.save(ball);

        // Update innings score
        innings.setTotalRuns(innings.getTotalRuns() + totalRuns);

        if (request.isWicket()) {
            innings.setWickets(innings.getWickets() + 1);
        }

        if (legal) {
            innings.setLegalBalls(innings.getLegalBalls() + 1);
        }

        inningsRepository.save(innings);

        // Check innings completion
        handleInningsCompletion(match, innings);

        // Score predictions after every completed over
        if (legal && innings.getLegalBalls() % 6 == 0) {
            predictionScoringService.scoreCompletedOver(
                    matchId,
                    innings.getId(),
                    overNumber
            );
        }

        BallResponse response = new BallResponse(
                seq,
                innings.getCycleNumber(),
                innings.getInningsNumber(),
                overNumber,
                ballNumber,
                ball.getBatter(),
                ball.getBowler(),
                batterRuns,
                extraRuns,
                totalRuns,
                extraType.name(),
                legal,
                request.isWicket(),
                request.getWicketType() == null
                        ? null : request.getWicketType().name()
        );

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        matchWebSocketBroadcaster.broadcastBall(matchId, response);
                        commentaryService.generateCommentary(matchId, response);
                    }
                }
        );

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BallResponse> getBalls(String matchId, Long since) {

        return ballRepository
                .findByMatchIdAndSeqGreaterThanOrderBySeqAsc(matchId, since)
                .stream()
                .map(ball -> new BallResponse(
                        ball.getSeq(),
                        ball.getInnings().getCycleNumber(),
                        ball.getInnings().getInningsNumber(),
                        ball.getOverNumber(),
                        ball.getBallNumber(),
                        ball.getBatter(),
                        ball.getBowler(),
                        ball.getBatterRuns(),
                        ball.getExtraRuns(),
                        ball.getTotalRuns(),
                        ball.getExtraType().name(),
                        ball.isLegal(),
                        ball.isWicket(),
                        ball.getWicketType() == null
                                ? null : ball.getWicketType().name()
                ))
                .toList();
    }

    private void handleInningsCompletion(Match match, Innings innings) {

        boolean allOut = innings.getWickets() >= 10;

        boolean oversCompleted = innings.getLegalBalls() >= 300;

        Integer cycle = match.getCurrentCycle() == null
                ? 1 : match.getCurrentCycle();

        // First innings completed
        if (innings.getInningsNumber() == 1 &&
                (allOut || oversCompleted)) {

            innings.setStatus(InningsStatus.COMPLETED);
            inningsRepository.save(innings);

            Innings secondInnings = inningsRepository
                    .findByMatchIdAndCycleNumberAndInningsNumber(
                            match.getId(), cycle, 2)
                    .orElseThrow(() ->
                            new IllegalStateException("Second innings not found"));

            secondInnings.setStatus(InningsStatus.IN_PROGRESS);
            inningsRepository.save(secondInnings);

            match.setCurrentInnings(2);
            match.setStatus(MatchStatus.LIVE);
            matchRepository.save(match);

            System.out.println("SECOND INNINGS STARTED: "
                    + secondInnings.getBattingTeam());

            return;
        }

        // Second innings completion
        if (innings.getInningsNumber() == 2) {

            Innings firstInnings = inningsRepository
                    .findByMatchIdAndCycleNumberAndInningsNumber(
                            match.getId(), cycle, 1)
                    .orElseThrow(() ->
                            new IllegalStateException("First innings not found"));

            int target = firstInnings.getTotalRuns() + 1;

            boolean targetReached = innings.getTotalRuns() >= target;

            if (targetReached || allOut || oversCompleted) {

                innings.setStatus(InningsStatus.COMPLETED);
                inningsRepository.save(innings);

                System.out.println("MATCH COMPLETED. Cycle: " + cycle
                        + ", Target: " + target
                        + ", Final score: " + innings.getTotalRuns());

                // Only the permanent demo match automatically restarts.
                if ("demo".equalsIgnoreCase(match.getId())) {
                    startNextDemoCycle(match, cycle + 1);
                } else {
                    match.setStatus(MatchStatus.COMPLETED);
                    matchRepository.save(match);
                }
            }
        }
    }

    private void startNextDemoCycle(Match match, Integer nextCycle) {

        // Create a fresh first innings
        createInnings(
                match,
                nextCycle,
                1,
                match.getTeam1(),
                match.getTeam2(),
                InningsStatus.IN_PROGRESS
        );

        // Create a fresh second innings
        createInnings(
                match,
                nextCycle,
                2,
                match.getTeam2(),
                match.getTeam1(),
                InningsStatus.NOT_STARTED
        );

        match.setCurrentCycle(nextCycle);
        match.setCurrentInnings(1);
        match.setStatus(MatchStatus.LIVE);

        matchRepository.save(match);

        System.out.println("NEW DEMO CYCLE STARTED: " + nextCycle);
    }

    private void createInnings(
            Match match,
            Integer cycle,
            Integer inningsNumber,
            String battingTeam,
            String bowlingTeam,
            InningsStatus status
    ) {
        Innings innings = new Innings();

        innings.setMatch(match);
        innings.setCycleNumber(cycle);
        innings.setInningsNumber(inningsNumber);
        innings.setBattingTeam(battingTeam);
        innings.setBowlingTeam(bowlingTeam);
        innings.setTotalRuns(0);
        innings.setWickets(0);
        innings.setLegalBalls(0);
        innings.setStatus(status);

        inningsRepository.save(innings);
    }
}
