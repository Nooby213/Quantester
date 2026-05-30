package com.quantester.backtest.api;

import com.quantester.backtest.domain.BacktestResult;
import com.quantester.backtest.domain.BacktestTrade;
import com.quantester.strategy.api.StrategyConditionDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class BacktestDtos {
    public record RunRequest(
            @NotBlank String symbol,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate,
            @Positive BigDecimal initialCapital,
            @PositiveOrZero BigDecimal feeRate,
            @Valid @NotNull StrategyConditionDto buyCondition,
            @Valid @NotNull StrategyConditionDto sellCondition
    ) {
    }

    public record EquityPoint(LocalDate date, BigDecimal asset) {
    }

    public record TradeResponse(Long id, String side, LocalDate tradeDate, BigDecimal price, BigDecimal quantity, BigDecimal fee) {
        public static TradeResponse from(BacktestTrade trade) {
            return new TradeResponse(trade.getId(), trade.getSide(), trade.getTradeDate(), trade.getPrice(), trade.getQuantity(), trade.getFee());
        }
    }

    public record Response(Long id, String symbol, LocalDate startDate, LocalDate endDate, BigDecimal initialCapital,
                           BigDecimal finalAsset, BigDecimal totalReturnRate, BigDecimal maxDrawdown,
                           int tradeCount, BigDecimal winRate, List<EquityPoint> equityCurve,
                           List<TradeResponse> trades, Instant createdAt) {
        public static Response from(BacktestResult result, List<EquityPoint> equityCurve) {
            return new Response(result.getId(), result.getSymbol(), result.getStartDate(), result.getEndDate(),
                    result.getInitialCapital(), result.getFinalAsset(), result.getTotalReturnRate(),
                    result.getMaxDrawdown(), result.getTradeCount(), result.getWinRate(), equityCurve,
                    result.getTrades().stream().map(TradeResponse::from).toList(), result.getCreatedAt());
        }
    }

    public record SummaryResponse(Long id, String symbol, BigDecimal totalReturnRate, BigDecimal finalAsset,
                                  BigDecimal maxDrawdown, int tradeCount, BigDecimal winRate, Instant createdAt) {
        public static SummaryResponse from(BacktestResult result) {
            return new SummaryResponse(result.getId(), result.getSymbol(), result.getTotalReturnRate(),
                    result.getFinalAsset(), result.getMaxDrawdown(), result.getTradeCount(), result.getWinRate(),
                    result.getCreatedAt());
        }
    }

    public record CalculationResult(BigDecimal finalAsset, BigDecimal totalReturnRate, BigDecimal maxDrawdown,
                                    int tradeCount, BigDecimal winRate, List<EquityPoint> equityCurve,
                                    List<BacktestTrade> trades) {
    }
}
