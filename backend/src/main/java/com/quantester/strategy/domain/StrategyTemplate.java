package com.quantester.strategy.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "strategy_templates")
@Entity
public class StrategyTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Lob
    @Column(name = "buy_condition_json", nullable = false, columnDefinition = "nvarchar(max)")
    private String buyConditionJson;

    @Lob
    @Column(name = "sell_condition_json", nullable = false, columnDefinition = "nvarchar(max)")
    private String sellConditionJson;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();
}
