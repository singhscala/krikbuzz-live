package com.krikbuzz.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AskResponse {

    private String question;
    private String answer;
}