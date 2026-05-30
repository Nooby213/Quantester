CREATE TABLE watchlist_items (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    symbol NVARCHAR(20) NOT NULL,
    name NVARCHAR(120) NOT NULL,
    market NVARCHAR(40) NOT NULL,
    created_at DATETIME2 NOT NULL,
    CONSTRAINT uk_watchlist_symbol UNIQUE (symbol)
);

CREATE TABLE daily_prices (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    symbol NVARCHAR(20) NOT NULL,
    trade_date DATE NOT NULL,
    open_price DECIMAL(19,4) NOT NULL,
    high_price DECIMAL(19,4) NOT NULL,
    low_price DECIMAL(19,4) NOT NULL,
    close_price DECIMAL(19,4) NOT NULL,
    volume BIGINT NOT NULL,
    CONSTRAINT uk_daily_price_symbol_date UNIQUE (symbol, trade_date)
);

CREATE INDEX ix_daily_prices_symbol_date ON daily_prices(symbol, trade_date);

CREATE TABLE strategy_templates (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    name NVARCHAR(120) NOT NULL,
    buy_condition_json NVARCHAR(MAX) NOT NULL,
    sell_condition_json NVARCHAR(MAX) NOT NULL,
    created_at DATETIME2 NOT NULL
);

CREATE TABLE backtest_results (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    symbol NVARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    initial_capital DECIMAL(19,4) NOT NULL,
    fee_rate DECIMAL(10,6) NOT NULL,
    buy_condition_json NVARCHAR(MAX) NOT NULL,
    sell_condition_json NVARCHAR(MAX) NOT NULL,
    final_asset DECIMAL(19,4) NOT NULL,
    total_return_rate DECIMAL(12,4) NOT NULL,
    max_drawdown DECIMAL(12,4) NOT NULL,
    trade_count INT NOT NULL,
    win_rate DECIMAL(12,4) NOT NULL,
    equity_curve_json NVARCHAR(MAX) NOT NULL,
    created_at DATETIME2 NOT NULL
);

CREATE INDEX ix_backtest_results_symbol_created ON backtest_results(symbol, created_at DESC);

CREATE TABLE backtest_trades (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    result_id BIGINT NOT NULL,
    side NVARCHAR(10) NOT NULL,
    trade_date DATE NOT NULL,
    price DECIMAL(19,4) NOT NULL,
    quantity DECIMAL(19,8) NOT NULL,
    fee DECIMAL(19,4) NOT NULL,
    CONSTRAINT fk_backtest_trades_result FOREIGN KEY (result_id) REFERENCES backtest_results(id)
);

CREATE TABLE alert_conditions (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    symbol NVARCHAR(20) NOT NULL,
    side NVARCHAR(10) NOT NULL,
    condition_json NVARCHAR(MAX) NOT NULL,
    enabled BIT NOT NULL,
    last_triggered_at DATETIME2 NULL,
    created_at DATETIME2 NOT NULL
);

CREATE INDEX ix_alert_conditions_symbol_enabled ON alert_conditions(symbol, enabled);

CREATE TABLE alert_history (
    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    condition_id BIGINT NOT NULL,
    symbol NVARCHAR(20) NOT NULL,
    side NVARCHAR(10) NOT NULL,
    close_price DECIMAL(19,4) NOT NULL,
    triggered_at DATETIME2 NOT NULL,
    CONSTRAINT fk_alert_history_condition FOREIGN KEY (condition_id) REFERENCES alert_conditions(id)
);

CREATE INDEX ix_alert_history_triggered_at ON alert_history(triggered_at DESC);
