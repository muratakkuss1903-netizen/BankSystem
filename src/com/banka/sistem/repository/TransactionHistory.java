package com.banka.sistem.repository;

import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.TransactionRecord;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class TransactionHistory implements Repository<TransactionRecord, String> {
    private final Map<String, TransactionRecord> transactionsById = new HashMap<>();
    private final Deque<TransactionRecord> recentTransactions = new ArrayDeque<>();
    private final List<TransactionRecord> allTransactions = new ArrayList<>();

    @Override
    public TransactionRecord save(TransactionRecord record) {
        if (record == null) {
            throw new InvalidAccountOperationException("Islem kaydi bos olamaz.");
        }
        String txId = record.transactionId();
        if (txId == null || txId.isBlank()) {
            throw new InvalidAccountOperationException("Islem ID bos olamaz.");
        }

        if (!transactionsById.containsKey(txId)) {
            recentTransactions.addFirst(record);
            allTransactions.add(record);
        } else {
            replaceInList(txId, record);
            replaceInDeque(txId, record);
        }

        transactionsById.put(txId, record);
        return record;
    }

    public void addTransaction(TransactionRecord record) {
        save(record);
    }

    @Override
    public Optional<TransactionRecord> findById(String transactionId) {
        if (transactionId == null || transactionId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(transactionsById.get(transactionId));
    }

    @Override
    public List<TransactionRecord> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(allTransactions));
    }

    @Override
    public boolean existsById(String transactionId) {
        return transactionId != null && !transactionId.isBlank() && transactionsById.containsKey(transactionId);
    }

    @Override
    public boolean deleteById(String transactionId) {
        if (transactionId == null || transactionId.isBlank() || !transactionsById.containsKey(transactionId)) {
            return false;
        }
        TransactionRecord removed = transactionsById.remove(transactionId);
        allTransactions.remove(removed);
        recentTransactions.remove(removed);
        return true;
    }

    public TransactionRecord peekLatest() {
        return recentTransactions.peekFirst();
    }

    
    /* ilk version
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
    }*/
    
    //yeni version
    public List<TransactionRecord> getRecentTransactions(int limit) {
        if (limit < 0) {
            throw new InvalidAccountOperationException("Limit negatif olamaz.");
        }
        return recentTransactions.stream()
                .limit(limit)
                .toList();
    }

    public List<TransactionRecord> findAllSortedByTimestamp() {
        return allTransactions.stream()
                .sorted(Comparator.comparing(TransactionRecord::timestamp)
                        .thenComparing(TransactionRecord::transactionId))
                .toList();
    }

    private void replaceInList(String txId, TransactionRecord updated) {
        for (int i = 0; i < allTransactions.size(); i++) {
            if (txId.equals(allTransactions.get(i).transactionId())) {
                allTransactions.set(i, updated);
                return;
            }
        }
    }

    private void replaceInDeque(String txId, TransactionRecord updated) {
        List<TransactionRecord> temp = new ArrayList<>(recentTransactions);
        for (int i = 0; i < temp.size(); i++) {
            if (txId.equals(temp.get(i).transactionId())) {
                temp.set(i, updated);
                break;
            }
        }
        recentTransactions.clear();
        for (TransactionRecord item : temp) {
            recentTransactions.addLast(item);
        }
    }
}