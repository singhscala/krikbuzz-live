package com.krikbuzz.repository;

import com.krikbuzz.entity.ai.MatchSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MatchSequenceRepository extends JpaRepository<MatchSequence, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM MatchSequence s WHERE s.matchId = :matchId")
    Optional<MatchSequence> lockByMatchId(
            @Param("matchId") String matchId
    );
}
