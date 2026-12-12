package com.banka.sistem.repository;

import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.Customer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryCustomerRepository implements Repository<Customer, String> {
    private final Map<String, Customer> customersById = new HashMap<>();
    private final List<Customer> orderedCustomers = new ArrayList<>();

    @Override
    public Customer save(Customer customer) {
        if (customer == null) {
            throw new InvalidAccountOperationException("Kaydedilecek musteri nesnesi bos olamaz.");
        }
        String customerId = customer.customerId();
        if (customerId == null || customerId.isBlank()) {
            throw new InvalidAccountOperationException("Musteri ID bos olamaz.");
        }

        if (!customersById.containsKey(customerId)) {
            orderedCustomers.add(customer);
        } else {
            replaceInList(customerId, customer);
        }

        customersById.put(customerId, customer);
        return customer;
    }

    @Override
    public Optional<Customer> findById(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(customersById.get(customerId));
    }

    @Override
    public List<Customer> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(orderedCustomers));
    }

    /* ilk version
 // Ada gore (A -> Z) siralama
    public List<Customer> findAllSortedByName() {
        List<Customer> copy = new ArrayList<>(orderedCustomers);
        copy.sort(Comparator.comparing(Customer::fullName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Customer::customerId));
        return Collections.unmodifiableList(copy);
    }

    // Kayit tarihine gore siralama (en eski -> en yeni)
    public List<Customer> findAllSortedByRegisteredAt() {
        List<Customer> copy = new ArrayList<>(orderedCustomers);
        copy.sort(Comparator.comparing(Customer::registeredAt)
                .thenComparing(Customer::customerId));
        return Collections.unmodifiableList(copy);
    }*/
    
 // Ada gore (A -> Z) siralama
    public List<Customer> findAllSortedByName() {
        return orderedCustomers.stream()
                .sorted(Comparator.comparing(Customer::fullName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Customer::customerId))
                .toList();
    }

    // Kayit tarihine gore siralama (en eski -> en yeni)
    public List<Customer> findAllSortedByRegisteredAt() {
        return orderedCustomers.stream()
                .sorted(Comparator.comparing(Customer::registeredAt)
                        .thenComparing(Customer::customerId))
                .toList();
    }
    
    @Override
    public boolean existsById(String customerId) {
        return customerId != null && !customerId.isBlank() && customersById.containsKey(customerId);
    }

    @Override
    public boolean deleteById(String customerId) {
        if (customerId == null || customerId.isBlank() || !customersById.containsKey(customerId)) {
            return false;
        }
        Customer removed = customersById.remove(customerId);
        orderedCustomers.remove(removed);
        return true;
    }

    private void replaceInList(String customerId, Customer updated) {
        for (int i = 0; i < orderedCustomers.size(); i++) {
            if (customerId.equals(orderedCustomers.get(i).customerId())) {
                orderedCustomers.set(i, updated);
                return;
            }
        }
    }
}