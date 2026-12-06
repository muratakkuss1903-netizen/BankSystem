package com.banka.sistem.service;

import com.banka.sistem.exception.AccountNotFoundException;
import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.Account;
import com.banka.sistem.model.InterestBearing;
import com.banka.sistem.repository.Repository;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class AccountService {

    private final Repository<Account, String> accountRepository;

    public AccountService(Repository<Account, String> accountRepository) {
        this.accountRepository = Objects.requireNonNull(
                accountRepository, "Hesap deposu (repository) bos olamaz."
        );
    }

    public Account openAccount(Account account) {
        if (account == null) {
            throw new InvalidAccountOperationException("Acilacak hesap bos olamaz.");
        }
        if (accountRepository.existsById(account.getAccountNumber())) {
            throw new InvalidAccountOperationException(
                    "Bu hesap numarasi zaten kayitli: " + account.getAccountNumber()
            );
        }
        return accountRepository.save(account);
    }

    public Account getAccountOrThrow(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidAccountOperationException("Hesap numarasi bos olamaz.");
        }
        return accountRepository.findById(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Hesap bulunamadi: " + accountNumber
                ));
    }

    public void deposit(String accountNumber, double amount) {
        Account account = getAccountOrThrow(accountNumber);
        account.deposit(amount);
        accountRepository.save(account);
    }

    public void withdraw(String accountNumber, double amount) {
        Account account = getAccountOrThrow(accountNumber);
        account.withdraw(amount);
        accountRepository.save(account);
    }

    public void freezeAccount(String accountNumber) {
        Account account = getAccountOrThrow(accountNumber);
        account.freeze();
        accountRepository.save(account);
    }

    public void closeAccount(String accountNumber) {
        Account account = getAccountOrThrow(accountNumber);
        account.close();
        accountRepository.save(account);
    }

    public void applyMonthlyInterest(String accountNumber) {
        Account account = getAccountOrThrow(accountNumber);
        if (!(account instanceof InterestBearing interestAccount)) {
            throw new InvalidAccountOperationException(
                    "Bu hesap faiz islemi desteklemiyor: " + accountNumber
            );
        }
        interestAccount.applyMonthlyInterest();
        accountRepository.save(account);
    }

    public List<Account> getAllAccountsSortedByNumber() {
        return accountRepository.findAll().stream()
                .sorted(Comparator.comparing(Account::getAccountNumber))
                .toList();
    }
}