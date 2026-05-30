package com.quantester.backtest.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantester.backtest.api.BacktestDtos;
import com.quantester.backtest.domain.BacktestResult;
import com.quantester.backtest.engine.BacktestEngine;
import com.quantester.backtest.repository.BacktestResultRepository;
import com.quantester.global.error.ApiException;
import com.quantester.price.domain.DailyPrice;
import com.quantester.price.repository.DailyPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BacktestCommandService {
    private final DailyPriceRepository priceRepository;
    private final BacktestResultRepository resultRepository;
    private final BacktestEngine engine;
    private final ObjectMapper objectMapper;

    @Transactional
    public BacktestDtos.Response run(BacktestDtos.RunRequest request) {
        List<DailyPrice> prices = priceRepository.search(request.symbol(), request.startDate(), request.endDate());
        if (prices.size() < Math.max(request.buyCondition().period(), request.sellCondition().period()) + 1) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "백테스트에 필요한 가격 데이터가 부족합니다.");
        }
        BacktestDtos.CalculationResult calculated = engine.run(prices, request);
        BacktestResult result = BacktestResult.builder()
                .symbol(request.symbol())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .initialCapital(request.initialCapital())
                .feeRate(request.feeRate())
                .buyConditionJson(writeJson(request.buyCondition()))
                .sellConditionJson(writeJson(request.sellCondition()))
                .finalAsset(calculated.finalAsset())
                .totalReturnRate(calculated.totalReturnRate())
                .maxDrawdown(calculated.maxDrawdown())
                .tradeCount(calculated.tradeCount())
                .winRate(calculated.winRate())
                .equityCurveJson(writeJson(calculated.equityCurve()))
                .build();
        calculated.trades().forEach(result::addTrade);
        BacktestResult saved = resultRepository.save(result);
        return BacktestDtos.Response.from(saved, calculated.equityCurve());
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "JSON 변환에 실패했습니다.");
        }
    }
}
