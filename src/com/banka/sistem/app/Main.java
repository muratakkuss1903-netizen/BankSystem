package com.banka.sistem.app;

import com.banka.sistem.exception.AccountNotFoundException;
import com.banka.sistem.exception.BankException;
import com.banka.sistem.exception.InsufficientFundsException;
import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.Account;
import com.banka.sistem.model.CheckingAccount;
import com.banka.sistem.model.Customer;
import com.banka.sistem.model.SavingsAccount;
import com.banka.sistem.model.TransactionRecord;
import com.banka.sistem.model.TransactionType;
import com.banka.sistem.repository.InMemoryAccountRepository;
import com.banka.sistem.repository.InMemoryCustomerRepository;
import com.banka.sistem.repository.TransactionHistory;
import com.banka.sistem.service.AccountService;
import com.banka.sistem.service.CustomerService;
import com.banka.sistem.service.TransactionService;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Main {
	private static void runErrorCase(String label, Runnable action) {
        try {
            action.run();
            System.out.println(" [BEKLENMEYEN DURUM] " + label + " hata firlatmadi!");
        } catch (RuntimeException ex) {
            System.out.println(" [OK] " + label + " -> "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }
	private static <T> void printItems(String title, java.util.List<T> items) {
        System.out.println("\n=== " + title + " ===");
        if (items == null || items.isEmpty()) {
            System.out.println("Kayit bulunamadi.");
            return;
        }
        for (T item : items) {
            System.out.println(item);
        }
    }
	private static <T extends Account> double sumBalances(java.util.List<T> accounts) {
        double total = 0.0;
        if (accounts == null) {
            return total;
        }
        for (T account : accounts) {
            total += account.getBalance();
        }
        return total;
    }

    private static <T> void copyItems(
            java.util.List<? extends T> source,
            java.util.List<? super T> destination) {
        if (source == null || destination == null) {
            return;
        }
        for (T item : source) {
            destination.add(item);
        }
    }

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
        
     // 4. Exception denemeleri (yapiyi bozmadan Main uzerinde test)
        System.out.println("\n=== ISTISNA (EXCEPTION) SENARYOLARI ===");

        // A) Bulunamayan hesap senaryosu
        try {
            String missingAccountId = "TR01-9999";
            accountRepo.findById(missingAccountId)
                    .orElseThrow(() -> new AccountNotFoundException("Hesap bulunamadi: " + missingAccountId));
        } catch (AccountNotFoundException ex) {
            System.out.println("[Yakalandi - " + ex.getClass().getSimpleName() + "] " + ex.getMessage());
        } finally {
            System.out.println("[Finally] Bulunamayan hesap kontrolu tamamlandi.");
        }

        // B) Coklu catch (InsufficientFundsException | InvalidAccountOperationException)
        try {
            // acc1 bakiyesinin uzerinde cekim deneyerek InsufficientFundsException tetikleyelim
            acc1.withdraw(999999.0, "Limit asimi testi");
        } catch (InsufficientFundsException | InvalidAccountOperationException ex) {
            System.out.println("[Coklu Catch - " + ex.getClass().getSimpleName() + "] Islem reddedildi: " + ex.getMessage());
        } finally {
            System.out.println("[Finally] Cekim denemesi tamamlandi.");
        }

        try {
            // Negatif tutar deneyerek InvalidAccountOperationException tetikleyelim
            acc1.deposit(-100.0, "Gecersiz tutar testi");
        } catch (InsufficientFundsException | InvalidAccountOperationException ex) {
            System.out.println("[Coklu Catch - " + ex.getClass().getSimpleName() + "] Islem reddedildi: " + ex.getMessage());
        } finally {
            System.out.println("[Finally] Yatirma denemesi tamamlandi.");
        }
     // C) Hata sarmalama (Exception Chaining / cause) testi
        String rawAmountInput = "125.50TL";
        try {
            try {
                Double.parseDouble(rawAmountInput);
            } catch (NumberFormatException nfe) {
                throw new InvalidAccountOperationException(
                        "Gecersiz tutar formati girildi: " + rawAmountInput,
                        nfe
                );
            }
        } catch (InvalidAccountOperationException ex) {
            System.out.println("[Sarmalanmis Hata] Mesaj: " + ex.getMessage());
            System.out.println("[Kok Neden - getCause()] Tur: " + ex.getCause().getClass().getSimpleName());
            System.out.println("[Kok Neden - getCause()] Mesaj: " + ex.getCause().getMessage());
        } finally {
            System.out.println("[Finally] Hata sarmalama testi tamamlandi.");
        }
     // 5. Dosya / I/O ve try-with-resources ile islem ozeti cikarma
        System.out.println("\n=== ISLEM OZETI DOSYA CIKTISI ===");
        TransactionSummaryExporter exporter = new TransactionSummaryExporter();
        Path summaryPath = Path.of("output", "transaction-summary.txt");

        try {
            Path writtenFile = exporter.exportChronologicalSummary(history, summaryPath);
            System.out.println("Islem ozeti olusturuldu: " + writtenFile.toAbsolutePath());
        } catch (IOException ex) {
            System.out.println("[IOException] Islem ozeti dosyaya yazilamadi: " + ex.getMessage());
        }
        
     // Generics (<T> metot, Type Erasure ve Raw Type gozlemi)
        printItems("MUSTERI LISTESI (<T>)", customerRepo.findAll());
        printItems("ISLEM LISTESI (<T>)", history.findAllSortedByTimestamp());

        java.util.List<String> strList = new java.util.ArrayList<>();
        java.util.List<Integer> intList = new java.util.ArrayList<>();
        System.out.println("\n[Type Erasure] Ayni runtime sinifi mi?: " + (strList.getClass() == intList.getClass()));

        @SuppressWarnings({ "rawtypes", "unchecked" })
        java.util.List rawList = new java.util.ArrayList();
        rawList.add(acc1);
        rawList.add("YANLIS_TUR");

        try {
            for (Object o : rawList) {
                Account a = (Account) o;
                System.out.println("[Raw Type] Hesap: " + a.getAccountNumber());
            }
        } catch (ClassCastException ex) {
            System.out.println("[Raw Type Hatasi Yakalandi - ClassCastException] " + ex.getMessage());
        }
     // 7. Bounded Type Parameter (<T extends Account>) ve Wildcards (PECS)
        java.util.List<CheckingAccount> checkingAccounts = new java.util.ArrayList<>();
        checkingAccounts.add((CheckingAccount) acc1);
        checkingAccounts.add((CheckingAccount) acc3);

        System.out.println("\n=== BOUNDED TYPE (<T extends Account>) VADESIZ TOPLAM BAKIYE ===");
        System.out.println("Toplam Bakiye: " + sumBalances(checkingAccounts));

        // PECS: source (? extends Account) uretici, destination (? super Account) tuketici
        java.util.List<Account> copiedAccounts = new java.util.ArrayList<>();
        copyItems(checkingAccounts, copiedAccounts);

        System.out.println("=== PECS KOPYALANAN HESAPLAR ===");
        for (Account acc : copiedAccounts) {
            System.out.println(acc.getAccountNumber() + " -> Bakiye: " + acc.getBalance());
        }
     // Servis Katmani Entegrasyon Testi
        CustomerService customerService = new CustomerService(customerRepo);
        AccountService accountService = new AccountService(accountRepo);
        TransactionService transactionService = new TransactionService(accountService, history);

        System.out.println("\n=== SERVIS KATMANI TESTI ===");

        // 1. Musteri servisi kontrolu
        System.out.println("Musteriler (isme gore sirali):");
        customerService.getAllCustomersSortedByName()
                .forEach(c -> System.out.println(" - " + c.customerId() + " | " + c.fullName()));

        // 2. Islem servisi (yatirma, cekme, transfer) + TransactionRecord kaydi
        transactionService.deposit("TR01-1001", 250.0, "Ek bakiye");
        transactionService.withdraw("TR01-1002", 300.0, "Nakit cekim");
        transactionService.transfer("TR01-1001", "TR01-2001", 500.0, "Birikim aktarimi");

        // 3. Hesap servisi (faiz isleme + guncel durum)
        accountService.applyMonthlyInterest("TR01-2001");

        System.out.println("\nGuncel Hesaplar:");
        accountService.getAllAccountsSortedByNumber()
                .forEach(a -> System.out.println(" - " + a.getAccountNumber()
                        + " | Durum: " + a.getStatus()
                        + " | Bakiye: " + a.getBalance()));

        // 4. Islem gecmisi kontrolu
        System.out.println("\nSon Islemler:");
        transactionService.getRecentTransactions(10)
                .forEach(tx -> System.out.println(" - " + tx.transactionId()
                        + " | " + tx.accountNumber()
                        + " | " + tx.type()
                        + " | Tutar: " + tx.amount()
                        + " | BakiyeSonrasi: " + tx.balanceAfter()
                        + " | " + tx.description()));
     // 9. Hata ve Sinir Senaryolari Testi
        System.out.println("\n=== HATA VE SINIR SENARYOLARI TESTI ===");

        // A) Olmayan hesap -> AccountNotFoundException
        runErrorCase("Olmayan hesaba yatirma", () ->
                transactionService.deposit("TR99-9999", 100.0, "Olmayan hesap"));

        // B) Ayni hesaba transfer -> InvalidAccountOperationException
        runErrorCase("Ayni hesaba transfer", () ->
                transactionService.transfer("TR01-1001", "TR01-1001", 50.0, "Kendine transfer"));

        // C) Yetersiz bakiye / limit asimi -> InsufficientFundsException
        runErrorCase("Limit asan cekim (TR01-1001)", () ->
                transactionService.withdraw("TR01-1001", 50000.0, "Yuksek tutar cekim"));

        // D) Negatif veya sifir tutar -> InvalidAccountOperationException
        runErrorCase("Negatif tutar yatirma", () ->
                transactionService.deposit("TR01-1001", -100.0, "Hatali tutar"));

        // E) Faiz desteklemeyen hesaba (CheckingAccount) faiz -> InvalidAccountOperationException
        runErrorCase("Vadesiz hesaba faiz isleme", () ->
                accountService.applyMonthlyInterest("TR01-1001"));

        // F) Olmayan musteri sorgulama -> InvalidAccountOperationException
        runErrorCase("Olmayan musteri arama", () ->
                customerService.findById("CUS-999"));
        
     // 10. Kullanici Dostu Hata Yakalama ve Rapor Disa Aktarimi (3. Hafta - Pazar)
        System.out.println("\n=== KULLANICI DOSTU HATA YAKALAMA & RAPOR AKTARIMI ===");

        String[] testAccounts = {"TR01-1001", "TR99-9999"};
        for (String accNo : testAccounts) {
            try {
                transactionService.withdraw(accNo, 50.0, "Guvenli cekim testi");
                System.out.println("Islem basarili -> Hesap: " + accNo);
            } catch (BankException ex) {
                System.out.println("Islem reddedildi [" + accNo + "]: " + ex.getMessage());
            }
        }

        // Uygulama hata almis olsa bile akisa devam eder ve rapor uretir
      exporter = new TransactionSummaryExporter();
        Path txtReport = Path.of("output", "islem-ozeti.txt");
        Path csvReport = Path.of("output", "islem-ozeti.csv");

        try {
            Path savedTxt = exporter.exportChronologicalSummary(history, txtReport);
            Path savedCsv = exporter.exportAsCsv(history, csvReport);
            System.out.println("TXT raporu olusturuldu: " + savedTxt.toAbsolutePath());
            System.out.println("CSV raporu olusturuldu: " + savedCsv.toAbsolutePath());
        } catch (IOException ex) {
            System.out.println("Rapor yazilirken dosya hatasi olustu: " + ex.getMessage());
        }
    }
}