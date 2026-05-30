package com.quantester.alert.api;

import com.quantester.alert.domain.AlertCondition;
import com.quantester.alert.domain.AlertHistory;
import com.quantester.alert.domain.AlertSide;
import com.quantester.strategy.api.StrategyConditionDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;

public class AlertDtos {
    public record CreateRequest(@NotBlank String symbol, @NotNull AlertSide side, @Valid @NotNull StrategyConditionDto condition) {
    }

    public record ConditionResponse(Long id, String symbol, AlertSide side, String conditionJson,
                                    boolean enabled, Instant lastTriggeredAt, Instant createdAt) {
        public static ConditionResponse from(AlertCondition condition) {
            return new ConditionResponse(condition.getId(), condition.getSymbol(), condition.getSide(),
                    condition.getConditionJson(), condition.isEnabled(), condition.getLastTriggeredAt(),
                    condition.getCreatedAt());
        }
    }

    public record HistoryResponse(Long id, Long conditionId, String symbol, AlertSide side,
                                  BigDecimal closePrice, Instant triggeredAt) {
        public static HistoryResponse from(AlertHistory history) {
            return new HistoryResponse(history.getId(), history.getCondition().getId(), history.getSymbol(),
                    history.getSide(), history.getClosePrice(), history.getTriggeredAt());
        }
    }
}
