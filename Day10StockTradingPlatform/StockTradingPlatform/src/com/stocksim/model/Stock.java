package com.stocksim.model;

public record Stock(String symbol, String name, double price, double prevPrice) {
    public double change() { return price - prevPrice; }

    public double changePct() {
        return prevPrice == 0 ? 0 : (change() / prevPrice) * 100.0;
    }
}
