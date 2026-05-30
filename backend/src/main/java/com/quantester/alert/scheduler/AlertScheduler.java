package com.quantester.alert.scheduler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantester.alert.domain.AlertCondition;
import com.quantester.alert.domain.AlertHistory;
import com.quantester.alert.repository.AlertConditionRepository;
import com.quantester.alert.repository.AlertHistoryRepository;
import com.quantester.backtest.engine.IndicatorCalculator;
import com.quantester.price.domain.DailyPrice;
import com.quantester.price.repository.DailyPriceRepository;
import com.quantester.strategy.api.StrategyConditionDto;
import com.quantester.strategy.domain.StrategyConditionType;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AlertScheduler {
    private final AlertConditionRepository conditionRepository;
    private final AlertHistoryRepository historyRepository;
    private final DailyPriceRepository priceRepository;
    private final ObjectMapper objectMapper;
    private final IndicatorCalculator indicators = new IndicatorCalculator();

    @Scheduled(cron = "0 5 9 * * *", zone = "Asia/Seoul")
    @Transactional
    public void checkDailyAlerts() {
        conditionRepository.search(null, true).forEach(this::check);
    }

    private void check(AlertCondition condition) {
        try {
            StrategyConditionDto dto = objectMapper.readValue(condition.getConditionJson(), StrategyConditionDto.class);
            List<DailyPrice> prices = priceRepository.search(condition.getSymbol(), LocalDate.now().minusDays(dto.period() * 3L), LocalDate.now());
            if (prices.size() < dto.period() + 1 || condition.getLastTriggeredAt() != null) {
                return;
            }
            int index = prices.size() - 1;
            BigDecimal close = prices.get(index).getClosePrice();
            BigDecimal indicator = dto.type() == StrategyConditionType.RSI
                    ? indicators.rsi(prices, dto.period()).get(index)
                    : indicators.movingAverage(prices, dto.period()).get(index);
            BigDecimal left = dto.type() == StrategyConditionType.MOVING_AVERAGE ? close : indicator;
            BigDecimal right = dto.type() == StrategyConditionType.MOVING_AVERAGE ? indicator : dto.threshold();
            if (indicator != null && dto.operator().matches(left, right)) {
                Instant now = Instant.now();
                historyRepository.save(AlertHistory.builder()
                        .condition(condition)
                        .symbol(condition.getSymbol())
                        .side(condition.getSide())
                        .closePrice(close)
                        .triggeredAt(now)
                        .build());
                condition.markTriggered(now);
            }
        } catch (JsonProcessingException ignored) {
        }
    }
}
