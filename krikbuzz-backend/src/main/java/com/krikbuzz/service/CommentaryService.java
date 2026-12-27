package com.krikbuzz.service;

import com.krikbuzz.dto.ball.BallResponse;

public interface CommentaryService {

    void generateCommentary(
            String matchId,
            BallResponse ball
    );
}