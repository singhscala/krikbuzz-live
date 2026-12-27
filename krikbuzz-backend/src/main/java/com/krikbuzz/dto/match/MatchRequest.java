package com.krikbuzz.dto.match;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MatchRequest {

    @NotBlank(message = "Match name is required")
    @Size(max = 100, message = "Match name cannot exceed 100 characters")
    private String name;

    @NotBlank(message = "Team 1 is required")
    @Size(max = 50, message = "Team 1 cannot exceed 50 characters")
    private String team1;

    @NotBlank(message = "Team 2 is required")
    @Size(max = 50, message = "Team 2 cannot exceed 50 characters")
    private String team2;
}
