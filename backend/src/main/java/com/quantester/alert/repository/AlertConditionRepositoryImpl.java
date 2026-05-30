package com.quantester.alert.repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.quantester.alert.domain.AlertCondition;
import com.quantester.alert.domain.QAlertCondition;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class AlertConditionRepositoryImpl implements AlertConditionRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public List<AlertCondition> search(String symbol, Boolean enabled) {
        QAlertCondition condition = QAlertCondition.alertCondition;
        BooleanBuilder where = new BooleanBuilder();
        if (symbol != null && !symbol.isBlank()) {
            where.and(condition.symbol.equalsIgnoreCase(symbol));
        }
        if (enabled != null) {
            where.and(condition.enabled.eq(enabled));
        }
        return queryFactory.selectFrom(condition).where(where).orderBy(condition.createdAt.desc()).fetch();
    }
}
