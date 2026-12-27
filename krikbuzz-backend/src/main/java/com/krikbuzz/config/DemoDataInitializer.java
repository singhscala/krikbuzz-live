
package com.krikbuzz.config;

import com.krikbuzz.entity.ai.MatchSequence;
import com.krikbuzz.entity.match.Match;
import com.krikbuzz.entity.match.MatchStatus;
import com.krikbuzz.entity.innings.Innings;
import com.krikbuzz.entity.innings.InningsStatus;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.InningsRepository;
import com.krikbuzz.repository.MatchSequenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final MatchSequenceRepository matchSequenceRepository;

    @Override
    @Transactional
    public void run(String... args) {

        Match match = matchRepository.findById("demo")
                .orElseGet(() -> {
                    Match newMatch = new Match();
                    newMatch.setId("demo");
                    newMatch.setName("India vs Australia");
                    newMatch.setTeam1("India");
                    newMatch.setTeam2("Australia");
                    newMatch.setStatus(MatchStatus.LIVE);
                    newMatch.setCurrentInnings(1);
                    newMatch.setCurrentCycle(1);
                    return matchRepository.save(newMatch);
                });

        if (match.getCurrentCycle() == null) {
            match.setCurrentCycle(1);
        }

        if (match.getCurrentInnings() == null) {
            match.setCurrentInnings(1);
        }

        // If the demo completed before restart, begin a fresh cycle.
        if (match.getStatus() == MatchStatus.COMPLETED) {
            match.setCurrentCycle(match.getCurrentCycle() + 1);
            match.setCurrentInnings(1);
            match.setStatus(MatchStatus.LIVE);
        }

        Integer cycle = match.getCurrentCycle();

        if (inningsRepository.findByMatchIdAndCycleNumberAndInningsNumber(
                "demo", cycle, 1).isEmpty()) {

            createInnings(match, cycle, 1,
                    match.getTeam1(), match.getTeam2(),
                    InningsStatus.IN_PROGRESS);
        }

        if (inningsRepository.findByMatchIdAndCycleNumberAndInningsNumber(
                "demo", cycle, 2).isEmpty()) {

            createInnings(match, cycle, 2,
                    match.getTeam2(), match.getTeam1(),
                    InningsStatus.NOT_STARTED);
        }

        matchRepository.save(match);

        if (!matchSequenceRepository.existsById("demo")) {
            MatchSequence sequence = new MatchSequence();
            sequence.setMatchId("demo");
            sequence.setLastSequence(0L);
            matchSequenceRepository.save(sequence);
        }
    }

    private void createInnings(
            Match match,
            Integer cycle,
            Integer number,
            String battingTeam,
            String bowlingTeam,
            InningsStatus status) {

        Innings innings = new Innings();
        innings.setMatch(match);
        innings.setCycleNumber(cycle);
        innings.setInningsNumber(number);
        innings.setBattingTeam(battingTeam);
        innings.setBowlingTeam(bowlingTeam);
        innings.setTotalRuns(0);
        innings.setWickets(0);
        innings.setLegalBalls(0);
        innings.setStatus(status);

        inningsRepository.save(innings);
    }
}
