package patterns.t13_heaps;

import java.util.PriorityQueue;

/**
 * =====================================================================================
 * Q05 Furthest Building You Can Reach       PATTERN: regret heap (use the resource on the largest)
 * (LeetCode 1642)
 * =====================================================================================
 *
 * PROBLEM
 *   Moving from building i to i+1: if it's higher, pay the difference in bricks OR use one
 *   ladder. Return the furthest index reachable.
 *     heights [4,2,7,6,9,14,12], bricks 5, ladders 1  ->  4
 *
 * -------------------------------------------------------------------------------------
 * PATTERN RECOGNITION
 * -------------------------------------------------------------------------------------
 * Ladders should cover the LARGEST climbs. We don't know the future, so tentatively use a
 * ladder on every climb, keeping those climbs in a MIN-heap. When we have more climbs than
 * ladders, take back the ladder from the SMALLEST climb and pay bricks for it instead. If
 * the bricks go negative, stop. (The "regret" / exchange greedy.)
 *
 * | Approach                                       | Time            | Space |
 * |------------------------------------------------|-----------------|-------|
 * | Brute: recursion (bricks or ladder per climb)  | O(2^n)          | O(n)  |
 * | Better: binary search the answer + sort climbs | O(n log^2 n)    | O(n)  |
 * | Optimal: min-heap of ladder climbs             | O(n log L)      | O(L)  |
 * =====================================================================================
 */
public class Q05_FurthestBuilding {

    // =================================================================================
    // * APPROACH 2 — BETTER: binary search the furthest index
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Can I reach index m? Take the climbs in [0..m], put
    // ?   ladders on the L largest, and check the rest's sum <= bricks. That's monotonic in m,
    // ?   so binary search. O(n log^2 n)."
    // =================================================================================
    static int binarySearch(int[] h, int bricks, int ladders) {
        int lo = 0, hi = h.length - 1;
        while (lo < hi) {
            int mid = (lo + hi + 1) >>> 1;
            if (canReach(h, mid, bricks, ladders)) lo = mid; else hi = mid - 1;
        }
        return lo;
    }

    private static boolean canReach(int[] h, int m, int bricks, int ladders) {
        java.util.List<Integer> climbs = new java.util.ArrayList<>();
        for (int i = 1; i <= m; i++) if (h[i] > h[i - 1]) climbs.add(h[i] - h[i - 1]);
        climbs.sort(null);
        long need = 0;
        for (int i = 0; i < climbs.size() - ladders; i++) need += climbs.get(i);   // the smallest ones use bricks
        return need <= bricks;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: min-heap of climbs currently on ladders
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each climb d > 0, push d into a min-heap (tentatively a ladder). If the heap
    // ?    has more than 'ladders' entries, the smallest climb in it shouldn't have a ladder,
    // ?    so pop it and pay bricks. If the bricks go below 0, I can't make this step, so the
    // ?    answer is i. The ladders always end up on the largest climbs seen so far.
    // ?    O(n log ladders)."
    //
    // * DRY RUN (bricks 5, ladders 1): 4->2 free ; 2->7 d5 heap[5] ; 7->6 free ;
    //   6->9 d3 heap[3,5] > 1 -> pop 3 -> bricks 2 ; 9->14 d5 heap[5,5] -> pop 5 -> bricks -3 -> stop at 4
    // * COMPLEXITY: Time O(n log L), Space O(L).
    // =================================================================================
    static int optimal(int[] h, int bricks, int ladders) {
        PriorityQueue<Integer> ladderClimbs = new PriorityQueue<>();
        for (int i = 0; i < h.length - 1; i++) {
            int d = h[i + 1] - h[i];
            if (d <= 0) continue;
            ladderClimbs.add(d);
            if (ladderClimbs.size() > ladders) bricks -= ladderClimbs.poll();   // the smallest climb uses bricks
            if (bricks < 0) return i;
        }
        return h.length - 1;
    }

    public static void main(String[] args) {
        int[] a = {4, 2, 7, 6, 9, 14, 12}, b = {4, 12, 2, 7, 3, 18, 20, 3, 19};
        System.out.println(binarySearch(a, 5, 1) + " " + optimal(a, 5, 1));     // 4 4
        System.out.println(binarySearch(b, 10, 2) + " " + optimal(b, 10, 2));   // 7 7
    }
}
