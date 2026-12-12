package com.banka.sistem.model;

import com.banka.sistem.exception.InsufficientFundsException;
import com.banka.sistem.exception.InvalidAccountOperationException;

public class SavingsAccount extends Account implements InterestBearing {
	private final double minimumBalance;
	private final double annualInterestRate;
	public SavingsAccount(String accountNumber, String ownerName, double initialBalance,double minimumBalance,double annualInterestRate) {
		super(accountNumber, ownerName, initialBalance);
		if(minimumBalance<0) {
			throw new InvalidAccountOperationException("Minumum Bakiye Negatif Olamaz");
		}
		if (initialBalance < minimumBalance) {
            throw new InsufficientFundsException("Baslangic bakiyesi minimum bakiyeden az olamaz.");
        }
		if (annualInterestRate < 0) {
            throw new InvalidAccountOperationException("Yillik faiz orani negatif olamaz.");
        }
        this.minimumBalance = minimumBalance;
        this.annualInterestRate=annualInterestRate;
	}
	public double getMinimumBalance() {
        return minimumBalance;
    }
	public double getAnnualInterestRate() {
        return annualInterestRate;
    }
	@Override
	public void withdraw(double amount) {
		validateActiveAccount();
        if (amount <= 0) {
            throw new InvalidAccountOperationException("Cekilecek tutar sifirdan buyuk olmalidir.");
        }
        if (getBalance() - amount < minimumBalance) {
            throw new InsufficientFundsException("Minimum bakiye("  +minimumBalance+ " ) sinirinin altina inilemez.");
        }
        adjustBalance(-amount);
		
	}
	@Override
    public String getSummary() {
        return super.getSummary() +
               " | Min Bakiye: " + minimumBalance +
               " | Yillik Faiz: %" + annualInterestRate;
    }
	@Override
	public double calculateMonthlyInterest() {
		return getBalance() * (annualInterestRate / 100.0) / 12.0;
	}
	@Override
	public void applyMonthlyInterest() {
		validateActiveAccount();
		double interest = calculateMonthlyInterest();
		double roundedInterest = Math.round(interest * 100.0) / 100.0;
		if (roundedInterest > 0) {
			deposit(roundedInterest);
		}
        
       
		
	}
	@Override
	public String getInterestInfo() {
    	return "Yıllık Faiz Oranı: "+(calculateMonthlyInterest()*12 ) +"Aylık Faiz Oranı: "+ calculateMonthlyInterest();
    }

}
