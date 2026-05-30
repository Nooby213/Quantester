package com.quantester.price.command;

import com.quantester.global.error.ApiException;
import com.quantester.price.api.PriceDtos;
import com.quantester.price.domain.DailyPrice;
import com.quantester.price.repository.DailyPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PriceCommandService {
    private final DailyPriceRepository repository;

    @Transactional
    public PriceDtos.Response create(PriceDtos.CreateRequest request) {
        repository.findBySymbolIgnoreCaseAndTradeDate(request.symbol(), request.tradeDate()).ifPresent(existing -> {
            throw new ApiException(HttpStatus.CONFLICT, "이미 등록된 가격 데이터입니다.");
        });
        DailyPrice price = DailyPrice.builder()
                .symbol(request.symbol())
                .tradeDate(request.tradeDate())
                .openPrice(request.openPrice())
                .highPrice(request.highPrice())
                .lowPrice(request.lowPrice())
                .closePrice(request.closePrice())
                .volume(request.volume())
                .build();
        return PriceDtos.Response.from(repository.save(price));
    }
}
