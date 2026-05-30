package com.quantester.alert.command;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quantester.alert.api.AlertDtos;
import com.quantester.alert.domain.AlertCondition;
import com.quantester.alert.repository.AlertConditionRepository;
import com.quantester.global.error.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AlertCommandService {
    private final AlertConditionRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional
    public AlertDtos.ConditionResponse create(AlertDtos.CreateRequest request) {
        AlertCondition condition = AlertCondition.builder()
                .symbol(request.symbol())
                .side(request.side())
                .conditionJson(writeJson(request.condition()))
                .build();
        return AlertDtos.ConditionResponse.from(repository.save(condition));
    }

    @Transactional
    public void disable(Long id) {
        AlertCondition condition = repository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "알림 조건을 찾을 수 없습니다."));
        condition.disable();
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "알림 조건 JSON 변환에 실패했습니다.");
        }
    }
}
