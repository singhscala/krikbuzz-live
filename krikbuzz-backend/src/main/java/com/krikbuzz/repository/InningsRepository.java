package com.krikbuzz.repository;

import com.krikbuzz.entity.innings.Innings;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InningsRepository extends JpaRepository<Innings,Long> {

    Optional<Innings> findByMatchIdAndInningsNumber(String matchId, Integer inningsNumber);

    List<Innings> findByMatchIdOrderByInningsNumberAsc(String matchId);

    Optional<Innings> findByMatchIdAndCycleNumberAndInningsNumber(
            String matchId,
            Integer cycleNumber,
            Integer inningsNumber
    );

    List<Innings> findByMatchIdAndCycleNumberOrderByInningsNumberAsc(
            String matchId,
            Integer cycleNumber
    );
}
