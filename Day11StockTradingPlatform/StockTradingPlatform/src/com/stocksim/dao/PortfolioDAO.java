package com.stocksim.dao;

import com.stocksim.db.DatabaseManager;
import com.stocksim.model.Holding;
import com.stocksim.model.LeaderEntry;
import com.stocksim.model.TradeRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PortfolioDAO {

    public List<Holding> getHoldings(int userId) throws SQLException {
        String sql = "SELECT h.symbol, h.quantity, h.avg_price, s.price "
                   + "FROM holdings h JOIN stocks s ON s.symbol = h.symbol "
                   + "WHERE h.user_id = ? ORDER BY h.symbol";
        List<Holding> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Holding(rs.getString(1), rs.getInt(2), rs.getDouble(3), rs.getDouble(4)));
                }
            }
        }
        return list;
    }

    public List<TradeRecord> getTransactions(int userId, int limit) throws SQLException {
        String sql = "SELECT txn_id, symbol, type, quantity, price, total, txn_time "
                   + "FROM transactions WHERE user_id = ? ORDER BY txn_id DESC LIMIT ?";
        List<TradeRecord> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new TradeRecord(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getInt(4), rs.getDouble(5), rs.getDouble(6), rs.getString(7)));
                }
            }
        }
        return list;
    }

    /** Top 10 users by net worth = cash balance + market value of holdings. */
    public List<LeaderEntry> leaderboard() throws SQLException {
        String sql = "SELECT u.username, u.balance + COALESCE(SUM(h.quantity * s.price), 0) AS net_worth "
                   + "FROM users u "
                   + "LEFT JOIN holdings h ON h.user_id = u.user_id "
                   + "LEFT JOIN stocks s   ON s.symbol  = h.symbol "
                   + "GROUP BY u.user_id ORDER BY net_worth DESC LIMIT 10";
        List<LeaderEntry> list = new ArrayList<>();
        try (Connection c = DatabaseManager.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new LeaderEntry(rs.getString(1), rs.getDouble(2)));
        }
        return list;
    }
}
