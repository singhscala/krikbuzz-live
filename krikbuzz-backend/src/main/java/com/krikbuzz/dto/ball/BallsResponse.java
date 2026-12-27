package com.krikbuzz.dto.ball;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class BallsResponse {

    private List<BallResponse> balls;
}