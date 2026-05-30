package com.quantester.watchlist.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "watchlist_items", uniqueConstraints = @UniqueConstraint(name = "uk_watchlist_symbol", columnNames = "symbol"))
@Entity
public class WatchlistItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 40)
    private String market;

    @Column(nullable = false)
    private Instant createdAt;

    @Builder
    public WatchlistItem(String symbol, String name, String market) {
        this.symbol = symbol.toUpperCase();
        this.name = name;
        this.market = market;
        this.createdAt = Instant.now();
    }
}
