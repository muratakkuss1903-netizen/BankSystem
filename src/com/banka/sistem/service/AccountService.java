package com.banka.sistem.service;

import com.banka.sistem.exception.AccountNotFoundException;
import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.Account;
import com.banka.sistem.model.AccountStatus;
import com.banka.sistem.model.InterestBearing;
import com.banka.sistem.repository.Repository;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class AccountService {

    private final Repository<Account, String> accountRepository;

    public AccountService(Repository<Account, String> accountRepository) {
        this.accountRepository = Objects.requireNonNull(
                accountRepository, "Hesap deposu (repository) bos olamaz."
        );
    }
/*
 FunctionalBankExercise içindeki raporlama mantığını AccountService içine yeniden kullanılabilir 
 bir yardımcı metot olarak taşıyalım. Böylece filtreleme kuralını (Predicate),
  satır formatını (Function),
   hedef koleksiyonu (Supplier) ve çıktı/log davranışını (Consumer) çağıran taraf esnekçe verebilir.*/
 /*   public <R extends Collection<String>> R generateAccountReport(
            Predicate<Account> filter,
            Function<Account, String> formatter,
            Supplier<R> collectionSupplier,
            Consumer<String> onMatch) {

        R results = collectionSupplier.get();

        for (Account account : accountRepository.findAll()) {
            if (filter.test(account)) {
                String line = formatter.apply(account);
                results.add(line);
                onMatch.accept(line);
            }
        }

        return results;
    }*/
    public <R extends Collection<String>> R generateAccountReport(
            Predicate<Account> filter,
            Function<Account, String> formatter,
            Supplier<R> collectionSupplier,
            Consumer<String> onMatch) {

        Objects.requireNonNull(filter, "Filtre kurali bos olamaz.");
        Objects.requireNonNull(formatter, "Bicimlendirici bos olamaz.");
        Objects.requireNonNull(collectionSupplier, "Koleksiyon ureticisi bos olamaz.");
        Objects.requireNonNull(onMatch, "Eslesme aksiyonu bos olamaz.");

        return accountRepository.findAll().stream()
                .filter(filter)
                .map(formatter)
                .peek(onMatch)
                .collect(Collectors.toCollection(collectionSupplier));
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
/*İlk hali
    public Account getAccountOrThrow(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidAccountOperationException("Hesap numarasi bos olamaz.");
        }
        return accountRepository.findById(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Hesap bulunamadi: " + accountNumber
                ));
    }*/
    
    //Yeni hali
    public Account getAccountOrThrow(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidAccountOperationException("Hesap numarasi bos olamaz.");
        }
        String normalizedNumber = accountNumber.trim();
        return accountRepository.findById(normalizedNumber)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Hesap bulunamadi: " + normalizedNumber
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
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }
    public Optional<Account> findByAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            return Optional.empty();
        }
        return accountRepository.findById(accountNumber.trim());
    }

    public DoubleSummaryStatistics getBalanceStatistics() {
        return accountRepository.findAll().stream()
                .collect(Collectors.summarizingDouble(Account::getBalance));
    }

    public Map<AccountStatus, List<Account>> groupAccountsByStatus() {
        return accountRepository.findAll().stream()
                .collect(Collectors.groupingBy(Account::getStatus));
    }

    public Map<AccountStatus, Double> totalBalanceByStatus() {
        return accountRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Account::getStatus,
                        Collectors.summingDouble(Account::getBalance)
                ));
    }
}
