package com.krikbuzz.service.impl;

import com.krikbuzz.dto.prediction.PredictionHistoryResponse;
import com.krikbuzz.dto.prediction.PredictionRequest;
import com.krikbuzz.dto.prediction.PredictionResponse;
import com.krikbuzz.entity.innings.Innings;
import com.krikbuzz.entity.innings.InningsStatus;
import com.krikbuzz.entity.match.Match;
import com.krikbuzz.entity.prediction.Prediction;
import com.krikbuzz.entity.prediction.PredictionBucket;
import com.krikbuzz.entity.user.User;
import com.krikbuzz.repository.InningsRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.PredictionRepository;
import com.krikbuzz.repository.UserRepository;
import com.krikbuzz.service.PredictionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PredictionServiceImpl implements PredictionService {

    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final InningsRepository inningsRepository;
    private final PredictionRepository predictionRepository;

    @Override
    @Transactional
    public PredictionResponse submitPrediction(
            String matchId,
            PredictionRequest request,
            String email
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Match not found"
                ));

        if (!request.getInnings().equals(match.getCurrentInnings())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid innings"
            );
        }

        Integer cycle = match.getCurrentCycle() == null
                ? 1 : match.getCurrentCycle();

        Innings innings = inningsRepository
                .findByMatchIdAndCycleNumberAndInningsNumber(
                        matchId,
                        cycle,
                        request.getInnings()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Innings not found"
                ));

        if (innings.getStatus() != InningsStatus.IN_PROGRESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Innings is not active"
            );
        }

        int legalBalls = innings.getLegalBalls();

        int currentOver = legalBalls / 6 + 1;
        boolean currentOverStarted = legalBalls % 6 != 0;

        if (request.getOver() < currentOver ||
                (request.getOver() == currentOver && currentOverStarted)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "This over has already started"
            );
        }

        boolean alreadyPredicted =
                predictionRepository
                        .findByUserIdAndInningsIdAndOverNumber(
                                user.getId(),
                                innings.getId(),
                                request.getOver()
                        )
                        .isPresent();

        if (alreadyPredicted) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Prediction already submitted for this over"
            );
        }

        PredictionBucket bucket = switch (request.getBucket()) {
            case "0-5" -> PredictionBucket.ZERO_TO_FIVE;
            case "6-10" -> PredictionBucket.SIX_TO_TEN;
            case "11+" -> PredictionBucket.ELEVEN_PLUS;
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid prediction bucket"
            );
        };

        Prediction prediction = new Prediction();
        prediction.setUser(user);
        prediction.setInnings(innings);
        prediction.setOverNumber(request.getOver());
        prediction.setBucket(bucket);
        prediction.setPoints(0);

        prediction = predictionRepository.save(prediction);

        return new PredictionResponse(
                prediction.getId(),
                request.getInnings(),
                request.getOver(),
                request.getBucket(),
                prediction.getPoints()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PredictionHistoryResponse> getMyPredictions(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"
                ));

        return predictionRepository.findPredictionHistory(user.getId())
                .stream()
                .map(prediction -> new PredictionHistoryResponse(
                        prediction.getId(),
                        prediction.getInnings().getMatch().getName(),
                        prediction.getInnings().getInningsNumber(),
                        prediction.getOverNumber(),
                        prediction.getBucket().name(),
                        prediction.getActualRuns(),
                        prediction.getResult() == null
                                ? "PENDING"
                                : prediction.getResult().name(),
                        prediction.getPoints()
                ))
                .toList();
    }
}
