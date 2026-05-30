package com.quantester.alert.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "alert_history")
@Entity
public class AlertHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "condition_id", nullable = false)
    private AlertCondition condition;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AlertSide side;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal closePrice;

    @Column(nullable = false)
    private Instant triggeredAt;

    @Builder
    public AlertHistory(AlertCondition condition, String symbol, AlertSide side, BigDecimal closePrice, Instant triggeredAt) {
        this.condition = condition;
        this.symbol = symbol;
        this.side = side;
        this.closePrice = closePrice;
        this.triggeredAt = triggeredAt;
    }
}
