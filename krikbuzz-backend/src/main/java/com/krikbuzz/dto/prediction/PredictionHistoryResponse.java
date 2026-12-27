package com.krikbuzz.dto.prediction;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PredictionHistoryResponse {

    private Long id;
    private String matchName;
    private Integer innings;
    private Integer over;
    private String predictedBucket;
    private Integer actualRuns;
    private String result;
    private Integer points;
}