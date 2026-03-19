package com.codility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RomanEmpireSolutionTest {
	@Test
	void romeExample1() {
		// Example 1 (from the prompt):
		// A = [1,2,3], B = [0,0,0] => Rome is city 0.
		int[] A = {1, 2, 3};
		int[] B = {0, 0, 0};

		Solution s = new Solution();
		assertEquals(0, s.solution(A, B));
	}

	@Test
	void romeExample2() {
		// Example 2 (from the prompt):
		// A = [0, 1, 2, 4, 5], B = [2, 3, 3, 3, 2] => answer 3.
		int[] A = {0, 1, 2, 4, 5};
		int[] B = {2, 3, 3, 3, 2};

		Solution s = new Solution();
		assertEquals(3, s.solution(A, B));
	}

	@Test
	void romeExample3NoRomeReturnsMinus1() {
		// Example 3 (from the prompt):
		// A = [2, 3, 4], B = [1, 1, 0] => no Rome => -1.
		int[] A = {2, 3, 4};
		int[] B = {1, 1, 0};

		Solution s = new Solution();
		assertEquals(-1, s.solution(A, B));
	}

	@Test
	void nEquals1_uniqueRomeAtCity1() {
		// N=1 => cities {0,1}; edge 0->1 => out-degree 0 node is 1.
		int[] A = {0};
		int[] B = {1};

		Solution s = new Solution();
		assertEquals(1, s.solution(A, B));
	}

	@Test
	void nEquals1_uniqueRomeAtCity0() {
		// N=1 => cities {0,1}; edge 1->0 => out-degree 0 node is 0.
		int[] A = {1};
		int[] B = {0};

		Solution s = new Solution();
		assertEquals(0, s.solution(A, B));
	}

	@Test
	void uniqueRomeInDirectedChainAtLastNode() {
		// N=3 => edges 0->1, 1->2, 2->3 => unique sink (out-degree 0) is 3.
		// Here the max node label (3) appears in B but not in A.
		int[] A = {0, 1, 2};
		int[] B = {1, 2, 3};

		Solution s = new Solution();
		assertEquals(3, s.solution(A, B));
	}

	@Test
	void uniqueRomeInDirectedReverseChainAtFirstNode() {
		// N=3 => edges 1->0, 2->1, 3->2 => unique sink is 0.
		// Here the max node label (3) appears in A but not in B.
		int[] A = {1, 2, 3};
		int[] B = {0, 1, 2};

		Solution s = new Solution();
		assertEquals(0, s.solution(A, B));
	}

	@Test
	void noRomeWhenMultipleSinksExist() {
		// N=2 => cities {0,1,2}; edges 0->1 and 0->2 => sinks are {1,2} => -1.
		int[] A = {0, 0};
		int[] B = {1, 2};

		Solution s = new Solution();
		assertEquals(-1, s.solution(A, B));
	}

	@Test
	void uniqueRomeInTreeWithBranching() {
		// N=4 => cities {0..4}. Underlying undirected tree is:
		// 1-0-2-3-4
		//
		// Orient every edge toward city 1 so 1 is the unique sink:
		// 0->1, 2->0, 3->2, 4->3
		int[] A = {0, 2, 3, 4};
		int[] B = {1, 0, 2, 3};

		Solution s = new Solution();
		assertEquals(1, s.solution(A, B));
	}
}

