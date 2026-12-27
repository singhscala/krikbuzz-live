package com.krikbuzz.service.impl;

import com.krikbuzz.dto.prediction.LeaderboardResponse;
import com.krikbuzz.entity.prediction.Prediction;
import com.krikbuzz.repository.PredictionRepository;
import com.krikbuzz.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final PredictionRepository predictionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<LeaderboardResponse> getLeaderboard(String matchId) {

        List<Prediction> predictions =
                predictionRepository.findAllByMatchId(matchId);

        Map<Long, List<Prediction>> grouped = predictions.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getUser().getId()
                ));

        return grouped.entrySet().stream()
                .map(entry -> {

                    List<Prediction> userPredictions = entry.getValue();

                    int totalPoints = userPredictions.stream()
                            .mapToInt(Prediction::getPoints)
                            .sum();

                    int correctPredictions = (int) userPredictions.stream()
                            .filter(p -> p.getResult() != null
                                    && p.getResult().name().equals("WON"))
                            .count();

                    Prediction first = userPredictions.get(0);

                    return new LeaderboardResponse(
                            entry.getKey(),
                            first.getUser().getName(),
                            totalPoints,
                            correctPredictions
                    );
                })
                .sorted(Comparator.comparingInt(
                        LeaderboardResponse::getTotalPoints
                ).reversed())
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaderboardResponse> getGlobalLeaderboard() {

        List<Prediction> predictions =
                predictionRepository.findAllPredictionsWithUsers();

        Map<Long, List<Prediction>> grouped = predictions.stream()
                .collect(Collectors.groupingBy(
                        p -> p.getUser().getId()
                ));

        return grouped.entrySet().stream()
                .map(entry -> {

                    List<Prediction> userPredictions = entry.getValue();

                    int totalPoints = userPredictions.stream()
                            .mapToInt(Prediction::getPoints)
                            .sum();

                    int correctPredictions = (int) userPredictions.stream()
                            .filter(p -> p.getResult() != null
                                    && p.getResult().name().equals("WON"))
                            .count();

                    Prediction first = userPredictions.get(0);

                    return new LeaderboardResponse(
                            entry.getKey(),
                            first.getUser().getName(),
                            totalPoints,
                            correctPredictions
                    );
                })
                .sorted(
                        Comparator.comparingInt(LeaderboardResponse::getTotalPoints)
                                .reversed()
                                .thenComparing(
                                        Comparator.comparingInt(
                                                LeaderboardResponse::getCorrectPredictions
                                        ).reversed()
                                )
                )
                .toList();
    }
}