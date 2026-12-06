package com.stocksim.service;

/** Business-rule or database failure that should be shown to the user. */
public class TradingException extends Exception {
    public TradingException(String message) { super(message); }
}
