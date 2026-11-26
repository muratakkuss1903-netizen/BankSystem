package com.banka.sistem.model;
import java.time.LocalDate;
public record Customer(
		
		String customerId,
        String fullName,
        String nationalId,
        String email,
        LocalDate registeredAt
		
		) {
	
	public Customer {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Musteri ID bos olamaz.");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Musteri adi soyadi bos olamaz.");
        }
        if (nationalId == null || nationalId.isBlank()) {
            throw new IllegalArgumentException("TC / Kimlik numarasi bos olamaz.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Gecerli bir e-posta adresi girilmelidir.");
        }
        if (registeredAt == null) {
            registeredAt = LocalDate.now();
        }
    }

}
