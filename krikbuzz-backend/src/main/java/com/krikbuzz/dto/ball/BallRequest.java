package com.krikbuzz.dto.ball;

import com.krikbuzz.entity.ball.ExtraType;
import com.krikbuzz.entity.ball.WicketType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BallRequest {

    @NotBlank(message = "Batter is required")
    @Size(max = 100)
    private String batter;

    @NotBlank(message = "Bowler is required")
    @Size(max = 100)
    private String bowler;

    @NotNull
    @Min(0)
    @Max(6)
    private Integer batterRuns;

    @NotNull
    @Min(0)
    private Integer extraRuns;

    @NotNull
    private ExtraType extraType;

    private boolean wicket;

    private WicketType wicketType;
}
