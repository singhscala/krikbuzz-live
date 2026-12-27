
package com.krikbuzz.service.impl;

import com.krikbuzz.entity.ball.Ball;
import com.krikbuzz.entity.prediction.Prediction;
import com.krikbuzz.entity.prediction.PredictionBucket;
import com.krikbuzz.entity.prediction.PredictionResult;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.PredictionRepository;
import com.krikbuzz.service.PredictionScoringService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PredictionScoringServiceImpl
        implements PredictionScoringService {

    private final BallRepository ballRepository;
    private final PredictionRepository predictionRepository;

    @Override
    @Transactional
    public void scoreCompletedOver(
            String matchId,
            Long inningsId,
            Integer overNumber
    ) {
        List<Ball> balls = ballRepository.findBallsForOver(
                matchId, inningsId, overNumber
        );

        int actualRuns = balls.stream()
                .mapToInt(Ball::getTotalRuns)
                .sum();

        PredictionBucket actualBucket = getBucket(actualRuns);

        List<Prediction> predictions =
                predictionRepository.findPredictionsWithUsers(
                        inningsId, overNumber
                );

        System.out.println("PREDICTIONS FOUND: " + predictions.size());
        System.out.println("ACTUAL RUNS: " + actualRuns);
        for (Prediction prediction : predictions) {

            PredictionBucket predictedBucket = prediction.getBucket();

            int difference = Math.abs(
                    predictedBucket.ordinal() - actualBucket.ordinal()
            );

            prediction.setActualRuns(actualRuns);

            if (difference == 0) {
                prediction.setPoints(10);
                prediction.setResult(PredictionResult.WON);
            } else if (difference == 1) {
                prediction.setPoints(3);
                prediction.setResult(PredictionResult.CLOSE);
            } else {
                prediction.setPoints(0);
                prediction.setResult(PredictionResult.LOST);
            }
        }

        predictionRepository.saveAll(predictions);
    }

    private PredictionBucket getBucket(int runs) {
        if (runs <= 5) return PredictionBucket.ZERO_TO_FIVE;
        if (runs <= 10) return PredictionBucket.SIX_TO_TEN;
        return PredictionBucket.ELEVEN_PLUS;
    }
}
