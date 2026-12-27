
package com.krikbuzz.websocket;

import com.krikbuzz.dto.ball.BallResponse;
import com.krikbuzz.service.BallService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import com.krikbuzz.auth.JwtService;
import com.krikbuzz.security.CustomUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.socket.TextMessage;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Component
@Slf4j
@RequiredArgsConstructor
public class MatchWebSocketHandler extends TextWebSocketHandler {

    private final BallService ballService;
    private final MatchWebSocketBroadcaster broadcaster;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;
    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {

        var params = UriComponentsBuilder
                .fromUri(session.getUri())
                .build()
                .getQueryParams();

        String matchId = params.getFirst("matchId");
        String sinceValue = params.getFirst("since");

        if (matchId == null || matchId.isBlank()) {
            closeSession(session);
            return;
        }

        long since = 0;

        try {
            if (sinceValue != null) {
                since = Long.parseLong(sinceValue);
            }

            if (since < 0) {
                closeSession(session);
                return;
            }

        } catch (NumberFormatException e) {
            closeSession(session);
            return;
        }

        session.getAttributes().put("matchId", matchId);
        session.getAttributes().put("lastSeq", since);

        synchronized (broadcaster.getMatchLock(matchId)) {

            broadcaster.addSession(matchId, session);

            List<BallResponse> missedBalls =
                    ballService.getBalls(matchId, since);

            for (BallResponse ball : missedBalls) {
                if (!broadcaster.sendBall(session, ball)) {
                    closeSession(session);
                    break;
                }
            }
        }

        log.info("WebSocket connected: match={}, since={}", matchId, since);
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status
    ) {
        String matchId = (String) session.getAttributes().get("matchId");

        if (matchId != null) {
            broadcaster.removeSession(matchId, session);
        }
    }

    private void closeSession(WebSocketSession session) {
        try {
            if (session.isOpen()) {
                session.close(CloseStatus.BAD_DATA);
            }
        } catch (Exception e) {
            log.error("Error closing WebSocket session", e);
        }
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage message
    ) throws Exception {

        try {
            JsonNode json = objectMapper.readTree(message.getPayload());

            String type = json.path("type").asString();

            if (!"authenticate".equals(type)) {
                return;
            }

            if (Boolean.TRUE.equals(
                    session.getAttributes().get("chatAuthenticated"))) {
                return;
            }

            String token = json.path("token").asString();

            if (token == null || token.isBlank()) {
                closeSession(session);
                return;
            }

            String email = jwtService.extractEmail(token);

            if (!jwtService.isTokenValid(token, email)) {
                closeSession(session);
                return;
            }

            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(email);

            boolean isFan = userDetails.getAuthorities()
                    .stream()
                    .anyMatch(authority ->
                            authority.getAuthority().equals("ROLE_FAN"));

            if (!isFan) {
                closeSession(session);
                return;
            }

            session.getAttributes().put("chatAuthenticated", true);
            session.getAttributes().put("userEmail", email);

            session.sendMessage(new TextMessage(
                    "{\"type\":\"auth\",\"authenticated\":true}"
            ));

            log.info("WebSocket chat authenticated: {}", email);

        } catch (Exception exception) {
            log.error("WebSocket authentication failed", exception);
            closeSession(session);
        }
    }
}
