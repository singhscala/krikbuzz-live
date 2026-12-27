package com.krikbuzz.repository;

import com.krikbuzz.entity.chat.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByMatchIdOrderByCreatedAtAsc(String matchId);

    @Query("""
    SELECT c FROM ChatMessage c
    JOIN FETCH c.user
    WHERE c.match.id = :matchId
    ORDER BY c.createdAt ASC
""")
    List<ChatMessage> findChatHistory(@Param("matchId") String matchId);
}
