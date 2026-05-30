package com.quantester.alert.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "alert_conditions")
@Entity
public class AlertCondition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AlertSide side;

    @Lob
    @Column(nullable = false, columnDefinition = "nvarchar(max)")
    private String conditionJson;

    @Column(nullable = false)
    private boolean enabled;

    private Instant lastTriggeredAt;

    @Column(nullable = false)
    private Instant createdAt;

    @Builder
    public AlertCondition(String symbol, AlertSide side, String conditionJson) {
        this.symbol = symbol.toUpperCase();
        this.side = side;
        this.conditionJson = conditionJson;
        this.enabled = true;
        this.createdAt = Instant.now();
    }

    public void markTriggered(Instant triggeredAt) {
        this.lastTriggeredAt = triggeredAt;
    }

    public void disable() {
        this.enabled = false;
    }
}
