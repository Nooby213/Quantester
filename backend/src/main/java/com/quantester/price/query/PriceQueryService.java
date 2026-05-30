package com.quantester.price.query;

import com.quantester.price.api.PriceDtos;
import com.quantester.price.domain.DailyPrice;
import com.quantester.price.repository.DailyPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PriceQueryService {
    private final DailyPriceRepository repository;

    @Transactional(readOnly = true)
    public List<PriceDtos.Response> search(String symbol, LocalDate from, LocalDate to) {
        return repository.search(symbol, from, to).stream().map(PriceDtos.Response::from).toList();
    }

    @Transactional(readOnly = true)
    public BigDecimal latestClose(String symbol) {
        return repository.findTop2BySymbolIgnoreCaseOrderByTradeDateDesc(symbol).stream()
                .max(Comparator.comparing(DailyPrice::getTradeDate))
                .map(DailyPrice::getClosePrice)
                .orElse(BigDecimal.ZERO);
    }
}
