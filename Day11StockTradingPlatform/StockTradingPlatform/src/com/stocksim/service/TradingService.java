package com.stocksim.service;

import com.stocksim.db.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Buy / sell logic. Every trade runs inside ONE database transaction
 * (balance update + holdings update + transaction log) so it either
 * fully succeeds or is rolled back - the ACID property.
 */
public class TradingService {

    public String buy(int userId, String symbol, int qty) throws TradingException {
        if (qty <= 0) throw new TradingException("Quantity must be positive.");
        symbol = symbol.trim().toUpperCase();

        try (Connection c = DatabaseManager.getConnection()) {
            c.setAutoCommit(false);
            try {
                double price   = priceOf(c, symbol);
                double balance = balanceOf(c, userId);
                double total   = round2(price * qty);
                if (total > balance)
                    throw new TradingException(String.format(
                        "Insufficient funds. Need Rs.%.2f but balance is Rs.%.2f", total, balance));

                exec(c, "UPDATE users SET balance = balance - ? WHERE user_id = ?", total, userId);

                int oldQty = 0;
                double oldAvg = 0;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT quantity, avg_price FROM holdings WHERE user_id = ? AND symbol = ?")) {
                    ps.setInt(1, userId);
                    ps.setString(2, symbol);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) { oldQty = rs.getInt(1); oldAvg = rs.getDouble(2); }
                    }
                }
                if (oldQty == 0) {
                    exec(c, "INSERT INTO holdings(user_id, symbol, quantity, avg_price) VALUES (?,?,?,?)",
                         userId, symbol, qty, price);
                } else {
                    int newQty = oldQty + qty;
                    double newAvg = round2((oldQty * oldAvg + qty * price) / newQty);
                    exec(c, "UPDATE holdings SET quantity = ?, avg_price = ? WHERE user_id = ? AND symbol = ?",
                         newQty, newAvg, userId, symbol);
                }
                logTxn(c, userId, symbol, "BUY", qty, price, total);
                c.commit();
                return String.format("Bought %d x %s @ Rs.%.2f = Rs.%.2f", qty, symbol, price, total);
            } catch (TradingException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new TradingException("Database error: " + e.getMessage());
        }
    }

    public String sell(int userId, String symbol, int qty) throws TradingException {
        if (qty <= 0) throw new TradingException("Quantity must be positive.");
        symbol = symbol.trim().toUpperCase();

        try (Connection c = DatabaseManager.getConnection()) {
            c.setAutoCommit(false);
            try {
                double price = priceOf(c, symbol);
                int owned = 0;
                double avg = 0;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT quantity, avg_price FROM holdings WHERE user_id = ? AND symbol = ?")) {
                    ps.setInt(1, userId);
                    ps.setString(2, symbol);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) { owned = rs.getInt(1); avg = rs.getDouble(2); }
                    }
                }
                if (owned < qty)
                    throw new TradingException("You only own " + owned + " share(s) of " + symbol + ".");

                double total = round2(price * qty);
                double realized = round2((price - avg) * qty);

                exec(c, "UPDATE users SET balance = balance + ? WHERE user_id = ?", total, userId);
                if (owned == qty) {
                    exec(c, "DELETE FROM holdings WHERE user_id = ? AND symbol = ?", userId, symbol);
                } else {
                    exec(c, "UPDATE holdings SET quantity = quantity - ? WHERE user_id = ? AND symbol = ?",
                         qty, userId, symbol);
                }
                logTxn(c, userId, symbol, "SELL", qty, price, total);
                c.commit();
                return String.format("Sold %d x %s @ Rs.%.2f = Rs.%.2f  (Realized P/L: %sRs.%.2f)",
                        qty, symbol, price, total, realized >= 0 ? "+" : "-", Math.abs(realized));
            } catch (TradingException | SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new TradingException("Database error: " + e.getMessage());
        }
    }

    // ---------- helpers ----------

    private double priceOf(Connection c, String symbol) throws SQLException, TradingException {
        try (PreparedStatement ps = c.prepareStatement("SELECT price FROM stocks WHERE symbol = ?")) {
            ps.setString(1, symbol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        throw new TradingException("Unknown stock symbol: " + symbol);
    }

    private double balanceOf(Connection c, int userId) throws SQLException, TradingException {
        try (PreparedStatement ps = c.prepareStatement("SELECT balance FROM users WHERE user_id = ?")) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        throw new TradingException("User not found.");
    }

    private void logTxn(Connection c, int userId, String symbol, String type,
                        int qty, double price, double total) throws SQLException {
        exec(c, "INSERT INTO transactions(user_id, symbol, type, quantity, price, total) VALUES (?,?,?,?,?,?)",
             userId, symbol, type, qty, price, total);
    }

    private void exec(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
        }
    }

    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }
}
