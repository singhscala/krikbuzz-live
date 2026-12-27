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

                    return matchRepository.save(newMatch);
                });

        if (inningsRepository.findByMatchIdAndInningsNumber(
                "demo", 1).isEmpty()) {

            Innings innings = new Innings();
            innings.setMatch(match);
            innings.setInningsNumber(1);
            innings.setBattingTeam(match.getTeam1());
            innings.setBowlingTeam(match.getTeam2());
            innings.setTotalRuns(0);
            innings.setWickets(0);
            innings.setLegalBalls(0);
            innings.setStatus(InningsStatus.IN_PROGRESS);

            inningsRepository.save(innings);
        }

        if (!matchSequenceRepository.existsById("demo")) {

            MatchSequence sequence = new MatchSequence();
            sequence.setMatchId("demo");
            sequence.setLastSequence(0L);

            matchSequenceRepository.save(sequence);
        }
    }
}
