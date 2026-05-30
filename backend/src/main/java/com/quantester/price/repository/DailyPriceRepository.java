package com.quantester.price.repository;

import com.quantester.price.domain.DailyPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyPriceRepository extends JpaRepository<DailyPrice, Long>, DailyPriceRepositoryCustom {
    Optional<DailyPrice> findBySymbolIgnoreCaseAndTradeDate(String symbol, LocalDate tradeDate);
    List<DailyPrice> findTop2BySymbolIgnoreCaseOrderByTradeDateDesc(String symbol);
}
