package com.example.shop;

/**
 * Clasa cu stare + reguli de business care arunca exceptii.
 * Folosita pentru a demonstra assertThrows / assertDoesNotThrow.
 */
public class BankAccount {

    private final String iban;
    private double balance;
    private boolean frozen;

    public BankAccount(String iban, double initialBalance) {
        if (iban == null || iban.isBlank()) {
            throw new IllegalArgumentException("IBAN-ul nu poate fi gol");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Soldul initial nu poate fi negativ");
        }
        this.iban = iban;
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        requireNotFrozen();
        if (amount <= 0) {
            throw new IllegalArgumentException("Suma depusa trebuie sa fie pozitiva");
        }
        balance += amount;
    }

    public void withdraw(double amount) {
        requireNotFrozen();
        if (amount <= 0) {
            throw new IllegalArgumentException("Suma retrasa trebuie sa fie pozitiva");
        }
        if (amount > balance) {
            throw new InsufficientFundsException(
                "Fonduri insuficiente: sold=" + balance + ", cerut=" + amount);
        }
        balance -= amount;
    }

    public void freeze() {
        frozen = true;
    }

    private void requireNotFrozen() {
        if (frozen) {
            throw new IllegalStateException("Contul este blocat");
        }
    }

    public double getBalance() {
        return balance;
    }

    public String getIban() {
        return iban;
    }

    /** Exceptie custom de business. */
    public static class InsufficientFundsException extends RuntimeException {
        public InsufficientFundsException(String message) {
            super(message);
        }
    }
}
