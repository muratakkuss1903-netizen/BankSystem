package com.banka.sistem.repository;

import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.Account;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryAccountRepository implements Repository<Account, String> {
    private final Map<String, Account> accountsByNumber = new HashMap<>();
    private final List<Account> orderedAccounts = new ArrayList<>();

    @Override
    public Account save(Account account) {
        if (account == null) {
            throw new InvalidAccountOperationException("Kaydedilecek hesap nesnesi bos olamaz.");
        }
        String accountNumber = account.getAccountNumber();
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidAccountOperationException("Hesap numarasi bos olamaz.");
        }

        if (!accountsByNumber.containsKey(accountNumber)) {
            orderedAccounts.add(account);
        } else {
            replaceInList(accountNumber, account);
        }

        accountsByNumber.put(accountNumber, account);
        return account;
    }

    @Override
    public Optional<Account> findById(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(accountsByNumber.get(accountNumber));
    }

    @Override
    public List<Account> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(orderedAccounts));
    }
    
    /* ilk version
 // Bakiyeye gore buyukten kucuge siralama
    public List<Account> findAllSortedByBalanceDesc() {
        List<Account> copy = new ArrayList<>(orderedAccounts);
        copy.sort(Comparator.comparingDouble(Account::getBalance)
                .reversed()
                .thenComparing(Account::getAccountNumber));
        return Collections.unmodifiableList(copy);
    }

    // Hesap sahibinin adina gore (A -> Z) siralama
    public List<Account> findAllSortedByOwnerName() {
        List<Account> copy = new ArrayList<>(orderedAccounts);
        copy.sort(Comparator.comparing(Account::getOwnerName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Account::getAccountNumber));
        return Collections.unmodifiableList(copy);
    }*/
    
 // Bakiyeye gore buyukten kucuge siralama
    public List<Account> findAllSortedByBalanceDesc() {
        return orderedAccounts.stream()
                .sorted(Comparator.comparingDouble(Account::getBalance)
                        .reversed()
                        .thenComparing(Account::getAccountNumber))
                .toList();
    }

    // Hesap sahibinin adina gore (A -> Z) siralama
    public List<Account> findAllSortedByOwnerName() {
        return orderedAccounts.stream()
                .sorted(Comparator.comparing(Account::getOwnerName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Account::getAccountNumber))
                .toList();
    }
    
    @Override
    public boolean existsById(String accountNumber) {
        return accountNumber != null && !accountNumber.isBlank() && accountsByNumber.containsKey(accountNumber);
    }

    @Override
    public boolean deleteById(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank() || !accountsByNumber.containsKey(accountNumber)) {
            return false;
        }
        Account removed = accountsByNumber.remove(accountNumber);
        orderedAccounts.remove(removed);
        return true;
    }

    private void replaceInList(String accountNumber, Account updated) {
        for (int i = 0; i < orderedAccounts.size(); i++) {
            if (accountNumber.equals(orderedAccounts.get(i).getAccountNumber())) {
                orderedAccounts.set(i, updated);
                return;
            }
        }
    }
}