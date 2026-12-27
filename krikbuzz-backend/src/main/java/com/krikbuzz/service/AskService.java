package com.krikbuzz.service;

import com.krikbuzz.dto.ai.AskRequest;
import com.krikbuzz.dto.ai.AskResponse;

public interface AskService {

    AskResponse ask(String matchId, AskRequest request);
}