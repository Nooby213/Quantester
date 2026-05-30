package com.quantester.backtest.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "backtest_trades")
@Entity
public class BacktestTrade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "result_id", nullable = false)
    private BacktestResult result;

    @Column(nullable = false, length = 10)
    private String side;

    @Column(nullable = false)
    private LocalDate tradeDate;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal price;

    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal quantity;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal fee;

    @Builder
    public BacktestTrade(String side, LocalDate tradeDate, BigDecimal price, BigDecimal quantity, BigDecimal fee) {
        this.side = side;
        this.tradeDate = tradeDate;
        this.price = price;
        this.quantity = quantity;
        this.fee = fee;
    }

    void assignResult(BacktestResult result) {
        this.result = result;
    }
}
