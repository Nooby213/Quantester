package com.quantester.backtest.repository;

import com.quantester.backtest.domain.BacktestTrade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BacktestTradeRepository extends JpaRepository<BacktestTrade, Long> {
}
