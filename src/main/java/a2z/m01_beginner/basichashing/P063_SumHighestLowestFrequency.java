package a2z.m01_beginner.basichashing;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #63 Sum of Highest and Lowest Frequency
 * https://takeuforward.org/practice/dsa/sum-of-highest-and-lowest-frequency
 * =====================================================================================
 *
 * PROBLEM
 *   Return (highest frequency) + (lowest frequency) among the distinct elements.
 *     [8, 8, 8, 3, 5, 5] -> 3 (for 8) + 1 (for 3) = 4
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Nested counting with a visited array: O(n^2). HashMap: O(n)."
 * 2. KEY INSIGHT: "Once frequencies are known, max and min are a single pass over the
 *    map's values."
 * 3. Approaches at a glance:
 *    | Approach                 | Time   | Space |
 *    |--------------------------|--------|-------|
 *    | Nested count + visited   | O(n^2) | O(n)  |
 *    | HashMap counts           | O(n)   | O(k)  |
 * =====================================================================================
 */
public class P063_SumHighestLowestFrequency {

    // =================================================================================
    // * APPROACH 1 — BRUTE: count each value once using a visited array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each index not yet visited, I count how many times its value appears from
    // ?    there to the end and mark those positions visited so the value isn't counted
    // ?    again. I track the max and min of these counts. O(n^2) time, O(n) space for the
    // ?    visited array."
    //
    // * DRY RUN ([8,8,8,3,5,5]): 8 -> 3 ; 3 -> 1 ; 5 -> 2 -> max 3, min 1 -> 4
    // * COMPLEXITY: Time O(n^2), Space O(n).
    // =================================================================================
    static int sumBrute(int[] arr) {
        int n = arr.length, maxF = 0, minF = Integer.MAX_VALUE;
        boolean[] visited = new boolean[n];
        for (int i = 0; i < n; i++) {
            if (visited[i]) continue;               // value already counted
            int f = 0;
            for (int j = i; j < n; j++) {
                if (arr[j] == arr[i]) {
                    f++;
                    visited[j] = true;              // don't count this value again
                }
            }
            maxF = Math.max(maxF, f);
            minF = Math.min(minF, f);
        }
        return maxF + minF;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: HashMap counting
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I count frequencies in a HashMap in one pass, then scan the map's values once
    // ?    to find the max and min frequency and return their sum. O(n) time, O(k) space."
    //
    // * DRY RUN: {8:3, 3:1, 5:2} -> max 3, min 1 -> 4
    // * COMPLEXITY: Time O(n) average, Space O(k).
    // =================================================================================
    static int sumMap(int[] arr) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : arr) freq.merge(x, 1, Integer::sum);
        int maxF = 0, minF = Integer.MAX_VALUE;
        for (int f : freq.values()) {
            maxF = Math.max(maxF, f);
            minF = Math.min(minF, f);
        }
        return maxF + minF;
    }

    public static void main(String[] args) {
        int[] a = {8, 8, 8, 3, 5, 5};
        System.out.println("Brute  : " + sumBrute(a)); // 4
        System.out.println("HashMap: " + sumMap(a));   // 4
    }
}
