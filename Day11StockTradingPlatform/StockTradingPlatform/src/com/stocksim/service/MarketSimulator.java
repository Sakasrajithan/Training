package com.stocksim.service;

import com.stocksim.db.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

/** Simulates market movement: every tick each price changes randomly by up to +/-5%. */
public class MarketSimulator {

    private final Random random = new Random();

    /** Runs one market tick for all stocks, atomically. */
    public void tick() throws TradingException {
        try (Connection c = DatabaseManager.getConnection()) {
            c.setAutoCommit(false);
            try {
                Map<String, Double> prices = new LinkedHashMap<>();
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery("SELECT symbol, price FROM stocks")) {
                    while (rs.next()) prices.put(rs.getString(1), rs.getDouble(2));
                }
                try (PreparedStatement upd = c.prepareStatement(
                         "UPDATE stocks SET prev_price = price, price = ? WHERE symbol = ?");
                     PreparedStatement his = c.prepareStatement(
                         "INSERT INTO price_history(symbol, price) VALUES (?,?)")) {
                    for (Map.Entry<String, Double> e : prices.entrySet()) {
                        double pct = Math.max(-0.05, Math.min(0.05, random.nextGaussian() * 0.02));
                        double next = Math.max(1.0, Math.round(e.getValue() * (1 + pct) * 100.0) / 100.0);
                        upd.setDouble(1, next);
                        upd.setString(2, e.getKey());
                        upd.executeUpdate();
                        his.setString(1, e.getKey());
                        his.setDouble(2, next);
                        his.executeUpdate();
                    }
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new TradingException("Database error: " + e.getMessage());
        }
    }
}
