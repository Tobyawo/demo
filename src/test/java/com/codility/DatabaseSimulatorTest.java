package com.codility;

import com.codility.exception.NoActiveTransactionException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseSimulatorTest {
	@Test
	void noActiveTransaction_getAndCount() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();
		assertNull(db.get("a"));
		assertEquals(0, db.count());
	}

	@Test
	void noActiveTransaction_setCommitRollbackThrow() {
		DatabaseSimulator db = new DatabaseSimulator();
		assertThrows(NoActiveTransactionException.class, () -> db.set("a", "A"));
		assertThrows(NoActiveTransactionException.class, db::commit);
		assertThrows(NoActiveTransactionException.class, db::rollback);
	}

	@Test
	void getSeesUncommittedChangesButCountStaysCommittedOnly() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();

		db.begin();
		db.set("a", "A");
		assertEquals("A", db.get("a"));
		assertEquals(0, db.count()); // not committed yet

		db.rollback();
		assertNull(db.get("a"));
		assertEquals(0, db.count());
	}

	@Test
	void getFallsBackToCommittedWhenKeyNotTouchedInActiveTransactions() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();

		db.begin();
		db.set("a", "A");
		db.commit();

		db.begin();
		assertEquals("A", db.get("a"));
		assertNull(db.get("b")); // not touched in active tx, falls back to committed state

		db.rollback();
		assertNull(db.get("b"));
		assertEquals(1, db.count());
	}

	@Test
	void setNullValueCountsAndResolvesAsExistingKey() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();

		db.begin();
		db.set("a", null);
		assertNull(db.get("a"));
		assertEquals(0, db.count());

		db.commit();
		assertNull(db.get("a"));
		assertEquals(1, db.count()); // the key exists after commit even if value is null
	}

	@Test
	void nestedCommitEndsAll() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();
		db.begin();
		db.set("a", "A");
		db.begin();
		db.set("b", "B");

		db.commit();
		assertEquals("A", db.get("a"));
		assertEquals("B", db.get("b"));
		assertEquals(2, db.count());
		assertThrows(NoActiveTransactionException.class, db::rollback);
	}

	@Test
	void nestedRollbackDiscardsOnlyTop() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();
		db.begin();
		db.set("a", "outer");
		db.begin();
		db.set("a", "inner");

		db.rollback();
		assertEquals("outer", db.get("a"));
		assertEquals(0, db.count());

		db.commit();
		assertEquals("outer", db.get("a"));
		assertEquals(1, db.count());
	}

	@Test
	void nestedCommitOverridesOuterSameKey() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();
		db.begin(); // outer
		db.set("a", "A1");
		db.begin(); // inner
		db.set("a", "A2");

		db.commit();
		assertEquals("A2", db.get("a"));
		assertEquals(1, db.count());
	}

	@Test
	void overwriteSameKeyInSingleTransaction() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();
		db.begin();

		db.set("a", "A1");
		assertEquals("A1", db.get("a"));
		assertEquals(0, db.count());

		db.set("a", "A2");
		assertEquals("A2", db.get("a"));
		assertEquals(0, db.count());

		db.commit();
		assertEquals("A2", db.get("a"));
		assertEquals(1, db.count());
	}

	@Test
	void nestedNullValueRollbackKeepsOuterNonNull() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();
		db.begin(); // outer
		db.set("a", "outer");

		db.begin(); // inner
		db.set("a", null);
		assertNull(db.get("a")); // inner override
		assertEquals(0, db.count());

		db.rollback(); // discard inner
		assertEquals("outer", db.get("a")); // outer remains
		assertEquals(0, db.count());

		db.commit(); // commit outer
		assertEquals("outer", db.get("a"));
		assertEquals(1, db.count());
	}

	@Test
	void nestedRollbackThenCommitDiscardsInnerOnly() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();
		db.begin();
		db.set("a", "A");

		db.begin();
		db.set("b", "B");
		db.rollback(); // discard only inner

		db.commit(); // commit outer only
		assertEquals("A", db.get("a"));
		assertNull(db.get("b"));
		assertEquals(1, db.count());
	}

	@Test
	void commitMergesAcrossThreeLevels() throws Exception {
		DatabaseSimulator db = new DatabaseSimulator();

		db.begin();
		db.set("a", "A");

		db.begin();
		db.set("b", "B");

		db.begin();
		db.set("c", "C");

		db.commit();
		assertEquals("A", db.get("a"));
		assertEquals("B", db.get("b"));
		assertEquals("C", db.get("c"));
		assertEquals(3, db.count());
	}
}

