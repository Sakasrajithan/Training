package com.stocksim.service;

import com.stocksim.dao.UserDAO;
import com.stocksim.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;
import java.util.Optional;

/** Registration and login. Passwords are stored as salted SHA-256 hashes. */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public User register(String username, String password) throws TradingException {
        if (username == null || !username.matches("[A-Za-z0-9_]{3,20}"))
            throw new TradingException("Username must be 3-20 letters, digits or underscores.");
        if (password == null || password.length() < 4)
            throw new TradingException("Password must be at least 4 characters.");
        try {
            if (userDAO.exists(username)) throw new TradingException("Username already taken.");
            String salt = newSalt();
            userDAO.create(username, hash(password, salt), salt);
            return userDAO.findByUsername(username).orElseThrow(() -> new TradingException("Registration failed."));
        } catch (SQLException e) {
            throw new TradingException("Database error: " + e.getMessage());
        }
    }

    public User login(String username, String password) throws TradingException {
        try {
            Optional<String[]> cred = userDAO.getCredentials(username);
            if (cred.isEmpty() || !cred.get()[0].equals(hash(password, cred.get()[1])))
                throw new TradingException("Invalid username or password.");
            return userDAO.findByUsername(username).orElseThrow(() -> new TradingException("Login failed."));
        } catch (SQLException e) {
            throw new TradingException("Database error: " + e.getMessage());
        }
    }

    private static String newSalt() {
        byte[] b = new byte[16];
        new SecureRandom().nextBytes(b);
        return Base64.getEncoder().encodeToString(b);
    }

    private static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(d);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
