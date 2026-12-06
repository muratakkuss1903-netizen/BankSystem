package com.banka.sistem.service;

import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.Account;
import com.banka.sistem.model.TransactionRecord;
import com.banka.sistem.model.TransactionType;
import com.banka.sistem.repository.TransactionHistory;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public class TransactionService {

    private final AccountService accountService;
    private final TransactionHistory transactionHistory;
    private final AtomicLong sequence = new AtomicLong(1000);

    public TransactionService(AccountService accountService, TransactionHistory transactionHistory) {
        this.accountService = Objects.requireNonNull(
                accountService, "Hesap servisi bos olamaz."
        );
        this.transactionHistory = Objects.requireNonNull(
                transactionHistory, "Islem gecmisi deposu bos olamaz."
        );
    }

    public TransactionRecord deposit(String accountNumber, double amount, String description) {
        accountService.deposit(accountNumber, amount);
        Account updated = accountService.getAccountOrThrow(accountNumber);

        TransactionRecord record = new TransactionRecord(
                nextTransactionId(),
                accountNumber,
                TransactionType.DEPOSIT,
                BigDecimal.valueOf(amount),
                BigDecimal.valueOf(updated.getBalance()),
                LocalDateTime.now(),
                description
        );
        return transactionHistory.save(record);
    }

    public TransactionRecord withdraw(String accountNumber, double amount, String description) {
        accountService.withdraw(accountNumber, amount);
        Account updated = accountService.getAccountOrThrow(accountNumber);

        TransactionRecord record = new TransactionRecord(
                nextTransactionId(),
                accountNumber,
                TransactionType.WITHDRAWAL,
                BigDecimal.valueOf(amount),
                BigDecimal.valueOf(updated.getBalance()),
                LocalDateTime.now(),
                description
        );
        return transactionHistory.save(record);
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, double amount, String description) {
        if (fromAccountNumber == null || fromAccountNumber.isBlank()
                || toAccountNumber == null || toAccountNumber.isBlank()) {
            throw new InvalidAccountOperationException("Gonderen ve alici hesap numaralari bos olamaz.");
        }
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new InvalidAccountOperationException("Ayni hesaba transfer yapilamaz.");
        }

        accountService.getAccountOrThrow(toAccountNumber);

        accountService.withdraw(fromAccountNumber, amount);
        Account sourceAfterWithdraw = accountService.getAccountOrThrow(fromAccountNumber);

        try {
            accountService.deposit(toAccountNumber, amount);
        } catch (RuntimeException ex) {
            try {
                accountService.deposit(fromAccountNumber, amount);
            } catch (RuntimeException rollbackEx) {
                ex.addSuppressed(rollbackEx);
            }
            throw ex;
        }

        Account targetAfterDeposit = accountService.getAccountOrThrow(toAccountNumber);
        LocalDateTime now = LocalDateTime.now();

        TransactionRecord outgoing = new TransactionRecord(
                nextTransactionId(),
                fromAccountNumber,
                TransactionType.TRANSFER_OUT,
                BigDecimal.valueOf(amount),
                BigDecimal.valueOf(sourceAfterWithdraw.getBalance()),
                now,
                "Transfer -> " + toAccountNumber + (description != null && !description.isBlank() ? ": " + description : "")
        );

        TransactionRecord incoming = new TransactionRecord(
                nextTransactionId(),
                toAccountNumber,
                TransactionType.TRANSFER_IN,
                BigDecimal.valueOf(amount),
                BigDecimal.valueOf(targetAfterDeposit.getBalance()),
                now,
                "Transfer <- " + fromAccountNumber + (description != null && !description.isBlank() ? ": " + description : "")
        );

        transactionHistory.save(outgoing);
        transactionHistory.save(incoming);
    }

    public List<TransactionRecord> getRecentTransactions(int limit) {
        return transactionHistory.getRecentTransactions(limit);
    }

    public List<TransactionRecord> getAllSortedByTimestamp() {
        return transactionHistory.findAllSortedByTimestamp();
    }

    public TransactionRecord getLatestTransaction() {
        return transactionHistory.peekLatest();
    }

    private String nextTransactionId() {
        return "TX-" + sequence.incrementAndGet();
    }
}