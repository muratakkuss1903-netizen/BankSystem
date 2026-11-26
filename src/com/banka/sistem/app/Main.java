package com.banka.sistem.app;

import com.banka.sistem.exception.AccountNotFoundException;
import com.banka.sistem.exception.BankException;
import com.banka.sistem.exception.InsufficientFundsException;
import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.Account;
import com.banka.sistem.model.CheckingAccount;
import com.banka.sistem.model.Customer;
import com.banka.sistem.model.SavingsAccount;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Customer customer1 = new Customer(
                "CUS-01",
                "Zeynep Kaya",
                "12345678901",
                "zeynep@example.com",
                LocalDate.now()
        );
        Customer customer2 = new Customer(
                "CUS-02",
                "Mert Demir",
                "10987654321",
                "mert@example.com",
                LocalDate.now()
        );

        SavingsAccount savings = new SavingsAccount(
                "TR01-2001",
                customer1.fullName(),
                5000.0,
                1000.0,
                18.0
        );
        CheckingAccount checking = new CheckingAccount(
                "TR01-3001",
                customer2.fullName(),
                1000.0,
                500.0
        );

        Map<String, Account> accounts = new LinkedHashMap<>();
        accounts.put(savings.getAccountNumber(), savings);
        accounts.put(checking.getAccountNumber(), checking);

        System.out.println("=== 1. BASARILI ISLEMLER ===");
        findAccount(accounts, "TR01-2001").deposit(1000.0, "Aylik birikim");
        findAccount(accounts, "TR01-2001").withdraw(500.0, "Market");
        savings.applyMonthlyInterest();

        System.out.println("\n=== 2. ACCOUNT NOT FOUND TESTI ===");
        runExpectingException("Olmayan hesap aramasi", AccountNotFoundException.class,
                () -> findAccount(accounts, "TR01-9999"));

        System.out.println("\n=== 3. INSUFFICIENT FUNDS TESTI ===");
        runExpectingException("Minimum bakiye altina cekim", InsufficientFundsException.class,
                () -> savings.withdraw(4600.0, "Fazla cekim"));
        
        System.out.println("\n=== 3B. CHECKING EK LIMIT TESTI ===");
        checking.withdraw(1200.0, "Ek limit kullanimi"); // 1000 bakiye + 500 limit icinde
        runExpectingException("Ek limit asimi", InsufficientFundsException.class,
                () -> checking.withdraw(500.0, "Limit ustu cekim"));

        System.out.println("\n=== 4. INVALID OPERATION TESTI ===");
        runExpectingException("Negatif tutar yatirma", InvalidAccountOperationException.class,
                () -> checking.deposit(-50.0));

        checking.freeze();
        runExpectingException("Blokeli hesaptan cekim", InvalidAccountOperationException.class,
                () -> checking.withdraw(100.0));

        System.out.println("\n=== 5. SON DURUM OZETI ===");
        for (Account account : accounts.values()) {
            System.out.println(account.getSummary());
        }
    }

    private static Account findAccount(Map<String, Account> accounts, String accountNumber) {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Hesap bulunamadi: " + accountNumber);
        }
        return account;
    }

    private static <T extends BankException> void runExpectingException(
            String label,
            Class<T> expectedType,
            Runnable action
    ) {
        try {
            action.run();
            System.out.println("[UYARI] " + expectedType.getSimpleName() + " bekleniyordu ama hata cikmadi: " + label);
        } catch (BankException e) {
            if (expectedType.isInstance(e)) {
                System.out.println("[OK - " + label + "] -> " + expectedType.getSimpleName() + ": " + e.getMessage());
            } else {
                System.out.println("[FARKLI HATA - " + label + "] -> Beklenen: " + expectedType.getSimpleName()
                        + ", Gelen: " + e.getClass().getSimpleName() + " (" + e.getMessage() + ")");
            }
        }
    }
}