package com.krikbuzz.repository;

import com.krikbuzz.entity.ai.Commentary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommentaryRepository extends JpaRepository<Commentary, Long> {
    Optional<Commentary> findByBallId(Long ballId);

    List<Commentary> findByMatchIdOrderByCreatedAtDesc(String matchId);
}
