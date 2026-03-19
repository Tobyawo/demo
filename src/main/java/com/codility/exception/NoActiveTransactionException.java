package com.codility.exception;

/**
 * Indicates that a transaction-dependent operation was invoked without an active transaction.
 */
public class NoActiveTransactionException extends RuntimeException {
	public NoActiveTransactionException() {
		super("No active transaction");
	}
}

