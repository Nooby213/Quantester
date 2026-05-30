package com.quantester.backtest.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "backtest_results")
@Entity
public class BacktestResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal initialCapital;

    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal feeRate;

    @Lob
    @Column(nullable = false, columnDefinition = "nvarchar(max)")
    private String buyConditionJson;

    @Lob
    @Column(nullable = false, columnDefinition = "nvarchar(max)")
    private String sellConditionJson;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal finalAsset;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal totalReturnRate;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal maxDrawdown;

    @Column(nullable = false)
    private int tradeCount;

    @Column(nullable = false, precision = 12, scale = 4)
    private BigDecimal winRate;

    @Lob
    @Column(nullable = false, columnDefinition = "nvarchar(max)")
    private String equityCurveJson;

    @Column(nullable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "result", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BacktestTrade> trades = new ArrayList<>();

    @Builder
    public BacktestResult(String symbol, LocalDate startDate, LocalDate endDate, BigDecimal initialCapital,
                          BigDecimal feeRate, String buyConditionJson, String sellConditionJson,
                          BigDecimal finalAsset, BigDecimal totalReturnRate, BigDecimal maxDrawdown,
                          int tradeCount, BigDecimal winRate, String equityCurveJson) {
        this.symbol = symbol.toUpperCase();
        this.startDate = startDate;
        this.endDate = endDate;
        this.initialCapital = initialCapital;
        this.feeRate = feeRate;
        this.buyConditionJson = buyConditionJson;
        this.sellConditionJson = sellConditionJson;
        this.finalAsset = finalAsset;
        this.totalReturnRate = totalReturnRate;
        this.maxDrawdown = maxDrawdown;
        this.tradeCount = tradeCount;
        this.winRate = winRate;
        this.equityCurveJson = equityCurveJson;
        this.createdAt = Instant.now();
    }

    public void addTrade(BacktestTrade trade) {
        trades.add(trade);
        trade.assignResult(this);
    }
}
