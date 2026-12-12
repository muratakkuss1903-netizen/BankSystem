package com.banka.sistem.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionRecord
(       String transactionId,
        String accountNumber,
        TransactionType type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        LocalDateTime timestamp,
        String description
		) 
{
	public String shortSummary() {
	    return transactionId + " [" + type + "] " + accountNumber + " -> " + amount + " (Bakiye: " + balanceAfter + ")";
	}
}
