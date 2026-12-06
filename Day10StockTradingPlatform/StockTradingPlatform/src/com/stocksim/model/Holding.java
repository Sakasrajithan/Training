package com.stocksim.model;

public record Holding(String symbol, int quantity, double avgPrice, double currentPrice) {
    public double invested()  { return quantity * avgPrice; }
    public double value()     { return quantity * currentPrice; }
    public double pnl()       { return value() - invested(); }
    public double pnlPct()    { return invested() == 0 ? 0 : (pnl() / invested()) * 100.0; }
}
