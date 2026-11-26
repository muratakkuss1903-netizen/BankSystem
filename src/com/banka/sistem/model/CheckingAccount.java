package com.banka.sistem.model;

import com.banka.sistem.exception.InsufficientFundsException;
import com.banka.sistem.exception.InvalidAccountOperationException;

public class CheckingAccount extends Account {
	private final double overdraftLimit;//Ek limit tanımı
	public CheckingAccount(String accountNumber, String ownerName, double initialBalance,double overdraftLimit) {
		super(accountNumber, ownerName, initialBalance);
		if (overdraftLimit < 0) {
            throw new InvalidAccountOperationException("Ek hesap limiti negatif olamaz.");
        }
        this.overdraftLimit = overdraftLimit;
	}
	public CheckingAccount(String accountNumber,String ownerName,double initialBalance) {
		this(accountNumber, ownerName, initialBalance, 0.0);
	}
	public double getOverdraftLimit() {
        return overdraftLimit;
    }

	@Override
	public void withdraw(double amount) {
		
		validateActiveAccount();
        if (amount <= 0) {
            throw new InvalidAccountOperationException("Cekilecek tutar sifirdan buyuk olmalidir.");
        }
        double availableLimit = getBalance() + overdraftLimit;
        if (amount > availableLimit) {
            throw new InsufficientFundsException("Kullanilabilir limit asildi.");
        }
        adjustBalance(-amount);
    
	}
	@Override
	public String getSummary() {
	    return super.getSummary() + " | Ek Limit: " + overdraftLimit;
	}
	

}
