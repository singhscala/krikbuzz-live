package com.krikbuzz.service.impl;

import com.krikbuzz.config.GeminiConfig;
import com.krikbuzz.service.ModerationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ModerationServiceImpl implements ModerationService {

    private final GeminiConfig geminiConfig;
    private final WebClient.Builder webClientBuilder;

    @Override
    public boolean isAllowed(String text) {

        String prompt = """
                You are a cricket live-chat moderation system.

                Classify the following user message.

                BLOCK messages containing:
                - Abusive or insulting language
                - Hate speech or discrimination
                - Threats or harassment
                - Explicit or sexually inappropriate content
                - Spam or malicious content

                ALLOW normal cricket discussions, opinions,
                celebrations, criticism, and friendly banter.

                Return ONLY one word:
                ALLOW or BLOCK.

                Message: %s
                """.formatted(text);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", 0
                )
        );

        Map<?, ?> response;

        try {
            response = webClientBuilder.build()
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("generativelanguage.googleapis.com")
                            .path("/v1beta/models/{model}:generateContent")
                            .queryParam("key", geminiConfig.getApiKey())
                            .build(geminiConfig.getModel()))
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

        } catch (Exception exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "AI moderation service is unavailable"
            );
        }

        String result = extractResult(response);

        if ("ALLOW".equalsIgnoreCase(result)) {
            return true;
        }

        if ("BLOCK".equalsIgnoreCase(result)) {
            return false;
        }

        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Invalid response from AI moderation service"
        );
    }

    private String extractResult(Map<?, ?> response) {

        if (response == null) {
            return "";
        }

        Object candidatesObject = response.get("candidates");

        if (!(candidatesObject instanceof List<?> candidates)
                || candidates.isEmpty()) {
            return "";
        }

        if (!(candidates.get(0) instanceof Map<?, ?> candidate)) {
            return "";
        }

        if (!(candidate.get("content") instanceof Map<?, ?> content)) {
            return "";
        }

        if (!(content.get("parts") instanceof List<?> parts)
                || parts.isEmpty()) {
            return "";
        }

        if (!(parts.get(0) instanceof Map<?, ?> part)) {
            return "";
        }

        Object text = part.get("text");

        return text instanceof String value ? value.trim() : "";
    }
}