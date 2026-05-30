package com.quantester.backtest.engine;

import com.quantester.backtest.api.BacktestDtos;
import com.quantester.backtest.domain.BacktestTrade;
import com.quantester.global.common.MoneyUtils;
import com.quantester.price.domain.DailyPrice;
import com.quantester.strategy.api.StrategyConditionDto;
import com.quantester.strategy.domain.StrategyConditionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class BacktestEngine {
    private final IndicatorCalculator indicators = new IndicatorCalculator();

    public BacktestDtos.CalculationResult run(List<DailyPrice> prices, BacktestDtos.RunRequest request) {
        Map<Integer, BigDecimal> buyIndicators = indicatorValues(prices, request.buyCondition());
        Map<Integer, BigDecimal> sellIndicators = indicatorValues(prices, request.sellCondition());
        BigDecimal cash = request.initialCapital();
        BigDecimal quantity = BigDecimal.ZERO;
        BigDecimal entryAmount = BigDecimal.ZERO;
        BigDecimal peak = request.initialCapital();
        BigDecimal maxDrawdown = BigDecimal.ZERO;
        int wins = 0;
        int closedTrades = 0;
        List<BacktestDtos.EquityPoint> equity = new ArrayList<>();
        List<BacktestTrade> trades = new ArrayList<>();

        for (int i = 0; i < prices.size(); i++) {
            DailyPrice price = prices.get(i);
            BigDecimal close = price.getClosePrice();
            if (quantity.compareTo(BigDecimal.ZERO) == 0 && matches(request.buyCondition(), buyIndicators.get(i), close)) {
                BigDecimal fee = cash.multiply(request.feeRate());
                BigDecimal investable = cash.subtract(fee);
                quantity = investable.divide(close, 8, RoundingMode.DOWN);
                entryAmount = investable;
                cash = BigDecimal.ZERO;
                trades.add(BacktestTrade.builder().side("BUY").tradeDate(price.getTradeDate()).price(close).quantity(quantity).fee(fee).build());
            } else if (quantity.compareTo(BigDecimal.ZERO) > 0 && matches(request.sellCondition(), sellIndicators.get(i), close)) {
                BigDecimal gross = quantity.multiply(close);
                BigDecimal fee = gross.multiply(request.feeRate());
                cash = gross.subtract(fee);
                if (cash.compareTo(entryAmount) > 0) {
                    wins++;
                }
                closedTrades++;
                trades.add(BacktestTrade.builder().side("SELL").tradeDate(price.getTradeDate()).price(close).quantity(quantity).fee(fee).build());
                quantity = BigDecimal.ZERO;
                entryAmount = BigDecimal.ZERO;
            }
            BigDecimal asset = cash.add(quantity.multiply(close));
            if (asset.compareTo(peak) > 0) {
                peak = asset;
            }
            BigDecimal drawdown = MoneyUtils.percent(peak.subtract(asset), peak);
            if (drawdown.compareTo(maxDrawdown) > 0) {
                maxDrawdown = drawdown;
            }
            equity.add(new BacktestDtos.EquityPoint(price.getTradeDate(), MoneyUtils.scale(asset)));
        }

        BigDecimal finalAsset = equity.isEmpty() ? request.initialCapital() : equity.get(equity.size() - 1).asset();
        BigDecimal totalReturn = MoneyUtils.percent(finalAsset.subtract(request.initialCapital()), request.initialCapital());
        BigDecimal winRate = closedTrades == 0 ? BigDecimal.ZERO : BigDecimal.valueOf(wins)
                .divide(BigDecimal.valueOf(closedTrades), 8, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        return new BacktestDtos.CalculationResult(
                MoneyUtils.scale(finalAsset),
                MoneyUtils.scale(totalReturn),
                MoneyUtils.scale(maxDrawdown),
                trades.size(),
                MoneyUtils.scale(winRate),
                equity,
                trades
        );
    }

    private Map<Integer, BigDecimal> indicatorValues(List<DailyPrice> prices, StrategyConditionDto condition) {
        if (condition.type() == StrategyConditionType.RSI) {
            return indicators.rsi(prices, condition.period());
        }
        return indicators.movingAverage(prices, condition.period());
    }

    private boolean matches(StrategyConditionDto condition, BigDecimal indicator, BigDecimal close) {
        if (indicator == null) {
            return false;
        }
        BigDecimal left = condition.type() == StrategyConditionType.MOVING_AVERAGE ? close : indicator;
        BigDecimal right = condition.type() == StrategyConditionType.MOVING_AVERAGE ? indicator : condition.threshold();
        return condition.operator().matches(left, right);
    }
}
