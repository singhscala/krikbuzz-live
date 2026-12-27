package com.krikbuzz.repository;

import com.krikbuzz.entity.prediction.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {
    Optional<Prediction> findByUserIdAndInningsIdAndOverNumber(Long userId, Long inningsId, Integer overNumber);

    List<Prediction> findByUserId(Long userId);

    @Query("""
    SELECT p FROM Prediction p
    JOIN FETCH p.user
    WHERE p.innings.id = :inningsId
    AND p.overNumber = :overNumber
""")
    List<Prediction> findPredictionsWithUsers(
            @Param("inningsId") Long inningsId,
            @Param("overNumber") Integer overNumber
    );

    @Query("""
    SELECT p FROM Prediction p
    JOIN FETCH p.innings i
    JOIN FETCH i.match m
    WHERE p.user.id = :userId
    ORDER BY p.createdAt DESC
""")
    List<Prediction> findPredictionHistory(
            @Param("userId") Long userId
    );

    @Query("""
    SELECT p
    FROM Prediction p
    JOIN FETCH p.user
    WHERE p.innings.match.id = :matchId
""")
    List<Prediction> findAllByMatchId(
            @Param("matchId") String matchId
    );

    @Query("""
    SELECT p
    FROM Prediction p
    JOIN FETCH p.user
""")
    List<Prediction> findAllPredictionsWithUsers();
}
