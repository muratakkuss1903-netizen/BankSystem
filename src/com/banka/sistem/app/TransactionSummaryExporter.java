package com.banka.sistem.app;

import com.banka.sistem.model.TransactionRecord;
import com.banka.sistem.repository.TransactionHistory;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class TransactionSummaryExporter {

    public Path exportChronologicalSummary(TransactionHistory history, Path targetFile) throws IOException {
        validateAndPrepareTarget(history, targetFile);
        List<TransactionRecord> records = history.findAllSortedByTimestamp();

        try (BufferedWriter writer = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
            writer.write("=== ISLEM OZETI RAPORU ===");
            writer.newLine();
            writer.write("Toplam Islem Sayisi: " + records.size());
            writer.newLine();
            writer.write("----------------------------");
            writer.newLine();

            for (TransactionRecord record : records) {
                writer.write(record.toString());
                writer.newLine();
            }
        }

        return targetFile;
    }

    public Path exportAsCsv(TransactionHistory history, Path targetFile) throws IOException {
        validateAndPrepareTarget(history, targetFile);
        List<TransactionRecord> records = history.findAllSortedByTimestamp();

        try (BufferedWriter writer = Files.newBufferedWriter(targetFile, StandardCharsets.UTF_8)) {
            writer.write("transactionId;accountNumber;type;amount;balanceAfter;timestamp;description");
            writer.newLine();

            for (TransactionRecord record : records) {
                String line = String.join(";",
                        escapeCsv(record.transactionId()),
                        escapeCsv(record.accountNumber()),
                        escapeCsv(String.valueOf(record.type())),
                        escapeCsv(String.valueOf(record.amount())),
                        escapeCsv(String.valueOf(record.balanceAfter())),
                        escapeCsv(String.valueOf(record.timestamp())),
                        escapeCsv(record.description())
                );
                writer.write(line);
                writer.newLine();
            }
        }

        return targetFile;
    }

    private void validateAndPrepareTarget(TransactionHistory history, Path targetFile) throws IOException {
        if (history == null) {
            throw new IllegalArgumentException("TransactionHistory null olamaz.");
        }
        if (targetFile == null) {
            throw new IllegalArgumentException("Hedef dosya yolu null olamaz.");
        }

        Path parent = targetFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(";") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}