package com.quantester.backtest.repository;

import com.quantester.backtest.domain.BacktestResult;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BacktestResultRepository extends JpaRepository<BacktestResult, Long>, BacktestResultRepositoryCustom {
}
