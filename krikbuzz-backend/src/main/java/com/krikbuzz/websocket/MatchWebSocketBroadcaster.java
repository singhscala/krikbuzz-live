
package com.krikbuzz.websocket;

import com.krikbuzz.dto.ball.BallResponse;
import com.krikbuzz.dto.chat.ChatResponse;
import com.krikbuzz.entity.ai.Commentary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class MatchWebSocketBroadcaster {

    private final ObjectMapper objectMapper;

    private final ConcurrentHashMap<String, Set<WebSocketSession>> sessions =
            new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, Object> matchLocks =
            new ConcurrentHashMap<>();

    public Object getMatchLock(String matchId) {
        return matchLocks.computeIfAbsent(matchId, key -> new Object());
    }

    public void addSession(String matchId, WebSocketSession session) {
        sessions.computeIfAbsent(
                matchId, key -> ConcurrentHashMap.newKeySet()
        ).add(session);
    }

    public void removeSession(String matchId, WebSocketSession session) {
        Set<WebSocketSession> matchSessions = sessions.get(matchId);

        if (matchSessions != null) {
            matchSessions.remove(session);

            if (matchSessions.isEmpty()) {
                sessions.remove(matchId, matchSessions);
            }
        }
    }

    public boolean sendBall(WebSocketSession session, BallResponse ball) {
        try {
            ObjectNode message = objectMapper.valueToTree(ball);
            message.put("type", "ball");

            session.sendMessage(
                    new TextMessage(objectMapper.writeValueAsString(message))
            );

            session.getAttributes().put("lastSeq", ball.getSeq());
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public void broadcastBall(String matchId, BallResponse ball) {
        synchronized (getMatchLock(matchId)) {

            Set<WebSocketSession> matchSessions = sessions.get(matchId);

            if (matchSessions == null) return;

            for (WebSocketSession session : matchSessions) {
                Object value = session.getAttributes().get("lastSeq");

                long lastSeq = value instanceof Number
                        ? ((Number) value).longValue() : 0L;

                if (ball.getSeq() > lastSeq && session.isOpen()) {
                    sendBall(session, ball);
                }
            }
        }
    }

    public void broadcastChat(String matchId, ChatResponse response) {

        try {
            ObjectNode json = objectMapper.createObjectNode();

            json.put("type", "chat");
            json.put("id", response.getId());
            json.put("userId", response.getUserId());
            json.put("name", response.getName());
            json.put("text", response.getText());
            json.put("createdAt", response.getCreatedAt().toString());

            TextMessage message = new TextMessage(
                    objectMapper.writeValueAsString(json)
            );

            synchronized (getMatchLock(matchId)) {

                Set<WebSocketSession> matchSessions =
                        sessions.get(matchId);

                if (matchSessions == null) {
                    return;
                }

                for (WebSocketSession session : matchSessions) {

                    try {
                        if (session.isOpen() &&
                                Boolean.TRUE.equals(
                                        session.getAttributes().get("chatAuthenticated"))) {

                            session.sendMessage(message);
                        }
                    } catch (IOException exception) {
                        removeSession(matchId, session);
                        try {
                            session.close();
                        } catch (IOException ignored) {
                        }
                    }
                }
            }

        } catch (Exception exception) {
            throw new RuntimeException(
                    "Failed to broadcast chat message", exception
            );
        }
    }

    public void broadcastCommentary(String matchId, Commentary commentary) {

        synchronized (getMatchLock(matchId)) {

            ObjectNode message = objectMapper.createObjectNode();

            message.put("type", "commentary");
            message.put("id", commentary.getId());
            message.put("ballId", commentary.getBall().getId());
            message.put("content", commentary.getContent());
            message.put("createdAt", commentary.getCreatedAt().toString());

            TextMessage textMessage =
                    new TextMessage(message.toString());

            Set<WebSocketSession> matchSessions =
                    sessions.get(matchId);

            if (matchSessions == null) {
                return;
            }

            matchSessions.removeIf(session -> {
                try {
                    if (session.isOpen()) {
                        session.sendMessage(textMessage);
                        return false;
                    }
                    return true;
                } catch (IOException exception) {
                    return true;
                }
            });
        }
    }
}
