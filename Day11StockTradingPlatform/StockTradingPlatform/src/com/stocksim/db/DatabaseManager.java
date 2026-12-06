package com.stocksim.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles the JDBC connection and creates / seeds the database on first run.
 * The DBMS used is SQLite (file: stocktrading.db). The same schema works on
 * MySQL with minor changes - see README.md.
 */
public final class DatabaseManager {

    private static final String URL = "jdbc:sqlite:stocktrading.db";
    public static final double STARTING_BALANCE = 100000.00;

    private DatabaseManager() { }

    public static Connection getConnection() throws SQLException {
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
        return c;
    }

    private static final String[] SCHEMA = {
        """
        CREATE TABLE IF NOT EXISTS users (
            user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
            username      TEXT    NOT NULL UNIQUE,
            password_hash TEXT    NOT NULL,
            salt          TEXT    NOT NULL,
            balance       REAL    NOT NULL CHECK (balance >= 0),
            created_at    TEXT    NOT NULL DEFAULT (datetime('now','localtime'))
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS stocks (
            symbol       TEXT PRIMARY KEY,
            company_name TEXT NOT NULL,
            price        REAL NOT NULL CHECK (price > 0),
            prev_price   REAL NOT NULL
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS holdings (
            user_id   INTEGER NOT NULL,
            symbol    TEXT    NOT NULL,
            quantity  INTEGER NOT NULL CHECK (quantity > 0),
            avg_price REAL    NOT NULL,
            PRIMARY KEY (user_id, symbol),
            FOREIGN KEY (user_id) REFERENCES users(user_id),
            FOREIGN KEY (symbol)  REFERENCES stocks(symbol)
        )
        """,
        """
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
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS price_history (
            id          INTEGER PRIMARY KEY AUTOINCREMENT,
            symbol      TEXT NOT NULL,
            price       REAL NOT NULL,
            recorded_at TEXT NOT NULL DEFAULT (datetime('now','localtime')),
            FOREIGN KEY (symbol) REFERENCES stocks(symbol)
        )
        """
    };

    private static final Object[][] SEED_STOCKS = {
        {"RELIANCE",  "Reliance Industries",    2850.00},
        {"TCS",       "Tata Consultancy Svcs",  3900.00},
        {"INFY",      "Infosys",                1550.00},
        {"HDFCBANK",  "HDFC Bank",              1650.00},
        {"ICICIBANK", "ICICI Bank",             1100.00},
        {"SBIN",      "State Bank of India",     780.00},
        {"ITC",       "ITC Limited",             430.00},
        {"WIPRO",     "Wipro",                   480.00},
        {"TATAMOTORS","Tata Motors",             950.00},
        {"BHARTIARTL","Bharti Airtel",          1420.00}
    };

    /** Creates tables and inserts the sample stocks if the database is new. */
    public static void initialize() throws SQLException {
        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            for (String ddl : SCHEMA) st.execute(ddl);

            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM stocks")) {
                if (rs.next() && rs.getInt(1) == 0) seed(c);
            }
        }
    }

    private static void seed(Connection c) throws SQLException {
        String insStock = "INSERT INTO stocks(symbol, company_name, price, prev_price) VALUES (?,?,?,?)";
        String insHist  = "INSERT INTO price_history(symbol, price) VALUES (?,?)";
        try (PreparedStatement ps = c.prepareStatement(insStock);
             PreparedStatement ph = c.prepareStatement(insHist)) {
            for (Object[] s : SEED_STOCKS) {
                ps.setString(1, (String) s[0]);
                ps.setString(2, (String) s[1]);
                ps.setDouble(3, (Double) s[2]);
                ps.setDouble(4, (Double) s[2]);
                ps.addBatch();
                ph.setString(1, (String) s[0]);
                ph.setDouble(2, (Double) s[2]);
                ph.addBatch();
            }
            ps.executeBatch();
            ph.executeBatch();
        }
    }
}
