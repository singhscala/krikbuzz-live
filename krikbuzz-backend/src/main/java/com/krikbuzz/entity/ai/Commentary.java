package com.krikbuzz.entity.ai;

import com.krikbuzz.entity.ball.Ball;
import com.krikbuzz.entity.match.Match;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "commentaries",
        uniqueConstraints = {@UniqueConstraint(
                        name = "uk_ball_commentary", columnNames = {"ball_id"})})
@Getter
@Setter
public class Commentary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ball_id", nullable = false)
    private Ball ball;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private Match match;

    @Column(nullable = false, length = 500)
    private String content;

    private LocalDateTime createdAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
