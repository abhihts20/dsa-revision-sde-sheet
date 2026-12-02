package a2z.m01_beginner.basichashing;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * #61 Highest Occurring Element in an Array
 * https://takeuforward.org/practice/dsa/highest-occurring-element-in-an-array
 * =====================================================================================
 *
 * PROBLEM
 *   Return the most frequent element; if several tie, return the SMALLEST of them.
 *     Input : [4, 1, 4, 1, 7]  ->  Output: 1   (1 and 4 both occur twice; 1 is smaller)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Tie-break rule?" (Smallest value.) "Value range?" A small,
 *    non-negative range allows an array as the hash table.
 * 2. Progression: "Count each element with a nested loop: O(n^2). Count everything
 *    once with a HashMap: O(n). If values are small, a counting array is even faster."
 * 3. KEY INSIGHT (hashing basics): "Pre-compute frequencies once, then answer
 *    questions about frequency in O(1) each, instead of rescanning the array."
 * 4. Approaches at a glance:
 *    | Approach           | Time        | Space   |
 *    |--------------------|-------------|---------|
 *    | Nested count       | O(n^2)      | O(1)    |
 *    | HashMap counts     | O(n)        | O(k)    |
 *    | Counting array     | O(n + MAX)  | O(MAX)  |
 * =====================================================================================
 */
public class P061_HighestOccurringElement {

    // =================================================================================
    // * APPROACH 1 — BRUTE: count each element with an inner loop
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each element I count its occurrences by scanning the whole array. I keep
    // ?    the best (frequency, value): a strictly higher frequency wins, and on an equal
    // ?    frequency the smaller value wins. O(n^2) time, O(1) space."
    //
    // * DRY RUN ([4, 1, 4, 1, 7])
    //   x=4 freq 2 -> best (2, 4)
    //   x=1 freq 2 -> tie, 1 < 4 -> best (2, 1)
    //   x=4, x=1 again -> no change ; x=7 freq 1 -> no change   => 1
    //
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int mostFrequentBrute(int[] nums) {
        int bestVal = Integer.MAX_VALUE, bestFreq = 0;
        for (int x : nums) {
            int freq = 0;
            for (int y : nums) {
                if (y == x) freq++;                 // count occurrences of x
            }
            if (freq > bestFreq || (freq == bestFreq && x < bestVal)) {
                bestFreq = freq;                    // better frequency, or same freq & smaller value
                bestVal = x;
            }
        }
        return bestVal;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (general values): HashMap frequency count
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I count all frequencies in one pass with a HashMap, then iterate over the map
    // ?    entries and pick the highest frequency, breaking ties by the smaller key. O(n)
    // ?    average time and O(k) space for k distinct values."
    //
    // * DRY RUN: map = {4:2, 1:2, 7:1} -> best freq 2 -> keys {4, 1} -> smallest 1
    // * COMPLEXITY: Time O(n) average, Space O(k).
    // =================================================================================
    static int mostFrequentMap(int[] nums) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);       // freq[x]++
        int bestVal = Integer.MAX_VALUE, bestFreq = 0;
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) {
            int v = e.getKey(), f = e.getValue();
            if (f > bestFreq || (f == bestFreq && v < bestVal)) {
                bestFreq = f;
                bestVal = v;
            }
        }
        return bestVal;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL (small non-negative values): counting array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If values are small non-negative integers, an int array indexed by value is a
    // ?    faster hash table. Scanning indices from small to large and replacing only on a
    // ?    STRICTLY larger count automatically gives the smallest value on ties."
    //
    // * DRY RUN: cnt[1]=2, cnt[4]=2, cnt[7]=1 -> scan 0..7 -> first index with count 2 is 1
    // * COMPLEXITY: Time O(n + MAX), Space O(MAX).
    // =================================================================================
    static int mostFrequentArray(int[] nums) {
        int max = 0;
        for (int x : nums) max = Math.max(max, x);
        int[] cnt = new int[max + 1];
        for (int x : nums) cnt[x]++;
        int best = 0;
        for (int v = 1; v <= max; v++) {
            if (cnt[v] > cnt[best]) best = v;       // strict > keeps the smaller value on ties
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {4, 1, 4, 1, 7};
        System.out.println("Brute  : " + mostFrequentBrute(a)); // 1
        System.out.println("HashMap: " + mostFrequentMap(a));   // 1
        System.out.println("Array  : " + mostFrequentArray(a)); // 1
    }
}
