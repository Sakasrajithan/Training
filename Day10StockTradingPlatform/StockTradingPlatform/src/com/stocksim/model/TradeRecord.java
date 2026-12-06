package com.stocksim.model;

public record TradeRecord(int id, String symbol, String type, int quantity,
                          double price, double total, String time) { }
