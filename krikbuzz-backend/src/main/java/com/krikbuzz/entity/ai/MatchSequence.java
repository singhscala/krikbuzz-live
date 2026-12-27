package com.krikbuzz.entity.ai;

import com.krikbuzz.entity.match.Match;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "match_sequences")
@Setter
@Getter
public class MatchSequence {

    @Id
    @Column(name = "match_id", length = 50)
    private String matchId;

    @Column(nullable = false)
    private Long lastSequence = 0L;

    @Version
    private Long version;
}
