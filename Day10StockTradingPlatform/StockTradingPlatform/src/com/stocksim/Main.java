package com.stocksim;

import com.stocksim.dao.PortfolioDAO;
import com.stocksim.dao.StockDAO;
import com.stocksim.dao.UserDAO;
import com.stocksim.db.DatabaseManager;
import com.stocksim.model.Holding;
import com.stocksim.model.LeaderEntry;
import com.stocksim.model.Stock;
import com.stocksim.model.TradeRecord;
import com.stocksim.model.User;
import com.stocksim.service.AuthService;
import com.stocksim.service.MarketSimulator;
import com.stocksim.service.TradingException;
import com.stocksim.service.TradingService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Console front-end for the Stock Trading Simulation Platform. */
public class Main {

    private static final Scanner in = new Scanner(System.in);
    private static final AuthService auth = new AuthService();
    private static final TradingService trading = new TradingService();
    private static final MarketSimulator market = new MarketSimulator();
    private static final StockDAO stockDAO = new StockDAO();
    private static final PortfolioDAO portfolioDAO = new PortfolioDAO();
    private static final UserDAO userDAO = new UserDAO();

    public static void main(String[] args) {
        try {
            DatabaseManager.initialize();
        } catch (SQLException e) {
            System.out.println("Could not initialise database: " + e.getMessage());
            return;
        }
        System.out.println("==========================================");
        System.out.println("   STOCK TRADING SIMULATION PLATFORM");
        System.out.println("==========================================");

        while (true) {
            System.out.println("\n--- WELCOME ---");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Leaderboard");
            System.out.println("4. Exit");
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> {
                        String u = readLine("Username: ");
                        String p = readLine("Password: ");
                        User user = auth.login(u, p);
                        System.out.println("Welcome back, " + user.username() + "!");
                        userMenu(user.id());
                    }
                    case 2 -> {
                        String u = readLine("Choose username: ");
                        String p = readLine("Choose password: ");
                        User user = auth.register(u, p);
                        System.out.printf("Account created! You start with Rs.%.2f virtual cash.%n", user.balance());
                        userMenu(user.id());
                    }
                    case 3 -> showLeaderboard();
                    case 4 -> {
                        System.out.println("Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (TradingException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void userMenu(int userId) throws SQLException {
        while (true) {
            User user = userDAO.findById(userId).orElseThrow();
            System.out.printf("%n--- MAIN MENU  [%s | Cash: Rs.%.2f] ---%n", user.username(), user.balance());
            System.out.println("1. View Market");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. My Portfolio");
            System.out.println("5. Transaction History");
            System.out.println("6. Price History of a Stock");
            System.out.println("7. Simulate Market Movement");
            System.out.println("8. Leaderboard");
            System.out.println("9. Logout");
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    case 1 -> showMarket();
                    case 2 -> {
                        showMarket();
                        String sym = readLine("Symbol to buy: ");
                        int qty = readInt("Quantity: ");
                        System.out.println(trading.buy(userId, sym, qty));
                    }
                    case 3 -> {
                        showPortfolio(userId);
                        String sym = readLine("Symbol to sell: ");
                        int qty = readInt("Quantity: ");
                        System.out.println(trading.sell(userId, sym, qty));
                    }
                    case 4 -> showPortfolio(userId);
                    case 5 -> showHistory(userId);
                    case 6 -> showPriceHistory();
                    case 7 -> {
                        int n = readInt("How many market ticks to simulate (1-20)? ");
                        n = Math.max(1, Math.min(20, n));
                        for (int i = 0; i < n; i++) market.tick();
                        System.out.println("Market moved " + n + " tick(s).");
                        showMarket();
                    }
                    case 8 -> showLeaderboard();
                    case 9 -> {
                        System.out.println("Logged out.");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (TradingException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ---------- views ----------

    private static void showMarket() throws SQLException {
        System.out.println("\n" + "-".repeat(70));
        System.out.printf("%-12s %-24s %12s %10s %9s%n", "SYMBOL", "COMPANY", "PRICE (Rs.)", "CHANGE", "CHG %");
        System.out.println("-".repeat(70));
        for (Stock s : stockDAO.findAll()) {
            System.out.printf("%-12s %-24s %12.2f %+10.2f %+8.2f%%%n",
                    s.symbol(), s.name(), s.price(), s.change(), s.changePct());
        }
        System.out.println("-".repeat(70));
    }

    private static void showPortfolio(int userId) throws SQLException {
        List<Holding> list = portfolioDAO.getHoldings(userId);
        User user = userDAO.findById(userId).orElseThrow();
        if (list.isEmpty()) {
            System.out.println("\nYou do not own any stocks yet.");
            System.out.printf("Cash: Rs.%.2f%n", user.balance());
            return;
        }
        System.out.println("\n" + "-".repeat(82));
        System.out.printf("%-12s %6s %12s %12s %14s %12s %8s%n",
                "SYMBOL", "QTY", "AVG COST", "LTP", "VALUE", "P/L", "P/L %");
        System.out.println("-".repeat(82));
        double invested = 0, value = 0;
        for (Holding h : list) {
            System.out.printf("%-12s %6d %12.2f %12.2f %14.2f %+12.2f %+7.2f%%%n",
                    h.symbol(), h.quantity(), h.avgPrice(), h.currentPrice(),
                    h.value(), h.pnl(), h.pnlPct());
            invested += h.invested();
            value += h.value();
        }
        System.out.println("-".repeat(82));
        System.out.printf("Invested: Rs.%.2f | Current value: Rs.%.2f | Unrealised P/L: %+.2f%n",
                invested, value, value - invested);
        System.out.printf("Cash: Rs.%.2f | NET WORTH: Rs.%.2f%n", user.balance(), user.balance() + value);
    }

    private static void showHistory(int userId) throws SQLException {
        List<TradeRecord> list = portfolioDAO.getTransactions(userId, 20);
        if (list.isEmpty()) {
            System.out.println("\nNo transactions yet.");
            return;
        }
        System.out.println("\nLast " + list.size() + " transactions:");
        System.out.println("-".repeat(78));
        System.out.printf("%-5s %-20s %-5s %-12s %5s %10s %13s%n",
                "ID", "TIME", "TYPE", "SYMBOL", "QTY", "PRICE", "TOTAL");
        System.out.println("-".repeat(78));
        for (TradeRecord t : list) {
            System.out.printf("%-5d %-20s %-5s %-12s %5d %10.2f %13.2f%n",
                    t.id(), t.time(), t.type(), t.symbol(), t.quantity(), t.price(), t.total());
        }
    }

    private static void showPriceHistory() throws SQLException {
        String sym = readLine("Symbol: ").toUpperCase();
        if (stockDAO.find(sym).isEmpty()) {
            System.out.println("Unknown stock symbol.");
            return;
        }
        System.out.println("\nPrice history of " + sym + " (latest 15 records):");
        for (String[] row : stockDAO.history(sym, 15)) {
            System.out.printf("  %s   Rs.%s%n", row[0], row[1]);
        }
    }

    private static void showLeaderboard() throws SQLException {
        System.out.println("\n=== LEADERBOARD (Top 10 by net worth) ===");
        int rank = 1;
        for (LeaderEntry e : portfolioDAO.leaderboard()) {
            System.out.printf("%2d. %-20s Rs.%,.2f%n", rank++, e.username(), e.netWorth());
        }
    }

    // ---------- input helpers ----------

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!in.hasNextLine()) {          // input closed (Ctrl+D) - exit cleanly
                System.out.println();
                System.exit(0);
            }
            try {
                return Integer.parseInt(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
