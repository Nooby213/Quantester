DROP INDEX ix_backtest_results_symbol_created ON backtest_results;
DROP INDEX ix_alert_history_triggered_at ON alert_history;

ALTER TABLE watchlist_items ALTER COLUMN created_at DATETIMEOFFSET(6) NOT NULL;
ALTER TABLE strategy_templates ALTER COLUMN created_at DATETIMEOFFSET(6) NOT NULL;
ALTER TABLE backtest_results ALTER COLUMN created_at DATETIMEOFFSET(6) NOT NULL;
ALTER TABLE alert_conditions ALTER COLUMN last_triggered_at DATETIMEOFFSET(6) NULL;
ALTER TABLE alert_conditions ALTER COLUMN created_at DATETIMEOFFSET(6) NOT NULL;
ALTER TABLE alert_history ALTER COLUMN triggered_at DATETIMEOFFSET(6) NOT NULL;

CREATE INDEX ix_backtest_results_symbol_created ON backtest_results(symbol, created_at DESC);
CREATE INDEX ix_alert_history_triggered_at ON alert_history(triggered_at DESC);
