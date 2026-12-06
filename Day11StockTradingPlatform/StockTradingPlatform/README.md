# Stock Trading Simulation Platform (Java + JDBC + SQLite)

A console-based stock trading simulator. Users register, get Rs.1,00,000 virtual
cash, trade 10 sample stocks, and watch prices move through a market simulator.
All data is stored in a relational database (DBMS) through JDBC.

## Features
- Register / login (salted SHA-256 password hashing)
- View live market with price change and % change
- Buy and sell stocks (weighted average cost is maintained)
- Portfolio with current value, unrealised P/L and net worth
- Full transaction history
- Price history of any stock
- Market simulator: random price movement up to +/-5% per tick
- Leaderboard ranked by net worth
- Every trade is a single DB transaction (commit / rollback - ACID)

## Requirements
- JDK 17 or newer (`java -version`, `javac -version`)
- No database installation needed: SQLite driver is included in `lib/`

## How to run
Linux / macOS:  `./run.sh`
Windows:        double-click `run.bat`

Manual:
```
mkdir out
javac -cp lib/sqlite-jdbc.jar -d out $(find src -name "*.java")
java -cp "out:lib/sqlite-jdbc.jar" com.stocksim.Main      (Windows: out;lib\sqlite-jdbc.jar)
```
The database file `stocktrading.db` is created automatically in the folder you
run from. Delete it to reset everything.

## Project structure
```
StockTradingPlatform/
|-- lib/sqlite-jdbc.jar          JDBC driver
|-- sql/schema.sql               database schema (documentation)
|-- run.sh / run.bat             build + run scripts
`-- src/com/stocksim/
    |-- Main.java                console menus (UI layer)
    |-- db/DatabaseManager.java  connection, table creation, seed data
    |-- model/                   User, Stock, Holding, TradeRecord, LeaderEntry
    |-- dao/                     UserDAO, StockDAO, PortfolioDAO (SQL queries)
    `-- service/                 AuthService, TradingService, MarketSimulator,
                                 TradingException (business logic)
```

## Database design
| Table           | Purpose                                   | Key columns |
|-----------------|-------------------------------------------|-------------|
| users           | accounts and cash balance                 | user_id (PK), username (UNIQUE) |
| stocks          | listed stocks and current price           | symbol (PK) |
| holdings        | shares owned per user                     | (user_id, symbol) PK, FKs |
| transactions    | every BUY / SELL                          | txn_id (PK), FKs |
| price_history   | price after every market tick             | id (PK), FK symbol |

Relationships: users 1-N holdings, users 1-N transactions, stocks 1-N holdings,
stocks 1-N transactions, stocks 1-N price_history.
Constraints used: PRIMARY KEY, FOREIGN KEY, UNIQUE, NOT NULL, CHECK (balance >= 0,
quantity > 0, type IN ('BUY','SELL')).

## Using MySQL instead of SQLite
1. Add `mysql-connector-j.jar` to `lib/`.
2. In `DatabaseManager.java` change `URL` to
   `jdbc:mysql://localhost:3306/stocksim` (and pass user/password to `DriverManager`).
3. In the DDL replace `INTEGER PRIMARY KEY AUTOINCREMENT` with
   `INT PRIMARY KEY AUTO_INCREMENT`, `TEXT` keys with `VARCHAR(50)`, and
   `datetime('now','localtime')` with `CURRENT_TIMESTAMP`; remove the
   `PRAGMA foreign_keys` line.

## Possible extensions
Limit orders, brokerage fees, charts (JavaFX), REST API (Spring Boot), real prices from an API.

*Educational simulation only - no real money or real market data.*
