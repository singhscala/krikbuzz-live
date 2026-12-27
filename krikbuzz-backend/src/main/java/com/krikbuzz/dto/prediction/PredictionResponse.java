package com.krikbuzz.dto.prediction;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PredictionResponse {

    private Long id;
    private Integer innings;
    private Integer over;
    private String bucket;
    private Integer points;
}
