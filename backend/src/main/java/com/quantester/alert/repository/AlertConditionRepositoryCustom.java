package com.quantester.alert.repository;

import com.quantester.alert.domain.AlertCondition;

import java.util.List;

public interface AlertConditionRepositoryCustom {
    List<AlertCondition> search(String symbol, Boolean enabled);
}
