package com.quantester.price.repository;

import com.quantester.price.domain.DailyPrice;

import java.time.LocalDate;
import java.util.List;

public interface DailyPriceRepositoryCustom {
    List<DailyPrice> search(String symbol, LocalDate from, LocalDate to);
}
