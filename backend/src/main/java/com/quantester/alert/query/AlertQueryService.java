package com.quantester.alert.query;

import com.quantester.alert.api.AlertDtos;
import com.quantester.alert.repository.AlertConditionRepository;
import com.quantester.alert.repository.AlertHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertQueryService {
    private final AlertConditionRepository conditionRepository;
    private final AlertHistoryRepository historyRepository;

    @Transactional(readOnly = true)
    public List<AlertDtos.ConditionResponse> conditions(String symbol, Boolean enabled) {
        return conditionRepository.search(symbol, enabled).stream().map(AlertDtos.ConditionResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<AlertDtos.HistoryResponse> histories() {
        return historyRepository.findTop20ByOrderByTriggeredAtDesc().stream().map(AlertDtos.HistoryResponse::from).toList();
    }
}
