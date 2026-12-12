package com.banka.sistem.service;

import com.banka.sistem.exception.AccountNotFoundException;
import com.banka.sistem.exception.InvalidAccountOperationException;
import com.banka.sistem.model.Customer;
import com.banka.sistem.repository.Repository;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class CustomerService {

    private final Repository<Customer, String> customerRepository;

    public CustomerService(Repository<Customer, String> customerRepository) {
        this.customerRepository = Objects.requireNonNull(
                customerRepository, "Musteri deposu (repository) bos olamaz."
        );
    }

    public Customer registerCustomer(Customer customer) {
        if (customer == null) {
            throw new InvalidAccountOperationException("Kaydedilecek musteri bos olamaz.");
        }
        return customerRepository.save(customer);
    }
/* ilk hali
    public Customer findById(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new InvalidAccountOperationException("Musteri ID bos olamaz.");
        }
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new InvalidAccountOperationException(
                        "Musteri bulunamadi: " + customerId
                ));
    }*/
    
    //yeni version
    public Customer findById(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            throw new InvalidAccountOperationException("Musteri ID bos olamaz.");
        }
        String normalizedId = customerId.trim();
        return customerRepository.findById(normalizedId)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Musteri bulunamadi: " + normalizedId
                ));
    }

    public List<Customer> getAllCustomersSortedByName() {
        return customerRepository.findAll().stream()
                .sorted(Comparator.comparing(Customer::fullName, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Customer::customerId))
                .toList();
    }
}