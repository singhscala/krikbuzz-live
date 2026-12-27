package com.krikbuzz.service.impl;

import com.krikbuzz.dto.chat.ChatRequest;
import com.krikbuzz.dto.chat.ChatResponse;
import com.krikbuzz.entity.chat.ChatMessage;
import com.krikbuzz.entity.match.Match;
import com.krikbuzz.entity.user.User;
import com.krikbuzz.repository.ChatMessageRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.UserRepository;
import com.krikbuzz.service.ChatRateLimiter;
import com.krikbuzz.service.ChatService;
import com.krikbuzz.service.ModerationService;
import com.krikbuzz.websocket.MatchWebSocketBroadcaster;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final ModerationService moderationService;
    private final ChatRateLimiter chatRateLimiter;
    private final MatchWebSocketBroadcaster matchWebSocketBroadcaster;

    @Override
    @Transactional
    public ChatResponse sendMessage(
            String matchId,
            ChatRequest request,
            String email
    ) {

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"
                ));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        // 1. AI moderation
        if (!moderationService.isAllowed(request.getText())) {
            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Message violates chat moderation rules"
            );
        }

        System.out.println("CHAT SERVICE REACHED");

        boolean allowed = chatRateLimiter.allowMessage(user.getId());

        System.out.println("RATE LIMIT RESULT: " + allowed);

        if (!allowed) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "You can send only 5 messages in 10 seconds"
            );
        }

        // 3. Save message
        ChatMessage message = new ChatMessage();
        message.setMatch(match);
        message.setUser(user);
        message.setMessage(request.getText());
        message.setModerated(true);

        ChatMessage saved = chatMessageRepository.save(message);

        // 4. Create response
        ChatResponse response = new ChatResponse(
                saved.getId(),
                user.getId(),
                user.getName(),
                saved.getMessage(),
                saved.getCreatedAt()
        );

        // 5. Broadcast after database commit
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        matchWebSocketBroadcaster.broadcastChat(
                                matchId,
                                response
                        );
                    }
                }
        );

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChatResponse> getChatHistory(String matchId) {

        matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"
                ));

        return chatMessageRepository.findChatHistory(matchId)
                .stream()
                .map(message -> new ChatResponse(
                        message.getId(),
                        message.getUser().getId(),
                        message.getUser().getName(),
                        message.getMessage(),
                        message.getCreatedAt()
                ))
                .toList();
    }
}