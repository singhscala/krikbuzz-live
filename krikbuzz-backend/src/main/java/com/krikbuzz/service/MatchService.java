package com.krikbuzz.service;

import com.krikbuzz.dto.match.MatchRequest;
import com.krikbuzz.dto.match.MatchResponse;

import java.util.List;

public interface MatchService {

    public List<MatchResponse> getAllMatches();
    public MatchResponse createMatch(MatchRequest request);
}
