package a2z.m01_beginner.basichashing;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * =====================================================================================
 * #62 Second Highest Occurring Element
 * https://takeuforward.org/practice/dsa/second-highest-occurring-element
 * =====================================================================================
 *
 * PROBLEM
 *   Return the element with the SECOND-highest frequency (smallest value on ties);
 *   return -1 if no such element exists (e.g. all frequencies equal).
 *     [5, 5, 5, 2, 2, 9] -> 2    (5 has freq 3, 2 has freq 2, 9 has freq 1)
 *     [1, 2, 3]          -> -1   (only one distinct frequency)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarifying: "Second-highest FREQUENCY value, distinct from the highest?" (Yes.
 *    If two elements tie for highest, the answer comes from the next lower frequency.)
 * 2. Progression: "Count with a HashMap, then either sort frequencies (TreeMap,
 *    O(n log n)) or do a single 'top-2' pass like Second Largest Element (O(n))."
 * 3. KEY INSIGHT: "It's 'second largest' applied to frequencies. When a new max
 *    frequency appears, the old max slides down to second."
 * 4. Approaches at a glance:
 *    | Approach                  | Time       | Space |
 *    |---------------------------|------------|-------|
 *    | Count + TreeMap by freq   | O(n log n) | O(n)  |
 *    | Count + top-2 tracking    | O(n)       | O(n)  |
 * =====================================================================================
 */
public class P062_SecondHighestOccurringElement {

    // =================================================================================
    // * APPROACH 1 — Count, then group values by frequency in a TreeMap
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "First I count frequencies. Then I build a TreeMap from frequency to the
    // ?    smallest value having that frequency. The TreeMap keeps frequencies sorted, so
    // ?    the key just below the largest key is the second-highest frequency, and its
    // ?    value is my answer. If there's only one distinct frequency, I return -1. That's
    // ?    O(n log n) because of the TreeMap."
    //
    // * DRY RUN ([5,5,5,2,2,9]): freq {5:3, 2:2, 9:1} -> byFreq {1:9, 2:2, 3:5}
    //   last key 3 -> lower key 2 -> value 2
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static int secondMostFrequentTree(int[] arr) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : arr) freq.merge(x, 1, Integer::sum);
        TreeMap<Integer, Integer> byFreq = new TreeMap<>();      // frequency -> min value
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) {
            byFreq.merge(e.getValue(), e.getKey(), Math::min);   // keep the smallest value per freq
        }
        if (byFreq.size() < 2) return -1;                        // no second frequency
        int secondFreq = byFreq.lowerKey(byFreq.lastKey());      // largest freq below the max
        return byFreq.get(secondFreq);
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: count, then track the top-2 frequencies in one pass
    // =================================================================================
    // ? INTUITION
    // ?   Keep (maxF, maxV) and (secF, secV). For each (value v, frequency f):
    // ?     f > maxF   -> old max becomes second; (f, v) becomes max
    // ?     f == maxF  -> tie for highest: keep the smaller value as maxV
    // ?     f > secF   -> new second
    // ?     f == secF  -> tie for second: keep the smaller value
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "After counting, I scan the map once like the 'second largest element' problem,
    // ?    but on frequencies. When I see a frequency higher than the current max, the old
    // ?    max becomes the second. If it equals the max, I just keep the smaller value as
    // ?    the max's representative. If it's between second and max, it becomes the new
    // ?    second, and on a tie with second I keep the smaller value. If second was never
    // ?    set, I return -1. O(n) time, O(k) space."
    //
    // * DRY RUN (entries {5:3, 2:2, 9:1}, in some order)
    //   (5,3): max=(3,5)
    //   (2,2): 2 < 3 and > 0 -> sec=(2,2)
    //   (9,1): nothing
    //   -> secV = 2
    //
    // * COMPLEXITY: Time O(n), Space O(k).
    // =================================================================================
    static int secondMostFrequent(int[] arr) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : arr) freq.merge(x, 1, Integer::sum);
        int maxF = 0, maxV = -1, secF = 0, secV = -1;
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) {
            int v = e.getKey(), f = e.getValue();
            if (f > maxF) {                         // new highest -> demote old highest
                secF = maxF;
                secV = maxV;
                maxF = f;
                maxV = v;
            } else if (f == maxF) {                 // tie for highest
                maxV = Math.min(maxV, v);
            } else if (f > secF) {                  // new second
                secF = f;
                secV = v;
            } else if (f == secF) {                 // tie for second -> smaller value
                secV = Math.min(secV, v);
            }
        }
        return secF == 0 ? -1 : secV;
    }

    public static void main(String[] args) {
        int[] a = {5, 5, 5, 2, 2, 9}, b = {1, 2, 3};
        System.out.println("TreeMap: " + secondMostFrequentTree(a) + " " + secondMostFrequentTree(b)); // 2 -1
        System.out.println("Top-2  : " + secondMostFrequent(a) + " " + secondMostFrequent(b));         // 2 -1
    }
}
