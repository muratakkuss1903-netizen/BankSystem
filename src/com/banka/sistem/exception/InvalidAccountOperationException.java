package com.banka.sistem.exception;

public class InvalidAccountOperationException extends BankException{
	public InvalidAccountOperationException(String message) {
		super(message);
	}
	public InvalidAccountOperationException(String message, Throwable cause) {
        super(message, cause);
    }

}
