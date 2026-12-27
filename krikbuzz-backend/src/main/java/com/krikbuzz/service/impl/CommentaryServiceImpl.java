
package com.krikbuzz.service.impl;

import com.krikbuzz.dto.ball.BallResponse;
import com.krikbuzz.entity.ai.Commentary;
import com.krikbuzz.entity.ball.Ball;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.CommentaryRepository;
import com.krikbuzz.service.CommentaryService;
import com.krikbuzz.websocket.MatchWebSocketBroadcaster;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommentaryServiceImpl implements CommentaryService {

    private final BallRepository ballRepository;
    private final CommentaryRepository commentaryRepository;
    private final MatchWebSocketBroadcaster matchWebSocketBroadcaster;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void generateCommentary(String matchId, BallResponse ballResponse) {

        try {
            Ball ball = ballRepository
                    .findByMatchIdAndSeq(matchId, ballResponse.getSeq())
                    .orElseThrow(() -> new RuntimeException("Ball not found"));

            // Generate commentary only for boundaries and wickets
            if (!ball.isWicket()
                    && ball.getBatterRuns() != 4
                    && ball.getBatterRuns() != 6) {
                return;
            }

            // Prevent duplicate commentary
            if (commentaryRepository.findByBallId(ball.getId()).isPresent()) {
                return;
            }

            String content = generateFallbackCommentary(ballResponse);

            Commentary commentary = new Commentary();
            commentary.setBall(ball);
            commentary.setMatch(ball.getInnings().getMatch());
            commentary.setContent(content);

            Commentary saved = commentaryRepository.saveAndFlush(commentary);

            matchWebSocketBroadcaster.broadcastCommentary(matchId, saved);

        } catch (Exception exception) {
            log.error("Commentary generation failed for match {}", matchId, exception);
        }
    }

    private String generateFallbackCommentary(BallResponse ball) {

        if (ball.isWicket()) {
            return "OUT! " + ball.getBatter() + " is dismissed. A wicket for "
                    + ball.getBowler() + "!";
        }

        if (ball.getBatterRuns() == 6) {
            return "SIX! " + ball.getBatter()
                    + " sends it over the boundary for six!";
        }

        if (ball.getBatterRuns() == 4) {
            return "FOUR! " + ball.getBatter() + " scores a boundary!";
        }

        return ball.getBatter() + " scores " + ball.getTotalRuns() + " runs.";
    }
}
