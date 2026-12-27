package com.krikbuzz.service;

import com.krikbuzz.dto.prediction.PredictionHistoryResponse;
import com.krikbuzz.dto.prediction.PredictionRequest;
import com.krikbuzz.dto.prediction.PredictionResponse;

import java.util.List;

public interface PredictionService {

    PredictionResponse submitPrediction(String matchId, PredictionRequest request, String email);

    List<PredictionHistoryResponse> getMyPredictions(String email);
}
