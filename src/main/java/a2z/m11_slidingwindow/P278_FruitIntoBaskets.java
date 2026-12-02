package a2z.m11_slidingwindow;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * =====================================================================================
 * #278 Fruit Into Baskets
 * https://takeuforward.org/practice/dsa/fruit-into-baskets
 * =====================================================================================
 *
 * PROBLEM
 *   Moving right from any start tree, pick one fruit per tree; two baskets, each holds ONE
 *   fruit type. Maximise fruits collected.
 *     [1, 2, 3, 2, 2]  ->  4   ([2, 3, 2, 2])
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Reframe: "Longest subarray with AT MOST 2 distinct values." (#279 with k = 2.)
 * 2. Progression: "Brute: every start with a set, O(n^2). Sliding window + frequency map,
 *    shrink while the map has > 2 keys: O(2n). One-step-shrink variant: O(n)."
 * 3. Approaches at a glance:
 *    | Approach                   | Time   | Space |
 *    |----------------------------|--------|-------|
 *    | All starts + set           | O(n^2) | O(3)  |
 *    | Window + map, while shrink | O(2n)  | O(3)  |
 *    | Window + map, if shrink    | O(n)   | O(3)  |
 * =====================================================================================
 */
public class P278_FruitIntoBaskets {

    // =================================================================================
    // * APPROACH 1 — BRUTE: every start, extend until a 3rd type appears
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "From each start, I extend right keeping a set of fruit types. When adding a tree
    // ?    would make three types, I stop. The longest such stretch is the answer. O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(1) (set of at most 3).
    // =================================================================================
    static int totalFruitBrute(int[] fruits) {
        int best = 0;
        for (int i = 0; i < fruits.length; i++) {
            Set<Integer> types = new HashSet<>();
            for (int j = i; j < fruits.length; j++) {
                types.add(fruits[j]);
                if (types.size() > 2) break;
                best = Math.max(best, j - i + 1);
            }
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: sliding window with a frequency map, while-shrink
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a window and a map from fruit type to its count in the window. I add
    // ?    fruits[r]; while the map has more than two types, I remove fruits[l] from the
    // ?    window, deleting the key when its count drops to zero, and advance l. Then the
    // ?    window has at most two types and I record its length. O(2n)."
    //
    // * DRY RUN ([1, 2, 3, 2, 2])
    //   r=0 {1:1} len1 ; r=1 {1:1,2:1} len2 ; r=2 {1,2,3} -> drop 1 -> {2:1,3:1} l=1 len2
    //   r=3 {2:2,3:1} len3 ; r=4 {2:3,3:1} len4 -> best 4
    //
    // * COMPLEXITY: Time O(2n), Space O(1).
    // =================================================================================
    static int totalFruitWindow(int[] fruits) {
        Map<Integer, Integer> cnt = new HashMap<>();
        int l = 0, best = 0;
        for (int r = 0; r < fruits.length; r++) {
            cnt.merge(fruits[r], 1, Integer::sum);
            while (cnt.size() > 2) {                 // three types -> shrink
                int f = fruits[l++];
                if (cnt.merge(f, -1, Integer::sum) == 0) cnt.remove(f);
            }
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: shrink at most one step per iteration
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "As in Max Consecutive Ones III, I only need the maximum, so when the window becomes
    // ?    invalid I slide it by one instead of shrinking fully, and I only record the length
    // ?    when it's valid. Strictly O(n)."
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int totalFruit(int[] fruits) {
        Map<Integer, Integer> cnt = new HashMap<>();
        int l = 0, best = 0;
        for (int r = 0; r < fruits.length; r++) {
            cnt.merge(fruits[r], 1, Integer::sum);
            if (cnt.size() > 2) {
                int f = fruits[l++];
                if (cnt.merge(f, -1, Integer::sum) == 0) cnt.remove(f);
            }
            if (cnt.size() <= 2) best = Math.max(best, r - l + 1);
        }
        return best;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 3, 2, 2}, b = {3, 3, 3, 1, 2, 1, 1, 2, 3, 3, 4};
        System.out.println(totalFruitBrute(a) + " " + totalFruitWindow(a) + " " + totalFruit(a));   // 4 4 4
        System.out.println(totalFruitBrute(b) + " " + totalFruitWindow(b) + " " + totalFruit(b));   // 5 5 5
    }
}
