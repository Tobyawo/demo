package com.codility;

/**
 * Roman Empire task: find the unique city (if any) that all cities can reach.
 *
 * Given N directed roads between cities 0..N, with the undirected graph connected,
 * the underlying structure is a tree, so the directed graph is a DAG.
 *
 * In such a graph, if a "Rome" exists (every city can reach Rome), then Rome must be
 * the unique node with out-degree 0. Conversely, if there is exactly one out-degree-0
 * node in a DAG, every city can reach it.
 */
public class Solution {
	public int solution(int[] A, int[] B) {
		int n = A.length;
		int maxNode = -1;
		for (int i = 0; i < n; i++) {
			if (A[i] > maxNode) {
				maxNode = A[i];
			}
			if (B[i] > maxNode) {
				maxNode = B[i];
			}
		}

		// City labels are in range [0..N]. The statement guarantees that all roads use
		// valid city indices, so max(A,B) should be N, and city count is N+1.
		int nodes = maxNode + 1;
		int[] outDegree = new int[nodes];
        for (int j : A) {
            outDegree[j]++;
        }

		int candidate = -1;
		int zeroOutCount = 0;
		for (int v = 0; v < nodes; v++) {
			if (outDegree[v] == 0) {
				zeroOutCount++;
				candidate = v;
			}
		}

		return zeroOutCount == 1 ? candidate : -1;
	}
}

