package com.krikbuzz.entity.innings;

import com.krikbuzz.entity.match.Match;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Table(
        name = "innings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_match_cycle_innings",
                        columnNames = {
                                "match_id",
                                "cycle_number",
                                "innings_number"
                        }
                )
        }
)
@Entity
@Setter
@Getter
public class Innings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @Column(nullable = false)
    private Integer inningsNumber;

    @Column(nullable = false)
    private String battingTeam;

    @Column(nullable = false)
    private Integer cycleNumber = 1;

    @Column(nullable = false)
    private String bowlingTeam;

    @Column(nullable = false)
    private Integer totalRuns = 0;

    @Column(nullable = false)
    private Integer wickets = 0;

    @Column(nullable = false)
    private Integer legalBalls = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InningsStatus status = InningsStatus.NOT_STARTED;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }

}
