package com.krikbuzz.service;

public interface PredictionScoringService {

    void scoreCompletedOver(
            String matchId,
            Long inningsId,
            Integer overNumber
    );
}
