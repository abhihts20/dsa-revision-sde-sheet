package a2z.m07_recursion.hard;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #190 M Coloring Problem
 * https://takeuforward.org/practice/dsa/m-coloring-problem
 * =====================================================================================
 *
 * PROBLEM
 *   Return true if the vertices of an undirected graph can be coloured with at most M
 *   colours so that no edge joins two same-coloured vertices.
 *     N = 3, M = 2, edges = (0,1), (1,2), (2,0)  ->  false   (a triangle needs 3 colours)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    "Brute: try all M^N colour assignments and validate each: O(M^N * E). Better:
 *     backtracking. Colour vertices one at a time and only assign a colour not used by
 *     an already-coloured neighbour; abandon a branch the moment a vertex has no legal
 *     colour."
 * 2. It's NP-complete in general (graph colouring), so exponential worst case is expected.
 * 3. Approaches at a glance:
 *    | Approach                         | Time            | Space       |
 *    |----------------------------------|-----------------|-------------|
 *    | All assignments + validate       | O(M^N * E)      | O(N)        |
 *    | Backtracking with safety check   | O(M^N * deg)    | O(N + E)    |
 *      (backtracking prunes heavily in practice)
 * =====================================================================================
 */
public class P190_MColoring {

    // =================================================================================
    // * APPROACH 1 — BRUTE: enumerate every colouring, validate at the end
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can generate every possible assignment of M colours to N vertices recursively,
    // ?    and only at the end check whether any edge has both endpoints the same colour.
    // ?    There are M^N assignments, each checked in O(E)."
    // * COMPLEXITY: Time O(M^N * E), Space O(N).
    // =================================================================================
    static boolean canColorBrute(int n, int m, int[][] edges) {
        return assignAll(new int[n], 0, n, m, edges);
    }

    private static boolean assignAll(int[] color, int v, int n, int m, int[][] edges) {
        if (v == n) {                                // full assignment: validate
            for (int[] e : edges) if (color[e[0]] == color[e[1]]) return false;
            return true;
        }
        for (int c = 1; c <= m; c++) {
            color[v] = c;
            if (assignAll(color, v + 1, n, m, edges)) return true;
        }
        return false;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (backtracking): check safety while assigning
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I build an adjacency list and colour vertices from 0 to N-1. For vertex v, I try
    // ?    colours 1..M; a colour is safe if no neighbour already has it. If it's safe, I
    // ?    assign it and recurse to v + 1; if that eventually fails, I reset the colour and
    // ?    try the next. If no colour works, I backtrack. Reaching v == N means every vertex
    // ?    is coloured, so I return true. Checking safety early prunes most of the M^N
    // ?    space."
    //
    // * DRY RUN (triangle, M = 2)
    //   v0: colour 1 ✓
    //   v1: colour 1 ✗ (neighbour v0 is 1), colour 2 ✓
    //   v2: colour 1 ✗ (v0), colour 2 ✗ (v1) -> no colour -> backtrack
    //   v1: no more colours -> backtrack ; v0: colour 2 -> symmetric failure -> false
    //
    // * COMPLEXITY: Time O(M^N * deg) worst, Space O(N + E).
    // =================================================================================
    static boolean canColor(int n, int m, int[][] edges) {
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        for (int[] e : edges) {
            adj.get(e[0]).add(e[1]);
            adj.get(e[1]).add(e[0]);
        }
        return colorFrom(0, new int[n], m, adj);
    }

    private static boolean colorFrom(int v, int[] color, int m, List<List<Integer>> adj) {
        if (v == color.length) return true;          // every vertex coloured legally
        for (int c = 1; c <= m; c++) {
            if (isSafe(v, c, color, adj)) {
                color[v] = c;                        // choose
                if (colorFrom(v + 1, color, m, adj)) return true;
                color[v] = 0;                        // un-choose (backtrack)
            }
        }
        return false;                                // no colour works for v
    }

    private static boolean isSafe(int v, int c, int[] color, List<List<Integer>> adj) {
        for (int u : adj.get(v)) if (color[u] == c) return false;   // a neighbour has this colour
        return true;
    }

    public static void main(String[] args) {
        int[][] triangle = {{0, 1}, {1, 2}, {2, 0}};
        System.out.println("Brute       : " + canColorBrute(3, 2, triangle) + " " + canColorBrute(3, 3, triangle)); // false true
        System.out.println("Backtracking: " + canColor(3, 2, triangle) + " " + canColor(3, 3, triangle));          // false true
        int[][] square = {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {0, 2}};
        System.out.println("4 nodes, M=3: " + canColor(4, 3, square));                                              // true
    }
}
