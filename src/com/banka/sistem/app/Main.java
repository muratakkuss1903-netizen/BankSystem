package com.banka.sistem.app;

import com.banka.sistem.exception.AccountNotFoundException;
import com.banka.sistem.exception.BankException;
import com.banka.sistem.exception.InsufficientFundsException;
import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.Account;
import com.banka.sistem.model.AccountStatus;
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
import java.util.ArrayList;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Main {

    public static void main(String[] args) {
        InMemoryAccountRepository accountRepo = new InMemoryAccountRepository();
        InMemoryCustomerRepository customerRepo = new InMemoryCustomerRepository();
        TransactionHistory history = new TransactionHistory();
        TransactionSummaryExporter exporter = new TransactionSummaryExporter();

        CustomerService customerService = new CustomerService(customerRepo);
        AccountService accountService = new AccountService(accountRepo);
        TransactionService transactionService = new TransactionService(accountService, history);

        seedInitialData(accountRepo, customerRepo);
        runConsoleMenu(scannerContext(
                accountRepo,
                customerRepo,
                history,
                exporter,
                customerService,
                accountService,
                transactionService
        ));
    }

    private record AppContext(
            Scanner scanner,
            InMemoryAccountRepository accountRepo,
            InMemoryCustomerRepository customerRepo,
            TransactionHistory history,
            TransactionSummaryExporter exporter,
            CustomerService customerService,
            AccountService accountService,
            TransactionService transactionService
    ) {}

    private static AppContext scannerContext(
            InMemoryAccountRepository accountRepo,
            InMemoryCustomerRepository customerRepo,
            TransactionHistory history,
            TransactionSummaryExporter exporter,
            CustomerService customerService,
            AccountService accountService,
            TransactionService transactionService) {
        return new AppContext(
                new Scanner(System.in),
                accountRepo,
                customerRepo,
                history,
                exporter,
                customerService,
                accountService,
                transactionService
        );
    }

    private static void runConsoleMenu(AppContext ctx) {
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Seciminiz: ");
            String choice = ctx.scanner().nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> listAccountsMenu(ctx.accountService());
                    case "2" -> handleDepositMenu(ctx.scanner(), ctx.transactionService());
                    case "3" -> handleWithdrawMenu(ctx.scanner(), ctx.transactionService());
                    case "4" -> handleTransferMenu(ctx.scanner(), ctx.transactionService());
                    case "5" -> handleInterestMenu(ctx.scanner(), ctx.accountService());
                    case "6" -> showBalanceAndStatusReport(ctx.accountService());
                    case "7" -> showRecentAndExportMenu(ctx.scanner(), ctx.transactionService(), ctx.exporter(), ctx.history());
                    case "8" -> runFullTestSuite(ctx);
                    case "0" -> {
                        running = false;
                        System.out.println("BankSystem kapatiliyor. Iyi gunler!");
                    }
                    default -> System.out.println("Gecersiz secim. Lutfen menudeki numaralardan birini girin.");
                }
            } catch (BankException ex) {
                System.out.println("[Islem Hatasi] " + ex.getMessage());
            } catch (NumberFormatException ex) {
                System.out.println("[Girdi Hatasi] Lutfen gecerli bir sayisal deger girin.");
            }
        }

        ctx.scanner().close();
    }

    private static void printMenu() {
        System.out.println("\n================ BANKSYSTEM MENU ================");
        System.out.println("1 - Hesaplari Listele (Numaraya Gore Sirali)");
        System.out.println("2 - Para Yatir");
        System.out.println("3 - Para Cek");
        System.out.println("4 - Hesaplar Arasi Transfer");
        System.out.println("5 - Aylik Faiz Isle (Vadeli Hesap)");
        System.out.println("6 - Bakiye Istatistikleri ve Durum Raporu");
        System.out.println("7 - Son Islemler ve TXT/CSV Rapor Disa Aktar");
        System.out.println("8 - Tum Haftalik Test ve Demo Senaryolarini Calistir");
        System.out.println("0 - Cikis");
        System.out.println("=================================================");
    }

    private static void listAccountsMenu(AccountService accountService) {
        System.out.println("\n=== HESAPLAR ===");
        List<Account> accounts = accountService.getAllAccountsSortedByNumber();
        if (accounts.isEmpty()) {
            System.out.println("Kayitli hesap bulunamadi.");
            return;
        }
        accounts.forEach(acc -> System.out.println(
                acc.getAccountNumber()
                        + " | " + acc.getOwnerName()
                        + " | Durum: " + formatStatusLabel(acc.getStatus())
                        + " | Bakiye: " + acc.getBalance() + " TL"
        ));
    }

    private static void handleDepositMenu(Scanner scanner, TransactionService transactionService) {
        System.out.print("Hesap numarasi: ");
        String accNo = scanner.nextLine().trim();
        System.out.print("Yatirilacak tutar: ");
        double amount = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Aciklama (opsiyonel): ");
        String desc = scanner.nextLine().trim();

        TransactionRecord tx = transactionService.deposit(accNo, amount, desc);
        System.out.println("Yatirma basarili: " + tx.shortSummary());
    }

    private static void handleWithdrawMenu(Scanner scanner, TransactionService transactionService) {
        System.out.print("Hesap numarasi: ");
        String accNo = scanner.nextLine().trim();
        System.out.print("Cekilecek tutar: ");
        double amount = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Aciklama (opsiyonel): ");
        String desc = scanner.nextLine().trim();

        TransactionRecord tx = transactionService.withdraw(accNo, amount, desc);
        System.out.println("Cekim basarili: " + tx.shortSummary());
    }

    private static void handleTransferMenu(Scanner scanner, TransactionService transactionService) {
        System.out.print("Gonderen hesap numarasi: ");
        String fromAcc = scanner.nextLine().trim();
        System.out.print("Alici hesap numarasi: ");
        String toAcc = scanner.nextLine().trim();
        System.out.print("Transfer tutari: ");
        double amount = Double.parseDouble(scanner.nextLine().trim());
        System.out.print("Aciklama (opsiyonel): ");
        String desc = scanner.nextLine().trim();

        transactionService.transfer(fromAcc, toAcc, amount, desc);
        System.out.println("Transfer islemi tamamlandi.");
    }

    private static void handleInterestMenu(Scanner scanner, AccountService accountService) {
        System.out.print("Faiz islenecek hesap numarasi: ");
        String accNo = scanner.nextLine().trim();
        accountService.applyMonthlyInterest(accNo);
        accountService.findByAccountNumber(accNo).ifPresent(acc ->
                System.out.println("Faiz islendi. Yeni bakiye: " + acc.getBalance() + " TL")
        );
    }

    private static void showBalanceAndStatusReport(AccountService accountService) {
        DoubleSummaryStatistics stats = accountService.getBalanceStatistics();
        System.out.println("\n=== BAKIYE ISTATISTIKLERI ===");
        System.out.println("Hesap sayisi: " + stats.getCount());
        System.out.println("Toplam bakiye: " + stats.getSum() + " TL");
        System.out.println("En dusuk bakiye: " + stats.getMin() + " TL");
        System.out.println("Ortalama bakiye: " + stats.getAverage() + " TL");
        System.out.println("En yuksek bakiye: " + stats.getMax() + " TL");

        System.out.println("\n=== DURUMA GORE TOPLAM BAKIYE ===");
        accountService.totalBalanceByStatus().forEach((status, total) ->
                System.out.println(formatStatusLabel(status) + " -> " + total + " TL")
        );
    }

    private static void showRecentAndExportMenu(
            Scanner scanner,
            TransactionService transactionService,
            TransactionSummaryExporter exporter,
            TransactionHistory history) {
        System.out.print("Kac son islem listelensin? (orn. 5): ");
        int limit = Integer.parseInt(scanner.nextLine().trim());

        System.out.println("\n=== SON ISLEMLER ===");
        transactionService.getRecentTransactions(limit)
                .forEach(tx -> System.out.println(" - " + tx.shortSummary()));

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

    private static String formatStatusLabel(AccountStatus status) {
        return switch (status) {
            case ACTIVE -> "Aktif (isleme acik)";
            case FROZEN -> "Blokeli (gecici kisitli)";
            case CLOSED -> "Kapali (arsiv)";
        };
    }

    private static void runFullTestSuite(AppContext ctx) {
        runRepositorySortingTests(ctx.accountRepo(), ctx.customerRepo());
        runTransactionHistoryTests(ctx.accountRepo(), ctx.history());
        runManualExceptionTests(ctx.accountRepo());
        exportChronologicalSummaryFile(ctx.exporter(), ctx.history());
        runGenericsAndWildcardTests(ctx.accountRepo(), ctx.customerRepo(), ctx.history());
        runServiceLayerIntegrationTests(ctx.customerService(), ctx.accountService(), ctx.transactionService());
        runBoundaryAndErrorScenarioTests(ctx.customerService(), ctx.accountService(), ctx.transactionService());
        runUserFriendlyErrorAndExportTests(ctx.transactionService(), ctx.exporter(), ctx.history());
        runStreamAndOptionalDemo(ctx.accountService(), ctx.transactionService());
    }

    private static void seedInitialData(
            InMemoryAccountRepository accountRepo,
            InMemoryCustomerRepository customerRepo) {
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

        Account acc1 = new CheckingAccount("TR01-1001", "Zeynep Kaya", 1500.0, 500.0);
        Account acc2 = new SavingsAccount("TR01-2001", "Ali Yilmaz", 9000.0, 1000.0, 15.0);
        Account acc3 = new CheckingAccount("TR01-1002", "Burak Demir", 4200.0, 1000.0);

        accountRepo.save(acc1);
        accountRepo.save(acc2);
        accountRepo.save(acc3);
    }

    private static void runRepositorySortingTests(
            InMemoryAccountRepository accountRepo,
            InMemoryCustomerRepository customerRepo) {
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
    }

    private static void runTransactionHistoryTests(
            InMemoryAccountRepository accountRepo,
            TransactionHistory history) {
        Account acc1 = accountRepo.findById("TR01-1001").orElseThrow();
        Account acc2 = accountRepo.findById("TR01-2001").orElseThrow();
        Account acc3 = accountRepo.findById("TR01-1002").orElseThrow();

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

    private static void runManualExceptionTests(InMemoryAccountRepository accountRepo) {
        System.out.println("\n=== ISTISNA (EXCEPTION) SENARYOLARI ===");
        Account acc1 = accountRepo.findById("TR01-1001").orElseThrow();

        try {
            String missingAccountId = "TR01-9999";
            accountRepo.findById(missingAccountId)
                    .orElseThrow(() -> new AccountNotFoundException("Hesap bulunamadi: " + missingAccountId));
        } catch (AccountNotFoundException ex) {
            System.out.println("[Yakalandi - " + ex.getClass().getSimpleName() + "] " + ex.getMessage());
        } finally {
            System.out.println("[Finally] Bulunamayan hesap kontrolu tamamlandi.");
        }

        try {
            acc1.withdraw(999999.0, "Limit asimi testi");
        } catch (InsufficientFundsException | InvalidAccountOperationException ex) {
            System.out.println("[Coklu Catch - " + ex.getClass().getSimpleName() + "] Islem reddedildi: " + ex.getMessage());
        } finally {
            System.out.println("[Finally] Cekim denemesi tamamlandi.");
        }

        try {
            acc1.deposit(-100.0, "Gecersiz tutar testi");
        } catch (InsufficientFundsException | InvalidAccountOperationException ex) {
            System.out.println("[Coklu Catch - " + ex.getClass().getSimpleName() + "] Islem reddedildi: " + ex.getMessage());
        } finally {
            System.out.println("[Finally] Yatirma denemesi tamamlandi.");
        }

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
    }

    private static void exportChronologicalSummaryFile(
            TransactionSummaryExporter exporter,
            TransactionHistory history) {
        System.out.println("\n=== ISLEM OZETI DOSYA CIKTISI ===");
        Path summaryPath = Path.of("output", "transaction-summary.txt");

        try {
            Path writtenFile = exporter.exportChronologicalSummary(history, summaryPath);
            System.out.println("Islem ozeti olusturuldu: " + writtenFile.toAbsolutePath());
        } catch (IOException ex) {
            System.out.println("[IOException] Islem ozeti dosyaya yazilamadi: " + ex.getMessage());
        }
    }

    private static void runGenericsAndWildcardTests(
            InMemoryAccountRepository accountRepo,
            InMemoryCustomerRepository customerRepo,
            TransactionHistory history) {
        printItems("MUSTERI LISTESI (<T>)", customerRepo.findAll());
        printItems("ISLEM LISTESI (<T>)", history.findAllSortedByTimestamp());

        Account acc1 = accountRepo.findById("TR01-1001").orElseThrow();
        Account acc3 = accountRepo.findById("TR01-1002").orElseThrow();

        List<String> strList = new ArrayList<>();
        List<Integer> intList = new ArrayList<>();
        System.out.println("\n[Type Erasure] Ayni runtime sinifi mi?: " + (strList.getClass() == intList.getClass()));

        @SuppressWarnings({"rawtypes", "unchecked"})
        List rawList = new ArrayList();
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

        List<CheckingAccount> checkingAccounts = new ArrayList<>();
        checkingAccounts.add((CheckingAccount) acc1);
        checkingAccounts.add((CheckingAccount) acc3);

        System.out.println("\n=== BOUNDED TYPE (<T extends Account>) VADESIZ TOPLAM BAKIYE ===");
        System.out.println("Toplam Bakiye: " + sumBalances(checkingAccounts));

        List<Account> copiedAccounts = new ArrayList<>();
        copyItems(checkingAccounts, copiedAccounts);

        System.out.println("=== PECS KOPYALANAN HESAPLAR ===");
        for (Account acc : copiedAccounts) {
            System.out.println(acc.getAccountNumber() + " -> Bakiye: " + acc.getBalance());
        }
    }

    private static void runServiceLayerIntegrationTests(
            CustomerService customerService,
            AccountService accountService,
            TransactionService transactionService) {
        System.out.println("\n=== SERVIS KATMANI TESTI ===");

        System.out.println("Musteriler (isme gore sirali):");
        customerService.getAllCustomersSortedByName()
                .forEach(c -> System.out.println(" - " + c.customerId() + " | " + c.fullName()));

        transactionService.deposit("TR01-1001", 250.0, "Ek bakiye");
        transactionService.withdraw("TR01-1002", 300.0, "Nakit cekim");
        transactionService.transfer("TR01-1001", "TR01-2001", 500.0, "Birikim aktarimi");

        accountService.applyMonthlyInterest("TR01-2001");

        System.out.println("\nGuncel Hesaplar:");
        accountService.getAllAccountsSortedByNumber()
                .forEach(a -> System.out.println(" - " + a.getAccountNumber()
                        + " | Durum: " + a.getStatus()
                        + " | Bakiye: " + a.getBalance()));

        System.out.println("\nSon Islemler:");
        transactionService.getRecentTransactions(10)
                .forEach(tx -> System.out.println(" - " + tx.transactionId()
                        + " | " + tx.accountNumber()
                        + " | " + tx.type()
                        + " | Tutar: " + tx.amount()
                        + " | BakiyeSonrasi: " + tx.balanceAfter()
                        + " | " + tx.description()));
    }

    private static void runBoundaryAndErrorScenarioTests(
            CustomerService customerService,
            AccountService accountService,
            TransactionService transactionService) {
        System.out.println("\n=== HATA VE SINIR SENARYOLARI TESTI ===");

        runErrorCase("Olmayan hesaba yatirma", () ->
                transactionService.deposit("TR99-9999", 100.0, "Olmayan hesap"));

        runErrorCase("Ayni hesaba transfer", () ->
                transactionService.transfer("TR01-1001", "TR01-1001", 50.0, "Kendine transfer"));

        runErrorCase("Limit asan cekim (TR01-1001)", () ->
                transactionService.withdraw("TR01-1001", 50000.0, "Yuksek tutar cekim"));

        runErrorCase("Negatif tutar yatirma", () ->
                transactionService.deposit("TR01-1001", -100.0, "Hatali tutar"));

        runErrorCase("Vadesiz hesaba faiz isleme", () ->
                accountService.applyMonthlyInterest("TR01-1001"));

        runErrorCase("Olmayan musteri arama", () ->
                customerService.findById("CUS-999"));
    }

    private static void runUserFriendlyErrorAndExportTests(
            TransactionService transactionService,
            TransactionSummaryExporter exporter,
            TransactionHistory history) {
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

    private static void runStreamAndOptionalDemo(
            AccountService accountService,
            TransactionService transactionService) {
        System.out.println("\n=== STREAM, OPTIONAL VE MODERN SWITCH ===");

        accountService.generateAccountReport(
                acc -> acc.getStatus() == AccountStatus.ACTIVE && acc.getBalance() >= 1000.0,
                acc -> acc.getAccountNumber() + " (" + acc.getOwnerName() + ") -> " + acc.getBalance() + " TL",
                ArrayList::new,
                System.out::println
        );

        double totalActiveBalance = accountService.getAllAccounts().stream()
                .filter(acc -> acc.getStatus() == AccountStatus.ACTIVE)
                .mapToDouble(Account::getBalance)
                .sum();
        System.out.println("Aktif hesaplar toplam bakiye: " + totalActiveBalance + " TL");

        Map<AccountStatus, List<Account>> accountsByStatus = accountService.groupAccountsByStatus();
        accountsByStatus.forEach((status, list) ->
                System.out.println(status + " -> " + list.size() + " hesap"));

        Map<AccountStatus, Double> balanceByStatus = accountService.totalBalanceByStatus();
        balanceByStatus.forEach((status, totalBalance) ->
                System.out.println(status + " toplam bakiye: " + totalBalance + " TL"));

        List<Account> sortedAccounts = accountService.getAllAccountsSortedByNumber();

        boolean hasHighBalanceAccount = sortedAccounts.stream()
                .anyMatch(acc -> acc.getBalance() >= 10000.0);

        long activeAccountCount = sortedAccounts.stream()
                .filter(acc -> acc.getStatus() == AccountStatus.ACTIVE)
                .count();

        List<String> topTwoDistinctOwners = sortedAccounts.stream()
                .map(Account::getOwnerName)
                .distinct()
                .limit(2)
                .toList();

        var firstHighBalance = sortedAccounts.stream()
                .filter(acc -> acc.getBalance() >= 1000.0)
                .findFirst();

        System.out.println("10.000 TL ustu hesap var mi?: " + hasHighBalanceAccount);
        System.out.println("Aktif hesap sayisi: " + activeAccountCount);
        System.out.println("Ilk 2 farkli sahip: " + topTwoDistinctOwners);
        firstHighBalance.ifPresent(acc -> System.out.println("Ilk yuksek bakiyeli: " + acc.getAccountNumber()));

        List<Account> batch1 = List.of(accountService.getAccountOrThrow("TR01-1001"));
        List<Account> batch2 = List.of(
                accountService.getAccountOrThrow("TR01-1002"),
                accountService.getAccountOrThrow("TR01-2001")
        );

        List<String> flattenedAccountNumbers = Stream.of(batch1, batch2)
                .flatMap(List::stream)
                .map(Account::getAccountNumber)
                .toList();
        System.out.println("Birlesik hesap numaralari: " + flattenedAccountNumbers);

        Map<Boolean, List<Account>> partitionedByBalance = sortedAccounts.stream()
                .collect(Collectors.partitioningBy(acc -> acc.getBalance() >= 3000.0));
        System.out.println("3000 TL ve uzeri: " + partitionedByBalance.get(true).size() + " hesap");
        System.out.println("3000 TL alti: " + partitionedByBalance.get(false).size() + " hesap");

        DoubleSummaryStatistics balanceStats = accountService.getBalanceStatistics();
        System.out.println("Hesap sayisi: " + balanceStats.getCount());
        System.out.println("Toplam bakiye: " + balanceStats.getSum());
        System.out.println("En dusuk bakiye: " + balanceStats.getMin());
        System.out.println("Ortalama bakiye: " + balanceStats.getAverage());
        System.out.println("En yuksek bakiye: " + balanceStats.getMax());

        transactionService.getAllSortedByTimestamp().stream()
                .map(TransactionRecord::shortSummary)
                .forEach(System.out::println);

        accountService.findByAccountNumber("TR01-1001")
                .ifPresent(acc -> System.out.println("Bulunan hesap sahibi: " + acc.getOwnerName()));

        String ownerInfo = accountService.findByAccountNumber("TR01-9999")
                .map(Account::getOwnerName)
                .orElse("Kayit bulunamadi");
        System.out.println("Sorgu sonucu: " + ownerInfo);

        Account checkedAccount = accountService.findByAccountNumber("TR01-2001")
                .orElseThrow(() -> new AccountNotFoundException("Hesap bulunamadi"));
        System.out.println("Dogrulanan bakiye: " + checkedAccount.getBalance());

        AccountStatus statusToCheck = accountService.getAccountOrThrow("TR01-1001").getStatus();
        System.out.println("Hesap durum aciklamasi: " + formatStatusLabel(statusToCheck));
    }

    private static void runErrorCase(String label, Runnable action) {
        try {
            action.run();
            System.out.println(" [BEKLENMEYEN DURUM] " + label + " hata firlatmadi!");
        } catch (RuntimeException ex) {
            System.out.println(" [OK] " + label + " -> "
                    + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }
    }

    private static <T> void printItems(String title, List<T> items) {
        System.out.println("\n=== " + title + " ===");
        if (items == null || items.isEmpty()) {
            System.out.println("Kayit bulunamadi.");
            return;
        }
        for (T item : items) {
            System.out.println(item);
        }
    }

    private static <T extends Account> double sumBalances(List<T> accounts) {
        if (accounts == null) {
            return 0.0;
        }
        return accounts.stream()
                .mapToDouble(Account::getBalance)
                .sum();
    }

    private static <T> void copyItems(
            List<? extends T> source,
            List<? super T> destination) {
        if (source == null || destination == null) {
            return;
        }
        destination.addAll(source);
    }
}