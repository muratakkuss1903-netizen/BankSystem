package com.banka.sistem.app;

import com.banka.sistem.model.Account;
import com.banka.sistem.model.CheckingAccount;
import com.banka.sistem.model.Customer;
import com.banka.sistem.model.SavingsAccount;
import com.banka.sistem.model.TransactionRecord;
import com.banka.sistem.model.TransactionType;
import com.banka.sistem.repository.InMemoryAccountRepository;
import com.banka.sistem.repository.InMemoryCustomerRepository;
import com.banka.sistem.repository.TransactionHistory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {
        InMemoryAccountRepository accountRepo = new InMemoryAccountRepository();
        InMemoryCustomerRepository customerRepo = new InMemoryCustomerRepository();
        TransactionHistory history = new TransactionHistory();

        // 1. Musteri kayitlari (farkli ad ve kayit tarihleriyle)
        Customer c1 = new Customer(
                "CUS-01", "Zeynep Kaya", "11111111111",
                "zeynep@example.com", LocalDate.of(2026, 2, 10)
        );
        Customer c2 = new Customer(
                "CUS-02", "Ali Yilmaz", "22222222222",
                "ali@example.com", LocalDate.of(2026, 1, 5)
        );
        Customer c3 = new Customer(
                "CUS-03", "Burak Demir", "33333333333",
                "burak@example.com", LocalDate.of(2026, 3, 1)
        );

        customerRepo.save(c1);
        customerRepo.save(c2);
        customerRepo.save(c3);

        // 2. Hesap kayitlari (farkli bakiye ve sahip adlariyla)
        Account acc1 = new CheckingAccount("TR01-1001", "Zeynep Kaya", 1500.0, 500.0);
        Account acc2 = new SavingsAccount("TR01-2001", "Ali Yilmaz", 9000.0, 1000.0, 15.0);
        Account acc3 = new CheckingAccount("TR01-1002", "Burak Demir", 4200.0, 1000.0);

        accountRepo.save(acc1);
        accountRepo.save(acc2);
        accountRepo.save(acc3);

        System.out.println("=== BAKIYEYE GORE SIRALI HESAPLAR (AZALAN) ===");
        accountRepo.findAllSortedByBalanceDesc()
                .forEach(a -> System.out.println(a.getSummary()));

        System.out.println("\n=== SAHIP ADINA GORE SIRALI HESAPLAR (A-Z) ===");
        accountRepo.findAllSortedByOwnerName()
                .forEach(a -> System.out.println(a.getSummary()));

        System.out.println("\n=== KAYIT TARIHINE GORE SIRALI MUSTERILER ===");
        customerRepo.findAllSortedByRegisteredAt()
                .forEach(c -> System.out.println(c.registeredAt() + " | " + c.fullName() + " (" + c.customerId() + ")"));

        System.out.println("\n=== ADA GORE SIRALI MUSTERILER ===");
        customerRepo.findAllSortedByName()
                .forEach(c -> System.out.println(c.fullName() + " (" + c.customerId() + ")"));

        // 3. Son islemler (Deque) ve zaman sirali gecmis testi
        acc2.deposit(1000.0, "Ek birikim");
        history.addTransaction(new TransactionRecord(
                "TX-01",
                acc2.getAccountNumber(),
                TransactionType.DEPOSIT,
                BigDecimal.valueOf(1000.0),
                BigDecimal.valueOf(acc2.getBalance()),
                LocalDateTime.of(2026, 11, 29, 10, 15),
                "Ek birikim"
        ));

        acc3.withdraw(700.0, "Market harcamasi");
        history.addTransaction(new TransactionRecord(
                "TX-02",
                acc3.getAccountNumber(),
                TransactionType.WITHDRAWAL,
                BigDecimal.valueOf(700.0),
                BigDecimal.valueOf(acc3.getBalance()),
                LocalDateTime.of(2026, 11, 29, 11, 40),
                "Market harcamasi"
        ));

        acc1.deposit(250.0, "Iade");
        history.addTransaction(new TransactionRecord(
                "TX-03",
                acc1.getAccountNumber(),
                TransactionType.DEPOSIT,
                BigDecimal.valueOf(250.0),
                BigDecimal.valueOf(acc1.getBalance()),
                LocalDateTime.of(2026, 11, 29, 12, 5),
                "Iade"
        ));

        System.out.println("\n=== EN SON ISLEM (PEEK) ===");
        System.out.println(history.peekLatest());

        System.out.println("\n=== SON 2 ISLEM (EN YENIDEN ESKIYE - DEQUE) ===");
        history.getRecentTransactions(2).forEach(System.out::println);

        System.out.println("\n=== TARIHE GORE SIRALI TUM ISLEMLER ===");
        history.findAllSortedByTimestamp().forEach(System.out::println);
    }
}