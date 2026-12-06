package com.stocksim.dao;

import com.stocksim.db.DatabaseManager;
import com.stocksim.model.Stock;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StockDAO {

    public List<Stock> findAll() throws SQLException {
        String sql = "SELECT symbol, company_name, price, prev_price FROM stocks ORDER BY symbol";
        List<Stock> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Optional<Stock> find(String symbol) throws SQLException {
        String sql = "SELECT symbol, company_name, price, prev_price FROM stocks WHERE symbol = ?";
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, symbol.toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(map(rs));
                return Optional.empty();
            }
        }
    }

    /** Last N recorded prices (oldest first) as {time, price} pairs. */
    public List<String[]> history(String symbol, int limit) throws SQLException {
        String sql = "SELECT recorded_at, price FROM (SELECT id, recorded_at, price FROM price_history "
                   + "WHERE symbol = ? ORDER BY id DESC LIMIT ?) ORDER BY id ASC";
        List<String[]> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, symbol.toUpperCase());
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{rs.getString(1), String.format("%.2f", rs.getDouble(2))});
                }
            }
        }
        return list;
    }

    private Stock map(ResultSet rs) throws SQLException {
        return new Stock(rs.getString("symbol"), rs.getString("company_name"),
                         rs.getDouble("price"), rs.getDouble("prev_price"));
    }
}
