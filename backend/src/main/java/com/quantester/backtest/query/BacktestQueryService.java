package com.quantester.backtest.query;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantester.backtest.api.BacktestDtos;
import com.quantester.backtest.domain.BacktestResult;
import com.quantester.backtest.repository.BacktestResultRepository;
import com.quantester.global.error.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BacktestQueryService {
    private final BacktestResultRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<BacktestDtos.SummaryResponse> search(String symbol, int limit) {
        return repository.search(symbol, limit).stream().map(BacktestDtos.SummaryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BacktestDtos.Response get(Long id) {
        BacktestResult result = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "백테스트 결과를 찾을 수 없습니다."));
        return BacktestDtos.Response.from(result, readEquity(result.getEquityCurveJson()));
    }

    private List<BacktestDtos.EquityPoint> readEquity(String json) {
        try {
            return objectMapper.readValue(json, new TypeReference<>() {
            });
        } catch (JsonProcessingException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "자산 곡선 데이터를 읽을 수 없습니다.");
        }
    }
}
