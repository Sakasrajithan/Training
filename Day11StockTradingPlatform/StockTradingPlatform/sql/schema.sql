-- Stock Trading Simulation Platform : database schema (SQLite)
-- The Java program creates these tables automatically on first run.
-- This file is provided for documentation / viva / manual inspection.

CREATE TABLE IF NOT EXISTS users (
    user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT    NOT NULL UNIQUE,
    password_hash TEXT    NOT NULL,
    salt          TEXT    NOT NULL,
    balance       REAL    NOT NULL CHECK (balance >= 0),
    created_at    TEXT    NOT NULL DEFAULT (datetime('now','localtime'))
);

CREATE TABLE IF NOT EXISTS stocks (
    symbol       TEXT PRIMARY KEY,
    company_name TEXT NOT NULL,
    price        REAL NOT NULL CHECK (price > 0),
    prev_price   REAL NOT NULL
);

CREATE TABLE IF NOT EXISTS holdings (
    user_id   INTEGER NOT NULL,
    symbol    TEXT    NOT NULL,
    quantity  INTEGER NOT NULL CHECK (quantity > 0),
    avg_price REAL    NOT NULL,
    PRIMARY KEY (user_id, symbol),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (symbol)  REFERENCES stocks(symbol)
);

CREATE TABLE IF NOT EXISTS transactions (
    txn_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id  INTEGER NOT NULL,
    symbol   TEXT    NOT NULL,
    type     TEXT    NOT NULL CHECK (type IN ('BUY','SELL')),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    price    REAL    NOT NULL,
    total    REAL    NOT NULL,
    txn_time TEXT    NOT NULL DEFAULT (datetime('now','localtime')),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (symbol)  REFERENCES stocks(symbol)
);

CREATE TABLE IF NOT EXISTS price_history (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    symbol      TEXT NOT NULL,
    price       REAL NOT NULL,
    recorded_at TEXT NOT NULL DEFAULT (datetime('now','localtime')),
    FOREIGN KEY (symbol) REFERENCES stocks(symbol)
);

-- Useful queries ---------------------------------------------------------
-- Portfolio of user 1:
--   SELECT h.symbol, h.quantity, h.avg_price, s.price,
--          h.quantity * s.price AS value
--   FROM holdings h JOIN stocks s ON s.symbol = h.symbol WHERE h.user_id = 1;
--
-- Leaderboard:
--   SELECT u.username, u.balance + COALESCE(SUM(h.quantity*s.price),0) AS net_worth
--   FROM users u LEFT JOIN holdings h ON h.user_id=u.user_id
--                LEFT JOIN stocks s ON s.symbol=h.symbol
--   GROUP BY u.user_id ORDER BY net_worth DESC;
