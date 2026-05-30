package com.quantester.price.repository;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.quantester.price.domain.DailyPrice;
import com.quantester.price.domain.QDailyPrice;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
public class DailyPriceRepositoryImpl implements DailyPriceRepositoryCustom {
    private final JPAQueryFactory queryFactory;

    @Override
    public List<DailyPrice> search(String symbol, LocalDate from, LocalDate to) {
        QDailyPrice price = QDailyPrice.dailyPrice;
        BooleanBuilder where = new BooleanBuilder();
        if (symbol != null && !symbol.isBlank()) {
            where.and(price.symbol.equalsIgnoreCase(symbol));
        }
        if (from != null) {
            where.and(price.tradeDate.goe(from));
        }
        if (to != null) {
            where.and(price.tradeDate.loe(to));
        }
        return queryFactory.selectFrom(price).where(where).orderBy(price.tradeDate.asc()).fetch();
    }
}
