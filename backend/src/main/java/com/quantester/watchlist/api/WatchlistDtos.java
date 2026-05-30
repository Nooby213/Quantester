package com.quantester.watchlist.api;

import com.quantester.watchlist.domain.WatchlistItem;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public class WatchlistDtos {
    public record CreateRequest(@NotBlank String symbol, @NotBlank String name, @NotBlank String market) {
    }

    public record Response(Long id, String symbol, String name, String market, Instant createdAt) {
        public static Response from(WatchlistItem item) {
            return new Response(item.getId(), item.getSymbol(), item.getName(), item.getMarket(), item.getCreatedAt());
        }
    }
}
