package com.smartbank.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * InputValidator class provides validation methods for user inputs.
 * Ensures data integrity and prevents invalid operations.
 */
public class InputValidator {
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^\\d{10,15}$");
    private static final Pattern USERNAME_PATTERN = 
        Pattern.compile("^[A-Za-z0-9_]{4,20}$");

    /**
     * Validates username format and length.
     * @param username the username to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username).matches();
    }

    /**
     * Validates email format.
     * @param email the email to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validates phone number format.
     * @param phone the phone number to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * Validates that a string is not empty.
     * @param input the string to validate
     * @return true if not empty, false otherwise
     */
    public static boolean isNotEmpty(String input) {
        return input != null && !input.trim().isEmpty();
    }

    /**
     * Validates that an amount is positive and within acceptable range.
     * @param amount the amount to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0 
            && amount.compareTo(new BigDecimal("999999999.99")) <= 0;
    }

    /**
     * Validates that a balance is non-negative.
     * @param balance the balance to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValidBalance(BigDecimal balance) {
        return balance != null && balance.compareTo(BigDecimal.ZERO) >= 0;
    }

    /**
     * Parses and validates a BigDecimal amount from string.
     * @param amountStr the string representation of amount
     * @return BigDecimal if valid, null otherwise
     */
    public static BigDecimal parseAmount(String amountStr) {
        try {
            BigDecimal amount = new BigDecimal(amountStr);
            return isValidAmount(amount) ? amount : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
