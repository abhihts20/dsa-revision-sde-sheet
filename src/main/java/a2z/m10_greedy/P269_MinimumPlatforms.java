package a2z.m10_greedy;

import java.util.Arrays;

/**
 * =====================================================================================
 * #269 Minimum number of platforms required for a railway
 * https://takeuforward.org/practice/dsa/minimum-number-of-platforms-required-for-a-railway
 * =====================================================================================
 *
 * PROBLEM
 *   Given arrival and departure times, return the minimum number of platforms so no
 *   train waits. A platform can't be reused at the SAME minute a train leaves (so an
 *   arrival at time t needs a new platform if a departure is also at t).
 *     arr = [100, 140, 150], dep = [120, 160, 170]  ->  2
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Reframe: "Answer = maximum number of trains present at the same moment."
 * 2. Progression: "Brute: for each train count how many others overlap it, O(n^2).
 *    Optimal: sort arrivals and departures SEPARATELY and sweep with two pointers like a
 *    timeline: arrival -> +1 platform, departure -> -1. Track the max. O(n log n)."
 * 3. Why sorting separately is fine: "We only care HOW MANY trains are present at any
 *    time, not which ones."
 * 4. Tie rule: process the arrival first when arr[i] <= dep[j] (same-minute departure
 *    doesn't free the platform in time).
 * 5. Approaches at a glance:
 *    | Approach                    | Time       | Space |
 *    |-----------------------------|------------|-------|
 *    | Count overlaps per train    | O(n^2)     | O(1)  |
 *    | Sort both + two pointers    | O(n log n) | O(n)  |
 * =====================================================================================
 */
public class P269_MinimumPlatforms {

    // =================================================================================
    // * APPROACH 1 — BRUTE: for each train, count trains overlapping it
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each train i, I count how many trains j overlap with it, meaning their
    // ?    intervals intersect (inclusive). The maximum count is the number of platforms.
    // ?    O(n^2)."
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static int platformsBrute(int[] arr, int[] dep) {
        int n = arr.length, best = 0;
        for (int i = 0; i < n; i++) {
            int cnt = 1;
            for (int j = 0; j < n; j++) {
                if (i != j && arr[i] <= dep[j] && arr[j] <= dep[i]) cnt++;  // inclusive overlap
            }
            best = Math.max(best, cnt);
        }
        return best;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: sort arrivals and departures, sweep the timeline
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I sort the arrival times and the departure times separately. With pointer i on
    // ?    arrivals and j on departures, I simulate time: if the next arrival is at or before
    // ?    the next departure, a train arrives and needs a platform, so count++ and i++.
    // ?    Otherwise a train leaves and frees one, so count-- and j++. The maximum count
    // ?    reached is the answer. Arrivals win ties because a platform freed at the same
    // ?    minute can't be reused. O(n log n) for sorting, O(n) to sweep."
    //
    // * DRY RUN (arr [100,140,150], dep [120,160,170])
    //   event          | count | max
    //   arr 100        |   1   |  1
    //   dep 120        |   0   |  1
    //   arr 140        |   1   |  1
    //   arr 150 (<160) |   2   |  2
    //   (remaining departures only decrease) -> 2
    //
    // * COMPLEXITY: Time O(n log n), Space O(n) for the sorted copies.
    // =================================================================================
    static int platforms(int[] arr, int[] dep) {
        int[] a = arr.clone(), d = dep.clone();
        Arrays.sort(a);
        Arrays.sort(d);
        int i = 0, j = 0, cnt = 0, best = 0;
        while (i < a.length) {
            if (a[i] <= d[j]) {                      // arrival first (ties: arrival needs a new platform)
                cnt++;
                i++;
            } else {                                 // a departure frees a platform
                cnt--;
                j++;
            }
            best = Math.max(best, cnt);
        }
        return best;
    }

    public static void main(String[] args) {
        int[] arr = {100, 140, 150}, dep = {120, 160, 170};
        System.out.println(platformsBrute(arr, dep) + " " + platforms(arr, dep));   // 2 2
        int[] a2 = {900, 940, 950, 1100, 1500, 1800}, d2 = {910, 1200, 1120, 1130, 1900, 2000};
        System.out.println(platformsBrute(a2, d2) + " " + platforms(a2, d2));       // 3 3
    }
}
