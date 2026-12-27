package com.krikbuzz.entity.prediction;

import com.krikbuzz.entity.innings.Innings;
import com.krikbuzz.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "predictions",
        uniqueConstraints = {@UniqueConstraint(name = "uk_user_innings_over",
                        columnNames = {"user_id", "innings_id", "over_number"})})
@Getter
@Setter
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "innings_id", nullable = false)
    private Innings innings;

    @Column(name = "over_number", nullable = false)
    private Integer overNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PredictionBucket bucket;

    @Enumerated(EnumType.STRING)
    @Column(name = "result")
    private PredictionResult result;

    @Column(name = "actual_runs")
    private Integer actualRuns;

    @Column(nullable = false)
    private Integer points = 0;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}