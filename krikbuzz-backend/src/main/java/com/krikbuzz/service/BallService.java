package com.krikbuzz.service;

import com.krikbuzz.dto.ball.BallRequest;
import com.krikbuzz.dto.ball.BallResponse;

import java.util.List;

public interface BallService {

    BallResponse addBall(String matchId, BallRequest request);

    List<BallResponse> getBalls(String matchId, Long since);

}
