package com.quantester.strategy.api;

import com.quantester.strategy.domain.StrategyConditionType;
import com.quantester.strategy.domain.StrategyOperator;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record StrategyConditionDto(
        @NotNull StrategyConditionType type,
        @NotNull StrategyOperator operator,
        @Positive int period,
        @NotNull BigDecimal threshold
) {
}
