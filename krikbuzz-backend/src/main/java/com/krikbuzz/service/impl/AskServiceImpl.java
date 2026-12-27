
package com.krikbuzz.service.impl;

import com.krikbuzz.config.GeminiConfig;
import com.krikbuzz.dto.ai.AskRequest;
import com.krikbuzz.dto.ai.AskResponse;
import com.krikbuzz.entity.ball.Ball;
import com.krikbuzz.entity.innings.Innings;
import com.krikbuzz.entity.match.Match;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.InningsRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.service.AskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AskServiceImpl implements AskService {

    private final GeminiConfig geminiConfig;
    private final WebClient.Builder webClientBuilder;
    private final BallRepository ballRepository;
    private final InningsRepository inningsRepository;
    private final MatchRepository matchRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public AskResponse ask(String matchId, AskRequest request) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"
                ));

        Integer currentCycle = match.getCurrentCycle() == null
                ? 1 : match.getCurrentCycle();

        List<Innings> innings =
                inningsRepository.findByMatchIdAndCycleNumberOrderByInningsNumberAsc(
                        matchId, currentCycle
                );

        List<Ball> balls =
                ballRepository.findByMatchIdOrderBySeqAsc(matchId)
                        .stream()
                        .filter(ball -> ball.getInnings().getCycleNumber()
                                .equals(currentCycle))
                        .toList();

        StringBuilder matchData = new StringBuilder();

        matchData.append("MATCH: ")
                .append(match.getName())
                .append("\n");

        matchData.append("CURRENT CYCLE: ")
                .append(currentCycle)
                .append("\n");

        matchData.append("CURRENT INNINGS: ")
                .append(match.getCurrentInnings())
                .append("\n\n");

        matchData.append("INNINGS DETAILS:\n");

        for (Innings inning : innings) {

            int legalBalls = inning.getLegalBalls();

            String overs = (legalBalls / 6) + "." + (legalBalls % 6);

            double runRate = legalBalls == 0
                    ? 0.0
                    : (inning.getTotalRuns() * 6.0) / legalBalls;

            runRate = Math.round(runRate * 100.0) / 100.0;

            matchData.append(String.format(
                    "Innings %d: %s batting against %s, " +
                            "Score: %d/%d, Overs: %s, Run Rate: %.2f, Status: %s%n",
                    inning.getInningsNumber(),
                    inning.getBattingTeam(),
                    inning.getBowlingTeam(),
                    inning.getTotalRuns(),
                    inning.getWickets(),
                    overs,
                    runRate,
                    inning.getStatus()
            ));
        }

        matchData.append("\nBALL-BY-BALL DETAILS:\n");

        for (Ball ball : balls) {
            matchData.append(String.format(
                    "Ball %d: Batter: %s, Bowler: %s, " +
                            "Batter Runs: %d, Extras: %d, Total Runs: %d, Wicket: %s%n",
                    ball.getSeq(),
                    ball.getBatter(),
                    ball.getBowler(),
                    ball.getBatterRuns(),
                    ball.getExtraRuns(),
                    ball.getTotalRuns(),
                    ball.isWicket()
            ));
        }

        String prompt = """
                You are Krikbuzz AI, a helpful cricket match assistant.

                Answer questions about the selected match using ONLY the
                supplied match data.

                RULES:
                1. Use the innings details and ball-by-ball information.
                2. Calculate simple statistics only when the supplied data
                   is sufficient.
                3. Never invent players, scores, events or statistics.
                4. Do not use external cricket knowledge.
                5. If the requested information cannot be determined from
                   the supplied data, respond exactly:
                   "I don't have enough match data to answer that."
                6. Keep answers concise, clear and conversational.
                7. Mention the innings or team when needed to avoid ambiguity.
                8. Only answer using the CURRENT CYCLE provided in match data.
                9. Never mix scores or deliveries from previous cycles.
                10. Treat each cycle as a separate match cycle.

                MATCH DATA:
                %s

                USER QUESTION:
                %s
                """.formatted(matchData, request.getQuestion());

        WebClient client = webClientBuilder.build();

        ObjectNode body = objectMapper.createObjectNode();

        ObjectNode part = body.putArray("contents")
                .addObject()
                .putArray("parts")
                .addObject();

        part.put("text", prompt);

        try {
            JsonNode response = client.post()
                    .uri(
                            "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={key}",
                            geminiConfig.getModel(),
                            geminiConfig.getApiKey()
                    )
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            String answer = response == null
                    ? "I don't have enough match data to answer that."
                    : response.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asString("I don't have enough match data to answer that.");

            return new AskResponse(request.getQuestion(), answer);

        } catch (WebClientResponseException | WebClientRequestException ex) {

            log.error("Gemini AI Assistant failed: {}", ex.getMessage(), ex);

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI service is temporarily unavailable. Please try again."
            );
        }
    }
}
