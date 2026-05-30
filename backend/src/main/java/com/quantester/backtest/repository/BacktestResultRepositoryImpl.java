package com.quantester.backtest.repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.quantester.backtest.domain.BacktestResult;
import com.quantester.backtest.domain.QBacktestResult;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class BacktestResultRepositoryImpl implements BacktestResultRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public List<BacktestResult> search(String symbol, int limit) {
        QBacktestResult result = QBacktestResult.backtestResult;
        BooleanBuilder where = new BooleanBuilder();
        if (symbol != null && !symbol.isBlank()) {
            where.and(result.symbol.equalsIgnoreCase(symbol));
        }
        return queryFactory.selectFrom(result)
                .where(where)
                .orderBy(result.createdAt.desc())
                .limit(limit <= 0 ? 20 : limit)
                .fetch();
    }
}
