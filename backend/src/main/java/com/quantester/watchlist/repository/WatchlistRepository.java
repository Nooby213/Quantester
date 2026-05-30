package com.quantester.watchlist.repository;

import com.quantester.watchlist.domain.WatchlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WatchlistRepository extends JpaRepository<WatchlistItem, Long> {
    boolean existsBySymbolIgnoreCase(String symbol);
    Optional<WatchlistItem> findBySymbolIgnoreCase(String symbol);
}
