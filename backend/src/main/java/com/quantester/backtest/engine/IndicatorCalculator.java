package com.quantester.backtest.engine;

import com.quantester.price.domain.DailyPrice;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IndicatorCalculator {
    public Map<Integer, BigDecimal> rsi(List<DailyPrice> prices, int period) {
        Map<Integer, BigDecimal> values = new HashMap<>();
        for (int i = period; i < prices.size(); i++) {
            BigDecimal gain = BigDecimal.ZERO;
            BigDecimal loss = BigDecimal.ZERO;
            for (int j = i - period + 1; j <= i; j++) {
                BigDecimal diff = prices.get(j).getClosePrice().subtract(prices.get(j - 1).getClosePrice());
                if (diff.compareTo(BigDecimal.ZERO) > 0) {
                    gain = gain.add(diff);
                } else {
                    loss = loss.add(diff.abs());
                }
            }
            if (loss.compareTo(BigDecimal.ZERO) == 0) {
                values.put(i, BigDecimal.valueOf(100));
            } else {
                BigDecimal rs = gain.divide(loss, 8, RoundingMode.HALF_UP);
                BigDecimal rsi = BigDecimal.valueOf(100).subtract(BigDecimal.valueOf(100)
                        .divide(BigDecimal.ONE.add(rs), 8, RoundingMode.HALF_UP));
                values.put(i, rsi);
            }
        }
        return values;
    }

    public Map<Integer, BigDecimal> movingAverage(List<DailyPrice> prices, int period) {
        Map<Integer, BigDecimal> values = new HashMap<>();
        for (int i = period - 1; i < prices.size(); i++) {
            BigDecimal sum = BigDecimal.ZERO;
            for (int j = i - period + 1; j <= i; j++) {
                sum = sum.add(prices.get(j).getClosePrice());
            }
            values.put(i, sum.divide(BigDecimal.valueOf(period), 8, RoundingMode.HALF_UP));
        }
        return values;
    }
}
