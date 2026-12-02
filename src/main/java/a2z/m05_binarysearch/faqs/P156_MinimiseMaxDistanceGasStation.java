package a2z.m05_binarysearch.faqs;

import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #156 Minimize Max Distance to Gas Station
 * https://takeuforward.org/practice/dsa/minimise-max-distance-to-gas-stations
 * =====================================================================================
 *
 * PROBLEM
 *   Given sorted station positions, add k new stations ANYWHERE (non-integer positions
 *   allowed) to minimise the largest gap between adjacent stations. Return that gap
 *   (within 1e-6).
 *     Input : arr = [1, 7], k = 2  ->  Output: 2.00000   (stations at 1, 3, 5, 7)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Core fact: "If a gap of length L gets s new stations, it becomes s+1 equal
 *    sub-gaps of length L / (s+1). So the decision is how many new stations each gap
 *    gets."
 *
 * 2. Progression:
 *    "Brute: place stations one at a time, each into the gap whose current section
 *     length is largest. Scanning all gaps each time is O(k * n). Better: the same
 *     greedy with a max-heap, O(n + k log n). Optimal: binary search on the ANSWER (a
 *     real number). For a candidate max distance d, the stations gap g needs is
 *     ceil(g / d) - 1; if the total <= k, d is feasible. O(n log(range / eps))."
 *
 * 3. Why the greedy (approaches 1 and 2) is correct: "The answer is the maximum section
 *    length, so improving anything other than the current largest section can't lower
 *    the answer. Always refining the largest section is optimal."
 *
 * 4. Approaches at a glance:
 *    | Approach                        | Time                  | Space |
 *    |---------------------------------|-----------------------|-------|
 *    | Greedy, scan all gaps per add   | O(k * n)              | O(n)  |
 *    | Greedy with max-heap            | O(n + k log n)        | O(n)  |
 *    | Binary search on real answer    | O(n * log(range/eps)) | O(1)  |
 * =====================================================================================
 */
public class P156_MinimiseMaxDistanceGasStation {

    // =================================================================================
    // * APPROACH 1 — BRUTE: add stations one by one into the currently largest section
    // =================================================================================
    // ? INTUITION
    // ?   howMany[i] = stations added to gap i (between arr[i] and arr[i+1]).
    // ?   Current section length of gap i = (arr[i+1] - arr[i]) / (howMany[i] + 1).
    // ?   Repeat k times: find the gap with the largest section, add a station there.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep, for each gap, how many stations I've added. The current section length of
    // ?    a gap is its length divided by (added + 1). Each time I place a station, I put it
    // ?    into the gap whose section is currently the largest, since only that can reduce
    // ?    the answer. After k placements, the answer is the largest section. Finding the
    // ?    largest by scanning is O(n), so O(k * n) total."
    //
    // * DRY RUN (arr = [1, 7], k = 2): one gap of length 6
    //   add 1: section 6/2 = 3 ; add 2: section 6/3 = 2 -> answer 2.0
    //
    // * COMPLEXITY: Time O(k * n), Space O(n).
    // =================================================================================
    static double minMaxDistBrute(int[] arr, int k) {
        int n = arr.length;
        int[] howMany = new int[n - 1];
        for (int s = 0; s < k; s++) {
            double best = -1;
            int bestIdx = -1;
            for (int i = 0; i < n - 1; i++) {
                double section = (arr[i + 1] - arr[i]) / (double) (howMany[i] + 1);
                if (section > best) { best = section; bestIdx = i; }
            }
            howMany[bestIdx]++;                      // refine the currently largest section
        }
        double ans = 0;
        for (int i = 0; i < n - 1; i++) ans = Math.max(ans, (arr[i + 1] - arr[i]) / (double) (howMany[i] + 1));
        return ans;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: same greedy with a max-heap of sections
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To avoid rescanning, I keep the gaps in a max-heap keyed by their current section
    // ?    length. I pop the largest, add a station to that gap, recompute its section, and
    // ?    push it back. Each of the k steps is O(log n), so O(n + k log n)."
    //
    // * DRY RUN (arr = [1, 7], k = 2): heap {6} -> pop 6, push 6/2=3 -> pop 3, push 6/3=2 -> top = 2
    // * COMPLEXITY: Time O(n log n + k log n), Space O(n).
    // =================================================================================
    static double minMaxDistHeap(int[] arr, int k) {
        int n = arr.length;
        int[] howMany = new int[n - 1];
        // heap entries: [section length, gap index], largest section first
        PriorityQueue<double[]> pq = new PriorityQueue<>((x, y) -> Double.compare(y[0], x[0]));
        for (int i = 0; i < n - 1; i++) pq.add(new double[]{arr[i + 1] - arr[i], i});
        for (int s = 0; s < k; s++) {
            double[] top = pq.poll();                // currently largest section
            int i = (int) top[1];
            howMany[i]++;
            double newSection = (arr[i + 1] - arr[i]) / (double) (howMany[i] + 1);
            pq.add(new double[]{newSection, i});
        }
        return pq.peek()[0];
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: binary search on the (real-valued) answer
    // =================================================================================
    // ? INTUITION
    // ?   For a candidate max distance d, a gap of length g needs
    // ?       ceil(g / d) - 1  new stations
    // ?   (when g is an exact multiple of d, g/d - 1 stations suffice).
    // ?   Sum over gaps = stationsNeeded(d), which is non-increasing in d. Find the smallest
    // ?   d with stationsNeeded(d) <= k. The search space is continuous, so loop until
    // ?   high - low < 1e-6.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I can also binary search the answer directly, on real numbers. For a candidate
    // ?    maximum distance d, I compute how many stations each gap needs so that no section
    // ?    exceeds d: for a gap g, that's ceil(g/d) - 1. If the total is at most k, d is
    // ?    achievable and I try smaller; otherwise larger. The range is 0 to the largest
    // ?    gap, and I stop when the interval is narrower than 1e-6. Each check is O(n), and
    // ?    the number of iterations is log(maxGap / 1e-6), roughly 50."
    //
    // * DRY RUN (arr = [1, 7], k = 2): gap 6
    //   d = 3.0 -> ceil(6/3)-1 = 1 <= 2 -> feasible -> go smaller
    //   d = 1.5 -> ceil(4)-1   = 3 >  2 -> infeasible -> go larger
    //   ... converges to 2.0 (ceil(6/2)-1 = 2 exactly)
    //
    // * COMPLEXITY: Time O(n * log(maxGap / 1e-6)), Space O(1).
    // =================================================================================
    static double minMaxDist(int[] arr, int k) {
        double low = 0, high = 0;
        for (int i = 0; i + 1 < arr.length; i++) high = Math.max(high, arr[i + 1] - arr[i]);
        double eps = 1e-6;
        while (high - low > eps) {
            double mid = (low + high) / 2.0;
            if (stationsNeeded(arr, mid) <= k) high = mid;   // achievable: try smaller
            else low = mid;                                    // not achievable: go larger
        }
        return high;
    }

    private static long stationsNeeded(int[] arr, double d) {
        long cnt = 0;
        for (int i = 0; i + 1 < arr.length; i++) {
            double gap = arr[i + 1] - arr[i];
            long inBetween = (long) (gap / d);               // floor(gap / d)
            if (gap == inBetween * d) inBetween--;           // exact multiple -> one fewer needed
            cnt += inBetween;                                 // = ceil(gap/d) - 1
        }
        return cnt;
    }

    public static void main(String[] args) {
        int[] a = {1, 7};
        System.out.printf("Brute : %.5f%n", minMaxDistBrute(a, 2));   // 2.00000
        System.out.printf("Heap  : %.5f%n", minMaxDistHeap(a, 2));    // 2.00000
        System.out.printf("Binary: %.5f%n", minMaxDist(a, 2));        // 2.00000
        int[] b = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        System.out.printf("10 stations, k=9 -> %.5f %.5f%n", minMaxDistHeap(b, 9), minMaxDist(b, 9)); // 0.50000
    }
}
