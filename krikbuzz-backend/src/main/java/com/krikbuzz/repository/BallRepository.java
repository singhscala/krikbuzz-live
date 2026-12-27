package com.krikbuzz.repository;

import com.krikbuzz.entity.ball.Ball;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BallRepository extends JpaRepository<Ball, Long> {

    List<Ball> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
            String matchId, Long seq
    );

    @Query("""
    SELECT b FROM Ball b
    WHERE b.matchId = :matchId
    AND b.innings.id = :inningsId
    AND b.overNumber = :overNumber
    ORDER BY b.seq ASC
""")
    List<Ball> findBallsForOver(
            @Param("matchId") String matchId,
            @Param("inningsId") Long inningsId,
            @Param("overNumber") Integer overNumber
    );

    Optional<Ball> findByMatchIdAndSeq(String matchId, Long seq);

    List<Ball> findByMatchIdOrderBySeqAsc(String matchId);
}
