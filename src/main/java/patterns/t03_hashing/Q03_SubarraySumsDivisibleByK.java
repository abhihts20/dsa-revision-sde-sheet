package patterns.t03_hashing;

import java.util.HashMap;
import java.util.Map;

/**
 * =====================================================================================
 * Q03 Subarray Sums Divisible by K          PATTERN: prefix remainder + count map
 * (LeetCode 974)
 * =====================================================================================
 *
 * PROBLEM
 *   Count non-empty subarrays whose sum is divisible by k (values may be negative).
 *     [4,5,0,-2,-3,1], k = 5  ->  7
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * sum(l+1..r) % k == 0  <=>  pre[r] % k == pre[l] % k. So COUNT pairs of prefixes with
 * equal remainders: a count map over remainders.
 * PITFALL: in Java, (-2) % 5 == -2. Normalise with ((x % k) + k) % k, or -2 and 3 (the
 * same class) won't match.
 *
 * | Approach                      | Time    | Space |
 * |-------------------------------|---------|-------|
 * | Brute: all subarrays          | O(n^2)  | O(1)  |
 * | Optimal: remainder counts     | O(n)    | O(k)  |
 * =====================================================================================
 */
public class Q03_SubarraySumsDivisibleByK {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[] a, int k) {
        int count = 0;
        for (int i = 0; i < a.length; i++) {
            int sum = 0;
            for (int j = i; j < a.length; j++) {
                sum += a[j];
                if (sum % k == 0) count++;
            }
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 2 — Prefix remainder counts with a HashMap
    // =================================================================================
    static int optimalMap(int[] a, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        freq.put(0, 1);
        int pre = 0, count = 0;
        for (int x : a) {
            pre = ((pre + x) % k + k) % k;            // normalised remainder
            count += freq.getOrDefault(pre, 0);
            freq.merge(pre, 1, Integer::sum);
        }
        return count;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: remainders are 0..k-1, so use an array
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "cnt[r] = how many prefixes so far have remainder r; cnt[0] = 1 for the empty
    // ?    prefix. For each new prefix remainder r, every earlier prefix with the same r forms
    // ?    a divisible subarray, so add cnt[r] and then increment it. O(n + k)."
    //
    // * DRY RUN ([4,5,0,-2,-3,1], k=5): remainders 4,4,4,2,4,0
    //   4: +0 (cnt4=1) ; 4: +1 ; 4: +2 ; 2: +0 ; 4: +3 ; 0: +1 (the empty prefix)  => 7
    // * COMPLEXITY: Time O(n + k), Space O(k).
    // =================================================================================
    static int optimal(int[] a, int k) {
        int[] cnt = new int[k];
        cnt[0] = 1;
        int pre = 0, count = 0;
        for (int x : a) {
            pre = ((pre + x) % k + k) % k;
            count += cnt[pre]++;
        }
        return count;
    }

    public static void main(String[] args) {
        int[] a = {4, 5, 0, -2, -3, 1};
        System.out.println(brute(a, 5) + " " + optimalMap(a, 5) + " " + optimal(a, 5));   // 7 7 7
    }
}
