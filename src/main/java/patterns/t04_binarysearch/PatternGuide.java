package patterns.t04_binarysearch;

import java.util.function.IntPredicate;

/**
 * =====================================================================================
 * PATTERN GUIDE — BINARY SEARCH
 * =====================================================================================
 *
 * Binary search is not "search a sorted array"; it is "find the BOUNDARY of a MONOTONIC
 * predicate". If you can phrase the question as
 *       F F F F T T T T      ("first index/value where P becomes true")
 * then you can binary search it in O(log range) evaluations of P.
 *
 * | # | Pattern                         | Signal                                                  |
 * |---|---------------------------------|---------------------------------------------------------|
 * | 1 | Lower/upper bound on an index   | sorted array: first >= x, first > x, count of x,        |
 * |   |                                 | insert position, k closest elements                     |
 * | 2 | Rotated / partially sorted      | "rotated sorted array": one half is always sorted       |
 * | 3 | Binary search ON THE ANSWER     | "minimise the maximum" / "maximise the minimum",        |
 * |   |                                 | "smallest speed/capacity/days such that it's feasible"  |
 * | 4 | Real-valued search              | answer is a double: iterate a fixed number of times     |
 * | 5 | Search on a value range         | k-th smallest in a sorted matrix / multiplication       |
 * |   | (count <= mid)                  | table / pair distances: count how many are <= mid       |
 *
 * ONE TEMPLATE TO RULE THEM ALL (half-open, no off-by-one headaches):
 *     lo = smallest candidate, hi = largest candidate + 1      // [lo, hi)
 *     while (lo < hi) { mid = lo + (hi - lo) / 2 ; if (P(mid)) hi = mid ; else lo = mid + 1 ; }
 *     return lo   // the first value where P is true (hi if never)
 * For "last value where Q is true", search the first where !Q and subtract 1.
 *
 * WHERE THESE APPEAR IN THE SHEET: #131-#142 (bounds, rotated), #143-#157 (on answers),
 *   #158-#162 (2D).
 *
 * PRACTICE QUESTIONS IN THIS FOLDER:
 *   Q01 Find K Closest Elements                 -> lower bound on a window start
 *   Q02 Find Minimum in Rotated Array II (dups) -> rotated with duplicates
 *   Q03 Magnetic Force Between Two Balls        -> maximise the minimum (on answer)
 *   Q04 Minimum Speed to Arrive on Time         -> minimise the speed (on answer, careful math)
 *   Q05 Kth Smallest Element in a Sorted Matrix -> search on the value range
 * =====================================================================================
 */
public class PatternGuide {

    // =================================================================================
    // * PATTERN 1 — LOWER / UPPER BOUND
    // =================================================================================
    // On a SORTED array a[] and a value x:
    //   lowerBound(x) = the first index i with a[i] >= x   (n if every element is < x)
    //   upperBound(x) = the first index i with a[i] >  x   (n if every element is <= x)
    // Everything else is derived from those two:
    //   count of x          = upperBound(x) - lowerBound(x)   (the copies of x sit in
    //                         the half-open index range [lower, upper))
    //   insert position     = lowerBound(x)                   (keeps the array sorted)
    //   floor of x (largest element <= x)   = a[upperBound(x) - 1]   (if that index >= 0)
    //   ceil  of x (smallest element >= x)  = a[lowerBound(x)]       (if that index < n)
    // EXAMPLE: a = [1, 2, 2, 2, 5]
    //   x = 2: lower = 1, upper = 4 -> count 4 - 1 = 3 ; x = 3: lower = upper = 4 ->
    //   count 0, insert at 4, floor = a[3] = 2, ceil = a[4] = 5.
    // =================================================================================
    static int lowerBound(int[] a, int x) {
        return firstTrue(0, a.length, i -> a[i] >= x);
    }

    static int upperBound(int[] a, int x) {
        return firstTrue(0, a.length, i -> a[i] > x);
    }

    // THE generic template: first value in [lo, hi) where p is true (hi if none).
    static int firstTrue(int lo, int hi, IntPredicate p) {
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;            // avoids overflow of (lo + hi)
            if (p.test(mid)) hi = mid;               // mid could be the answer, keep it
            else lo = mid + 1;                       // mid is false, discard it
        }
        return lo;
    }

    // =================================================================================
    // * PATTERN 2 — ROTATED SORTED ARRAY
    // =================================================================================
    // At any mid, at least one half [lo..mid] or [mid..hi] is sorted. Decide which, check
    // whether the target lies inside that sorted half, and discard the other.
    // Minimum of a rotated array: compare a[mid] with a[hi] (not a[lo]):
    //   a[mid] > a[hi] -> the minimum is right of mid ; else it's at mid or left of it.
    // With duplicates a[mid] == a[hi] gives no info -> hi-- (worst case O(n)).
    // =================================================================================
    static int searchRotated(int[] a, int target) {
        int lo = 0, hi = a.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (a[mid] == target) return mid;
            if (a[lo] <= a[mid]) {                    // left half sorted
                if (a[lo] <= target && target < a[mid]) hi = mid - 1; else lo = mid + 1;
            } else {                                  // right half sorted
                if (a[mid] < target && target <= a[hi]) lo = mid + 1; else hi = mid - 1;
            }
        }
        return -1;
    }

    // =================================================================================
    // * PATTERN 3 — BINARY SEARCH ON THE ANSWER
    // =================================================================================
    // RECIPE
    //   1. Identify the answer range [low, high] (e.g. max(a) .. sum(a)).
    //   2. Write feasible(x): a greedy O(n) check, "can we do it with limit x?"
    //   3. Verify MONOTONICITY: feasible(x) implies feasible(x+1) (minimise) or the
    //      reverse (maximise).
    //   4. firstTrue(feasible) for minimisation ; for maximisation find the first
    //      infeasible and subtract 1.
    // Example: smallest ship capacity to ship all weights within D days.
    // * COMPLEXITY: O(n log(range)).
    // =================================================================================
    static int shipWithinDays(int[] w, int days) {
        int lo = 0, hi = 0;
        for (int x : w) { lo = Math.max(lo, x); hi += x; }
        return firstTrue(lo, hi + 1, cap -> {
            int need = 1, load = 0;
            for (int x : w) {
                if (load + x > cap) { need++; load = 0; }   // start a new day
                load += x;
            }
            return need <= days;
        });
    }

    // =================================================================================
    // * PATTERN 4 — REAL-VALUED SEARCH
    // =================================================================================
    // No "+1" exists for doubles: loop ~100 times (each halves the interval) or until
    // hi - lo < eps.
    // =================================================================================
    static double cubeRoot(double x) {
        double lo = 0, hi = Math.max(1, x);
        for (int it = 0; it < 100; it++) {
            double mid = (lo + hi) / 2;
            if (mid * mid * mid >= x) hi = mid; else lo = mid;
        }
        return hi;
    }

    public static void main(String[] args) {
        int[] a = {1, 2, 2, 2, 5};
        System.out.println(lowerBound(a, 2) + " " + upperBound(a, 2));                 // 1 4
        System.out.println(searchRotated(new int[]{4, 5, 6, 7, 0, 1, 2}, 0));          // 4
        System.out.println(shipWithinDays(new int[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10}, 5));   // 15
        System.out.printf("%.4f%n", cubeRoot(27));                                     // 3.0000
    }
}
