package com.krikbuzz.repository;

import com.krikbuzz.entity.innings.Innings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InningsRepository extends JpaRepository<Innings,Long> {
    List<Innings> findByMatchId(String matchId);

    Optional<Innings> findByMatchIdAndInningsNumber(String matchId, Integer inningsNumber);

    List<Innings> findByMatchIdOrderByInningsNumberAsc(String matchId);
}
