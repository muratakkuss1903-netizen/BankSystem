package com.banka.sistem.model;

import com.banka.sistem.exception.InvalidAccountOperationException;

public abstract class Account {
	
	private final String accountNumber;
	private final String ownerName;
	private double balance;
	private AccountStatus status;
       public Account(String accountNumber, String ownerName, double initialBalance) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new InvalidAccountOperationException("Hesap numarasi bos olamaz.");
        }
        if (ownerName == null || ownerName.isBlank()) {
            throw new InvalidAccountOperationException("Hesap sahibi bos olamaz.");
        }
        if (initialBalance < 0) {
            throw new InvalidAccountOperationException("Baslangic bakiyesi negatif olamaz.");
        }

        this.accountNumber = accountNumber;
        this.ownerName = ownerName;
        this.balance = initialBalance;
        this.status=AccountStatus.ACTIVE;
    }
	public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public double getBalance() {
        return balance;
    }
    public AccountStatus getStatus() {
        return status;
    }

    public boolean isActive() {
        return this.status==AccountStatus.ACTIVE;
        
    }
    public void freeze() {
        if (this.status == AccountStatus.CLOSED) {
            throw new InvalidAccountOperationException("Kapali hesap bloke edilemez.");
        }
        if (this.status == AccountStatus.FROZEN) {
            throw new InvalidAccountOperationException("Hesap zaten blokeli.");
        }
        this.status = AccountStatus.FROZEN;
    }

    public void close() {
        if (this.status == AccountStatus.CLOSED) {
            throw new InvalidAccountOperationException("Hesap zaten kapali.");
        }
        this.status = AccountStatus.CLOSED;
    }
    

    public void deposit(double amount) {
        validateActiveAccount();
        if (amount <= 0) {
            throw new InvalidAccountOperationException("Yatirilacak tutar sifirdan buyuk olmalidir.");
        }
        this.balance += amount;
    }
    
    public void deposit(double amount, String description) {//overloaded
        deposit(amount);
        if (description != null && !description.isBlank()) {
            System.out.println("[" + accountNumber + "] Yatirma (" + description + "): +" + amount);
        }
    }

    protected void validateActiveAccount() {
    	if (this.status == AccountStatus.CLOSED) {
            throw new InvalidAccountOperationException("Kapali hesap uzerinde islem yapilamaz.");
        }
        if (this.status == AccountStatus.FROZEN) {
            throw new InvalidAccountOperationException("Blokeli hesap uzerinde islem yapilamaz.");
        }
    }
    protected void adjustBalance(double delta) {
        this.balance += delta;
    }

    public String getSummary() {
    	return "Hesap: " + accountNumber +
    	           " | Sahip: " + ownerName +
    	           " | Bakiye: " + balance +
    	           " | Durum: " + status;
    }
    public abstract void withdraw(double amount);
    public void withdraw(double amount, String description) {
        withdraw(amount);
        if (description != null && !description.isBlank()) {
            System.out.println("[" + accountNumber + "] Cekim (" + description + "): -" + amount);
        }
    }
}
