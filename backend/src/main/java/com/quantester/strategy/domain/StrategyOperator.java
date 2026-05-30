package com.quantester.strategy.domain;

import java.math.BigDecimal;

public enum StrategyOperator {
    LT, GT;

    public boolean matches(BigDecimal left, BigDecimal right) {
        int compared = left.compareTo(right);
        return this == LT ? compared < 0 : compared > 0;
    }
}
