package com.quantester.backtest.repository;

import com.quantester.backtest.domain.BacktestResult;

import java.util.List;

public interface BacktestResultRepositoryCustom {
    List<BacktestResult> search(String symbol, int limit);
}
