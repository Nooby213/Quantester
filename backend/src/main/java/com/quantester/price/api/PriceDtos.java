package com.quantester.price.api;

import com.quantester.price.domain.DailyPrice;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PriceDtos {
    public record CreateRequest(
            @NotBlank String symbol,
            @NotNull LocalDate tradeDate,
            @NotNull BigDecimal openPrice,
            @NotNull BigDecimal highPrice,
            @NotNull BigDecimal lowPrice,
            @NotNull BigDecimal closePrice,
            @PositiveOrZero Long volume
    ) {
    }

    public record Response(Long id, String symbol, LocalDate tradeDate, BigDecimal openPrice,
                           BigDecimal highPrice, BigDecimal lowPrice, BigDecimal closePrice, Long volume) {
        public static Response from(DailyPrice price) {
            return new Response(price.getId(), price.getSymbol(), price.getTradeDate(), price.getOpenPrice(),
                    price.getHighPrice(), price.getLowPrice(), price.getClosePrice(), price.getVolume());
        }
    }
}
