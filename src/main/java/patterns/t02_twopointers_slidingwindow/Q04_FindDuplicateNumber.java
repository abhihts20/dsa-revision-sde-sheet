package patterns.t02_twopointers_slidingwindow;

import java.util.Arrays;

/**
 * =====================================================================================
 * Q04 Find the Duplicate Number             PATTERN: fast & slow pointers on an array
 * (LeetCode 287)
 * =====================================================================================
 *
 * PROBLEM
 *   n+1 integers in [1..n]; exactly one value repeats (possibly many times). Find it
 *   WITHOUT modifying the array and with O(1) extra space.
 *     [1,3,4,2,2] -> 2      [3,1,3,4,2] -> 3
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * "Values are valid indices" + "can't modify" + "O(1) space" rules out cyclic sort and
 * hashing. View i -> a[i] as a linked list. Two indices point to the duplicate value, so
 * that node has in-degree 2, which is exactly the entrance of a CYCLE. This is Floyd's
 * "start of loop" (#232 in the sheet) in disguise.
 *
 * | Approach                         | Time       | Space | Modifies? |
 * |----------------------------------|------------|-------|-----------|
 * | Brute: compare all pairs         | O(n^2)     | O(1)  | no        |
 * | Sort and scan neighbours         | O(n log n) | O(n)* | yes/copy  |
 * | Binary search on value (count)   | O(n log n) | O(1)  | no        |
 * | Optimal: Floyd cycle detection   | O(n)       | O(1)  | no        |
 * =====================================================================================
 */
public class Q04_FindDuplicateNumber {

    // =================================================================================
    // * APPROACH 1 — BRUTE
    // =================================================================================
    static int brute(int[] a) {
        for (int i = 0; i < a.length; i++)
            for (int j = i + 1; j < a.length; j++) if (a[i] == a[j]) return a[i];
        return -1;
    }

    // =================================================================================
    // * APPROACH 2 — Sort a copy
    // =================================================================================
    static int sortCopy(int[] a) {
        int[] b = a.clone();
        Arrays.sort(b);
        for (int i = 1; i < b.length; i++) if (b[i] == b[i - 1]) return b[i];
        return -1;
    }

    // =================================================================================
    // * APPROACH 3 — BETTER: binary search on the VALUE (pigeonhole)
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Let cnt(m) = the number of elements <= m. Without a duplicate at or below m,
    // ?    cnt(m) <= m. The smallest m with cnt(m) > m is the duplicate. The predicate is
    // ?    monotonic, so binary search: O(n log n), O(1), read-only."
    // =================================================================================
    static int binarySearch(int[] a) {
        int lo = 1, hi = a.length - 1;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1, cnt = 0;
            for (int x : a) if (x <= mid) cnt++;
            if (cnt > mid) hi = mid; else lo = mid + 1;   // the duplicate lies in [lo..mid]
        }
        return lo;
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: Floyd's tortoise and hare
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Treat a[i] as the next pointer of node i. Index 0 isn't a target of any value, so
    // ?    starting there we walk into a cycle whose entrance is the duplicate (two nodes
    // ?    point to it). Phase 1: slow moves 1 step, fast 2, until they meet inside the
    // ?    cycle. Phase 2: reset slow to 0 and move both 1 step; they meet at the entrance.
    // ?    O(n), O(1), read-only."
    //
    // * DRY RUN [1,3,4,2,2]: path 0 -> 1 -> 3 -> 2 -> 4 -> 2 -> 4 ... (cycle 2 <-> 4, entrance 2)
    //   phase 1 meets inside the cycle ; phase 2 from 0 and the meeting point -> both reach 2
    //
    // WHY PHASE 2 WORKS: if the distance from the start to the entrance is F, the meeting
    //   point is C - F (mod C) into the cycle, so walking F more steps from there lands
    //   exactly on the entrance.
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static int optimal(int[] a) {
        return PatternGuide.cycleEntrance(a);
    }

    public static void main(String[] args) {
        int[] a = {1, 3, 4, 2, 2}, b = {3, 1, 3, 4, 2};
        System.out.println(brute(a) + " " + sortCopy(a) + " " + binarySearch(a) + " " + optimal(a));   // 2 x4
        System.out.println(brute(b) + " " + sortCopy(b) + " " + binarySearch(b) + " " + optimal(b));   // 3 x4
    }
}
