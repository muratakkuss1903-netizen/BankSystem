package com.banka.sistem.app;
import com.banka.sistem.model.Account;
import com.banka.sistem.model.AccountStatus;
import com.banka.sistem.model.CheckingAccount;
import com.banka.sistem.model.SavingsAccount;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class FunctionalBankExercise {
	public static List<String> buildAccountReport(
            List<Account> accounts,
            Predicate<Account> filterRule,
            Function<Account, String> formatter,
            Supplier<List<String>> listFactory,
            Consumer<String> onEachLine) {

        List<String> resultLines = listFactory.get();

        for (Account account : accounts) {
            if (filterRule.test(account)) {
                String formatted = formatter.apply(account);
                resultLines.add(formatted);
                onEachLine.accept(formatted);
            }
        }

        return resultLines;
    }

	public static void main(String[] args) {
		// Ornek hesap listesi (kendi Account nesnelerinle degistirebilirsin)
		List<Account> sampleAccounts = List.of(
		        new SavingsAccount("TR01-1001", "Murat Akkus", 2500.0, 0.05,0),
		        new CheckingAccount("TR01-1002", "Ayse Demir", 750.0, 500.0),
		        new SavingsAccount("TR01-1003", "Mehmet Kaya", 1400.0, 0.04,0)
		);

		Supplier<String> titleSupplier = () -> "=== AKTIF VE YUKSEK BAKIYELI HESAPLAR ===";
		Supplier<List<String>> listSupplier = ArrayList::new;

		Predicate<Account> isActive = acc -> acc.getStatus() == AccountStatus.ACTIVE;
		Predicate<Account> highBalance = acc -> acc.getBalance() >= 1000.0;
		Predicate<Account> eligibleAccounts = isActive.and(highBalance);

		Function<Account, String> summaryMapper = acc ->
		        acc.getAccountNumber() + " (" + acc.getOwnerName() + ") -> " + acc.getBalance() + " TL";
		Consumer<String> consolePrinter = System.out::println;
        consolePrinter.accept(titleSupplier.get());

        List<String> reportLines = buildAccountReport(
                sampleAccounts,
                highBalance,
                summaryMapper,
                listSupplier,
                consolePrinter
        );

        System.out.println("Raporlanan kayit sayisi: " + reportLines.size());
        

	}

}
