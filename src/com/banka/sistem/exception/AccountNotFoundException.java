package com.banka.sistem.exception;

public class AccountNotFoundException extends BankException {
	public AccountNotFoundException(String message) {
        super(message);
    }

}
