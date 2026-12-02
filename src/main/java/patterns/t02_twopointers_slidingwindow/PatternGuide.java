package patterns.t02_twopointers_slidingwindow;

import java.util.Arrays;

/**
 * =====================================================================================
 * PATTERN GUIDE — TWO POINTERS & SLIDING WINDOW
 * =====================================================================================
 *
 * Both patterns replace an O(n^2) "check every pair / every subarray" with O(n) by moving
 * pointers MONOTONICALLY: neither pointer ever moves backwards, so the total work is
 * O(n). The interview question to ask yourself: "If I move this pointer, can I safely
 * discard everything it passed?"
 *
 * | # | Pattern                          | Signal                                                 |
 * |---|----------------------------------|--------------------------------------------------------|
 * | 1 | Opposite ends (converging)       | SORTED array/string, pair/triplet with a target sum,   |
 * |   |                                  | palindromes, "container", "squares of sorted array"    |
 * | 2 | Same direction read/write        | in-place remove / dedupe / compact, keep relative order|
 * | 3 | Fast & slow (Floyd) on arrays    | values are indices (a[i] in [1..n]) -> implicit linked |
 * |   |                                  | list, find cycle or duplicate in O(1) space            |
 * | 4 | Fixed-size window                | "every subarray/substring of length k", anagrams of p  |
 * | 5 | Variable window (longest/shortest)| "longest/shortest subarray such that <condition>",    |
 * |   |                                  | the condition is MONOTONIC as the window grows         |
 * | 6 | Counting with windows / atMost   | "number of subarrays with ... exactly K":              |
 * |   |                                  | exactly(K) = atMost(K) - atMost(K-1)                   |
 *
 * MONOTONICITY IS THE KEY REQUIREMENT for variable windows: if a window is valid then
 * every sub-window is valid (or vice-versa). Sums with NEGATIVE numbers break this; use
 * prefix sums + a hashmap / deque instead (see t03_hashing, t10_stackqueue).
 *
 * WHERE THESE APPEAR IN THE SHEET: #112 3Sum, #113 4Sum, #114 Dutch flag, #97/#98
 *   read/write, #231-#233 fast/slow, #275-#286 sliding window, #311 trapping rain water.
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Container With Most Water         -> opposite ends
 *   Q02 3Sum Closest                      -> sort + opposite ends
 *   Q03 Remove Duplicates II              -> read/write pointers
 *   Q04 Find the Duplicate Number         -> fast & slow on an array
 *   Q05 Find All Anagrams in a String     -> fixed window
 *   Q06 Minimum Size Subarray Sum         -> variable window (shortest)
 *   Q07 Subarray Product Less Than K      -> variable window (counting)
 * =====================================================================================
 */
public class PatternGuide {

    // =================================================================================
    // * PATTERN 1 — OPPOSITE ENDS
    // =================================================================================
    // * TEMPLATE
    //   l = 0, r = n-1 ; while l < r: evaluate(l, r); move the pointer that CANNOT be part
    //   of a better answer.
    // WHY IT WORKS (pair sum on a sorted array): if a[l] + a[r] < target, then a[l] paired
    //   with ANY element <= a[r] is also too small, so l can be discarded forever. The
    //   symmetric argument applies to r.
    // ! PITFALLS: needs sorted input (or a monotone property) ; skip duplicates when
    // !   returning unique tuples.
    // * COMPLEXITY: O(n) after an O(n log n) sort.
    // =================================================================================
    static int[] pairWithSum(int[] sorted, int target) {
        int l = 0, r = sorted.length - 1;
        while (l < r) {
            int s = sorted[l] + sorted[r];
            if (s == target) return new int[]{l, r};
            if (s < target) l++;                      // need bigger -> discard the smallest
            else r--;                                 // need smaller -> discard the largest
        }
        return new int[]{-1, -1};
    }

    // =================================================================================
    // * PATTERN 2 — SAME-DIRECTION READ / WRITE
    // =================================================================================
    // * TEMPLATE: write = 0 ; for read in 0..n-1: if keep(a[read]) a[write++] = a[read]
    //   The prefix a[0..write) is always the answer built so far.
    // WHY IT WORKS: write <= read always, so we never overwrite an unread element.
    // * COMPLEXITY: O(n), O(1).
    // =================================================================================
    static int removeElement(int[] a, int val) {
        int write = 0;
        for (int read = 0; read < a.length; read++)
            if (a[read] != val) a[write++] = a[read];   // keep it
        return write;                                 // new length
    }

    // =================================================================================
    // * PATTERN 3 — FAST & SLOW (Floyd) ON AN ARRAY
    // =================================================================================
    // * WHAT IT IS: treat i -> a[i] as "next" pointers. With values in [1..n] and n+1 slots,
    //   following next from index 0 must enter a cycle, and the cycle's entry is the
    //   duplicate value.
    // * TEMPLATE: phase 1, slow = a[slow], fast = a[a[fast]] until they meet ; phase 2,
    //   reset one to the start and move both 1 step: they meet at the cycle entrance.
    // * COMPLEXITY: O(n), O(1).
    // =================================================================================
    static int cycleEntrance(int[] next) {
        int slow = next[0], fast = next[next[0]];
        while (slow != fast) { slow = next[slow]; fast = next[next[fast]]; }
        slow = 0;
        while (slow != fast) { slow = next[slow]; fast = next[fast]; }
        return slow;
    }

    // =================================================================================
    // * PATTERN 4 — FIXED-SIZE WINDOW
    // =================================================================================
    // * TEMPLATE: add a[i] ; if i >= k remove a[i-k] ; if i >= k-1 record the window.
    // WHY IT WORKS: consecutive windows share k-1 elements, so update in O(1).
    // * COMPLEXITY: O(n).
    // =================================================================================
    static int maxSumOfK(int[] a, int k) {
        int sum = 0, best = Integer.MIN_VALUE;
        for (int i = 0; i < a.length; i++) {
            sum += a[i];                              // element enters
            if (i >= k) sum -= a[i - k];              // element leaves
            if (i >= k - 1) best = Math.max(best, sum);
        }
        return best;
    }

    // =================================================================================
    // * PATTERN 5 — VARIABLE WINDOW (expand right, shrink left while invalid)
    // =================================================================================
    // * TEMPLATE (longest valid window):
    //   l = 0 ; for r in 0..n-1: add a[r] ; while (window invalid) remove a[l++] ;
    //   best = max(best, r - l + 1)
    // * TEMPLATE (shortest window satisfying a condition):
    //   for r: add a[r] ; while (window valid) { best = min(best, r-l+1) ; remove a[l++] }
    // WHY IT WORKS: by monotonicity, once [l..r] is invalid every [l..r'] with r' > r is
    //   invalid too, so l never needs to move back. Each index enters and leaves once: O(n).
    // =================================================================================
    static int longestWithSumAtMost(int[] nonNeg, int limit) {
        int l = 0, sum = 0, best = 0;
        for (int r = 0; r < nonNeg.length; r++) {
            sum += nonNeg[r];
            while (sum > limit) sum -= nonNeg[l++];   // shrink until valid
            best = Math.max(best, r - l + 1);
        }
        return best;
    }

    // =================================================================================
    // * PATTERN 6 — COUNTING SUBARRAYS: "atMost" trick
    // =================================================================================
    // Let l and r be the window's left and right indices (inclusive). Once the window
    //   [l..r] is valid (shrunk from the left as far as needed), every subarray ENDING at
    //   r and starting anywhere in l..r is also valid, because a sub-window of a valid
    //   window is valid (monotonicity). That's r - l + 1 subarrays: [l..r], [l+1..r], ...,
    //   [r..r]. So countAtMost = sum over r of (r - l + 1).
    //   EXAMPLE: a = [1, 2, 3], limit = 3 (sum <= 3):
    //     r=0: window [0..0] sum 1 -> +1 ([1])
    //     r=1: window [0..1] sum 3 -> +2 ([1,2], [2])
    //     r=2: sum 6 > 3, shrink to [2..2] sum 3 -> +1 ([3])          total 4
    //   "Exactly K" isn't monotonic (a bigger window can have more OR fewer distinct
    //   values, say), but "at most K" is, and every exactly-K subarray is an at-most-K one
    //   that isn't an at-most-(K-1) one, so exactly(K) = atMost(K) - atMost(K-1).
    // =================================================================================
    static long countSubarraysSumAtMost(int[] nonNeg, int limit) {
        long count = 0;
        int l = 0, sum = 0;
        for (int r = 0; r < nonNeg.length; r++) {
            sum += nonNeg[r];
            while (l <= r && sum > limit) sum -= nonNeg[l++];
            count += r - l + 1;                       // subarrays ending at r
        }
        return count;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(pairWithSum(new int[]{1, 2, 4, 7, 11}, 15)));   // [2, 4]
        int[] a = {3, 2, 2, 3};
        System.out.println(removeElement(a, 3));                                          // 2
        System.out.println(cycleEntrance(new int[]{1, 3, 4, 2, 2}));                      // 2
        System.out.println(maxSumOfK(new int[]{2, 1, 5, 1, 3, 2}, 3));                    // 9
        System.out.println(longestWithSumAtMost(new int[]{3, 1, 2, 1, 1, 4}, 5));         // 4
        System.out.println(countSubarraysSumAtMost(new int[]{1, 2, 3}, 3));               // 4
    }
}
