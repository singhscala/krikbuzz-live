package com.krikbuzz.entity.ball;

import com.krikbuzz.entity.innings.Innings;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "balls",
        uniqueConstraints = {@UniqueConstraint(
                        name = "uk_match_ball_seq",
                        columnNames = {"match_id", "seq"})})
public class Ball {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "match_id", nullable = false)
    private String matchId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "innings_id", nullable = false)
    private Innings innings;

    @Column(nullable = false)
    private Long seq;

    @Column(nullable = false)
    private Integer overNumber;

    @Column(nullable = false)
    private Integer ballNumber;

    @Column(nullable = false)
    private String batter;

    @Column(nullable = false)
    private String bowler;

    @Column(nullable = false)
    private Integer batterRuns = 0;

    @Column(nullable = false)
    private Integer extraRuns = 0;

    @Column(nullable = false)
    private Integer totalRuns = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExtraType extraType = ExtraType.NONE;

    @Column(nullable = false)
    private boolean legal = true;

    @Column(nullable = false)
    private boolean wicket = false;

    @Enumerated(EnumType.STRING)
    private WicketType wicketType;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
