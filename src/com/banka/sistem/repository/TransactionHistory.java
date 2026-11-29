package com.banka.sistem.repository;

import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.TransactionRecord;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

public class TransactionHistory {
    private final Deque<TransactionRecord> recentTransactions = new ArrayDeque<>();
    private final List<TransactionRecord> allTransactions = new ArrayList<>();

    public void addTransaction(TransactionRecord record) {
        if (record == null) {
            throw new InvalidAccountOperationException("Islem kaydi bos olamaz.");
        }
        recentTransactions.addFirst(record);
        allTransactions.add(record);
    }

    public TransactionRecord peekLatest() {
        return recentTransactions.peekFirst();
    }

    public List<TransactionRecord> getRecentTransactions(int limit) {
        if (limit < 0) {
            throw new InvalidAccountOperationException("Limit negatif olamaz.");
        }
        List<TransactionRecord> result = new ArrayList<>();
        int count = 0;
        for (TransactionRecord record : recentTransactions) {
            if (count >= limit) {
                break;
            }
            result.add(record);
            count++;
        }
        return Collections.unmodifiableList(result);
    }

    public List<TransactionRecord> findAllSortedByTimestamp() {
        List<TransactionRecord> sorted = new ArrayList<>(allTransactions);
        sorted.sort(Comparator.comparing(TransactionRecord::timestamp)
                .thenComparing(TransactionRecord::transactionId));
        return Collections.unmodifiableList(sorted);
    }
}