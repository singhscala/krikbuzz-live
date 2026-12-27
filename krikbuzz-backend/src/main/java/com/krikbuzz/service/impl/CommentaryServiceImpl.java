package com.krikbuzz.service.impl;

import com.krikbuzz.config.GeminiConfig;
import com.krikbuzz.dto.ball.BallResponse;
import com.krikbuzz.entity.ai.Commentary;
import com.krikbuzz.entity.ball.Ball;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.CommentaryRepository;
import com.krikbuzz.service.CommentaryService;
import com.krikbuzz.websocket.MatchWebSocketBroadcaster;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommentaryServiceImpl implements CommentaryService {

    private final GeminiConfig geminiConfig;
    private final WebClient.Builder webClientBuilder;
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

            if (!ball.isWicket()
                    && ball.getBatterRuns() != 4
                    && ball.getBatterRuns() != 6) {
                return;
            }

            if (commentaryRepository.findByBallId(ball.getId()).isPresent()) {
                return;
            }

            String prompt = """
    You are a factual live cricket commentator.

    Generate exactly ONE short commentary sentence
    using ONLY the supplied ball data.

    Batter: %s
    Bowler: %s
    Batter runs: %d
    Extra runs: %d
    Total runs: %d
    Extra type: %s
    Wicket: %s

    STRICT RULES:
    - Never invent shots, delivery types, field placements,
      player actions, or running details.
    - Mention only facts explicitly present in the data.
    - Focus on the runs, extras, or wicket.
    - Keep it under 20 words.
    - Return only the commentary sentence.
    """.formatted(
                    ball.getBatter(),
                    ball.getBowler(),
                    ball.getBatterRuns(),
                    ball.getExtraRuns(),
                    ball.getTotalRuns(),
                    ball.getExtraType(),
                    ball.isWicket()
            );

            WebClient client = webClientBuilder
                    .baseUrl("https://generativelanguage.googleapis.com")
                    .build();

            Map<String, Object> request = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(
                                    Map.of("text", prompt)
                            ))
                    ),
                    "generationConfig", Map.of("temperature", 0.4)
            );

            Map<String, Object> response = client.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1beta/models/{model}:generateContent")
                            .queryParam("key", geminiConfig.getApiKey())
                            .build(geminiConfig.getModel()))
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            String content = extractCommentary(response);

            if (content == null || content.isBlank()) {
                log.warn("Gemini returned empty commentary for ball {}", ball.getId());
                return;
            }

            Commentary commentary = new Commentary();
            commentary.setBall(ball);
            commentary.setMatch(ball.getInnings().getMatch());
            commentary.setContent(content.trim());

            Commentary savedCommentary =
                    commentaryRepository.saveAndFlush(commentary);

            matchWebSocketBroadcaster.broadcastCommentary(
                    matchId,
                    savedCommentary
            );

        } catch (Exception exception) {
            log.error("Failed to generate commentary for match {}", matchId, exception);
        }
    }

    private String extractCommentary(Map<String, Object> response) {

        if (response == null) {
            return null;
        }

        List<?> candidates = (List<?>) response.get("candidates");

        if (candidates == null || candidates.isEmpty()) {
            return null;
        }

        Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
        Map<?, ?> content = (Map<?, ?>) candidate.get("content");
        List<?> parts = (List<?>) content.get("parts");

        if (parts == null || parts.isEmpty()) {
            return null;
        }

        Map<?, ?> part = (Map<?, ?>) parts.get(0);
        return (String) part.get("text");
    }
}