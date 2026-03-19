package com.codility;

import com.codility.exception.NoActiveTransactionException;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

class DatabaseSimulator {
	private static final class Transaction {
		private final Map<String, String> changes = new HashMap<>();
	}

	private final Map<String, String> committedData = new HashMap<>();
	private final Deque<Transaction> txStack = new ArrayDeque<>();

	public DatabaseSimulator() {
	}

	public void begin() throws Exception {
		txStack.push(new Transaction());
	}

	public String get(String key) throws Exception {
		// Allowed without an active transaction; return from committed storage.
		for (Transaction tx : txStack) {
			String value = tx.changes.get(key);
			if (value != null || tx.changes.containsKey(key)) {
				return value;
			}
		}
		return committedData.get(key);
	}

	public void set(String key, String value) throws Exception {
		Transaction tx = requireActiveTransaction();
		tx.changes.put(key, value);
	}

	public Integer count() throws Exception {
		// Allowed without an active transaction; count permanently committed keys only.
		return committedData.size();
	}

	public void commit() throws Exception {
		requireActiveTransaction();

		// Merge changes from bottom (oldest) to top (newest) so inner transactions override.
		Object[] txs = txStack.toArray();
		for (int i = txs.length - 1; i >= 0; i--) {
			Transaction tx = (Transaction) txs[i];
			for (Map.Entry<String, String> e : tx.changes.entrySet()) {
				committedData.put(e.getKey(), e.getValue());
			}
		}
		txStack.clear();
	}

	public void rollback() throws Exception {
		requireActiveTransaction();
		txStack.pop();
	}

	private Transaction requireActiveTransaction() {
		if (txStack.isEmpty()) {
			throw new NoActiveTransactionException();
		}
		// Because we just checked `isEmpty()`, `peek()` cannot be null.
		return txStack.peek();
	}
}

