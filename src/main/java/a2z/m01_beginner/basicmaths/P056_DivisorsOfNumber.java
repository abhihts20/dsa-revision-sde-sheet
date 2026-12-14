package a2z.m01_beginner.basicmaths;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =====================================================================================
 * #56 Divisors of a Number
 * https://takeuforward.org/practice/dsa/divisors-of-a-number
 * =====================================================================================
 *
 * PROBLEM
 *   Return all divisors of n in increasing order.
 *     Input : 12  ->  Output: [1, 2, 3, 4, 6, 12]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Check every i in [1, n]: O(n). Divisor pairs up to sqrt(n) then sort:
 *    O(√n + D log D). Pairs without sorting, by collecting the 'large' partners
 *    separately in reverse: O(√n)."
 * 2. KEY INSIGHT: "Divisors pair up as (i, n/i). The small ones come out increasing,
 *    their partners come out DECREASING, so reversing the second list merges them in
 *    order for free."
 * 3. Approaches at a glance:
 *    | Approach              | Time            | Space |
 *    |-----------------------|-----------------|-------|
 *    | i in [1, n]           | O(n)            | O(1)  |
 *    | sqrt pairs + sort     | O(√n + D log D) | O(D)  |
 *    | sqrt pairs, 2 lists   | O(√n)           | O(D)  |
 * =====================================================================================
 */
public class P056_DivisorsOfNumber {

    // =================================================================================
    // * APPROACH 1 — BRUTE: check every i from 1 to n
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Loop i from 1 to n and collect i when it divides n. Results come out already
    // ?    sorted. O(n) time."
    //
    // * DRY RUN (n = 12)
    //    i | 12 % i | divisor ? | res
    //    1 |   0    | yes       | [1]
    //    2 |   0    | yes       | [1, 2]
    //    3 |   0    | yes       | [1, 2, 3]
    //    4 |   0    | yes       | [1, 2, 3, 4]
    //    5 |   2    | no        | [1, 2, 3, 4]
    //    6 |   0    | yes       | [1, 2, 3, 4, 6]
    //   7..11 | nonzero | no    | [1, 2, 3, 4, 6]
    //   12 |   0    | yes       | [1, 2, 3, 4, 6, 12]
    //   -> [1, 2, 3, 4, 6, 12], already sorted because i only ever increases. All 12
    //   values were tested to find 6 divisors; pairing i with n/i halves that to a
    //   walk up to sqrt(12) ~ 3.46, at the cost of having to sort at the end.
    //
    // * COMPLEXITY: Time O(n), Space O(1) extra (output excluded).
    // =================================================================================
    static List<Integer> divisorsBrute(int n) {
        List<Integer> res = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            if (n % i == 0) res.add(i);             // naturally increasing order
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: sqrt pairs, then sort
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Every divisor i <= sqrt(n) has a partner n / i >= sqrt(n). Looping i up to
    // ?    sqrt(n), I add both, taking care not to add the square root twice for perfect
    // ?    squares. The list isn't ordered, so I sort it at the end."
    //
    // * DRY RUN (12): i=1 -> 1,12 ; i=2 -> 2,6 ; i=3 -> 3,4 ; sort -> [1,2,3,4,6,12]
    // * COMPLEXITY: Time O(√n + D log D), Space O(D), D = number of divisors.
    // =================================================================================
    static List<Integer> divisorsSqrtSort(int n) {
        List<Integer> res = new ArrayList<>();
        for (int i = 1; (long) i * i <= n; i++) {
            if (n % i == 0) {
                res.add(i);
                if (i != n / i) res.add(n / i);     // avoid duplicating the square root
            }
        }
        Collections.sort(res);
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: sqrt pairs, no sorting
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can avoid the sort. As i increases, the small divisors i increase and their
    // ?    partners n/i decrease. So I keep two lists: 'small' in increasing order, and
    // ?    'large' in decreasing order. The answer is small followed by large reversed,
    // ?    which takes O(sqrt n) time."
    //
    // * DRY RUN (n = 36)
    //   i | small        | large
    //   1 | [1]          | [36]
    //   2 | [1,2]        | [36,18]
    //   3 | [1,2,3]      | [36,18,12]
    //   4 | [1,2,3,4]    | [36,18,12,9]
    //   6 | [1,2,3,4,6]  | (6 == 36/6 -> no partner)
    //   result: [1,2,3,4,6] + [9,12,18,36]
    //
    // * COMPLEXITY: Time O(√n), Space O(D).
    // =================================================================================
    static List<Integer> divisorsSqrt(int n) {
        List<Integer> small = new ArrayList<>(), large = new ArrayList<>();
        for (int i = 1; (long) i * i <= n; i++) {
            if (n % i == 0) {
                small.add(i);                       // increasing
                if (i != n / i) large.add(n / i);   // decreasing
            }
        }
        for (int k = large.size() - 1; k >= 0; k--) small.add(large.get(k));  // append reversed
        return small;
    }

    public static void main(String[] args) {
        System.out.println("Brute     : " + divisorsBrute(12));
        System.out.println("Sqrt+sort : " + divisorsSqrtSort(12));
        System.out.println("Sqrt only : " + divisorsSqrt(36));
    }
}
