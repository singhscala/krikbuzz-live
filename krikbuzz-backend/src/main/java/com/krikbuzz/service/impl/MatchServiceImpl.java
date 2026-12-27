package com.krikbuzz.service.impl;

import com.krikbuzz.dto.match.MatchRequest;
import com.krikbuzz.dto.match.MatchResponse;
import com.krikbuzz.entity.match.Match;
import com.krikbuzz.entity.match.MatchStatus;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.service.MatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;

    public List<MatchResponse> getAllMatches() {
        return matchRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public MatchResponse createMatch(MatchRequest request) {

        if (request.getTeam1().equalsIgnoreCase(request.getTeam2())) {
            throw new IllegalArgumentException(
                    "Both teams cannot be the same"
            );
        }

        Match match = new Match();

        match.setId(java.util.UUID.randomUUID().toString());
        match.setName(request.getName().trim());
        match.setTeam1(request.getTeam1().trim());
        match.setTeam2(request.getTeam2().trim());
        match.setStatus(MatchStatus.UPCOMING);
        match.setCurrentInnings(0);

        Match savedMatch = matchRepository.save(match);

        return mapToResponse(savedMatch);
    }

    private MatchResponse mapToResponse(Match match) {
        return new MatchResponse(
                match.getId(),
                match.getName(),
                match.getTeam1(),
                match.getTeam2(),
                match.getStatus().name(),
                match.getCurrentInnings()
        );
    }
}
