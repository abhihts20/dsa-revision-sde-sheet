package a2z.m15_heaps.faqs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #388 Top K Frequent Elements
 * https://takeuforward.org/practice/dsa/top-k-frequent-elements
 * =====================================================================================
 *
 * PROBLEM
 *   Return the k most frequent elements (any order), faster than O(n log n).
 *     [4, 4, 1, 1, 1, 2], k = 2  ->  [1, 4]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Count frequencies with a HashMap (O(n)), then pick the top k:
 *    - Sort the distinct values by frequency: O(m log m).
 *    - Min-heap of size k keyed by frequency: O(m log k).
 *    - Bucket sort: bucket[f] = values with frequency f (f <= n), read from high f down:
 *      O(n). This is optimal.
 * =====================================================================================
 */
public class P388_TopKFrequent {

    // =================================================================================
    // * APPROACH 1 — Count + sort by frequency
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Count, sort the distinct values by frequency descending, take k. O(m log m)."
    // * COMPLEXITY: Time O(n + m log m), Space O(m).
    // =================================================================================
    static List<Integer> topKSort(int[] nums, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        List<Integer> keys = new ArrayList<>(freq.keySet());
        keys.sort((a, b) -> freq.get(b) - freq.get(a));
        return keys.subList(0, k);
    }

    // =================================================================================
    // * APPROACH 2 — Count + min-heap of size k
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a min-heap ordered by frequency with at most k values. For each distinct
    // ?    value I push it and, if the heap exceeds k, pop the least frequent. What remains
    // ?    are the k most frequent. O(m log k)."
    // * COMPLEXITY: Time O(n + m log k), Space O(m + k).
    // =================================================================================
    static List<Integer> topKHeap(int[] nums, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        PriorityQueue<Integer> pq = new PriorityQueue<>((a, b) -> freq.get(a) - freq.get(b));
        for (int v : freq.keySet()) {
            pq.add(v);
            if (pq.size() > k) pq.poll();            // drop the least frequent
        }
        return new ArrayList<>(pq);
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: bucket sort by frequency
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Frequencies are between 1 and n, so I create n + 1 buckets where bucket f holds the
    // ?    values that appear exactly f times. Then I walk from the highest bucket down,
    // ?    collecting values until I have k. Counting and bucketing are linear: O(n) time,
    // ?    O(n) space."
    //
    // * DRY RUN ([4, 4, 1, 1, 1, 2], k = 2)
    //   freq {4:2, 1:3, 2:1} -> bucket[3] = [1], bucket[2] = [4], bucket[1] = [2]
    //   read from 6 down: bucket 3 -> 1 ; bucket 2 -> 4 -> have 2 -> [1, 4]
    //
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static List<Integer> topK(int[] nums, int k) {
        Map<Integer, Integer> freq = new HashMap<>();
        for (int x : nums) freq.merge(x, 1, Integer::sum);
        List<List<Integer>> bucket = new ArrayList<>();
        for (int i = 0; i <= nums.length; i++) bucket.add(new ArrayList<>());
        for (Map.Entry<Integer, Integer> e : freq.entrySet()) bucket.get(e.getValue()).add(e.getKey());
        List<Integer> res = new ArrayList<>();
        for (int f = nums.length; f >= 1 && res.size() < k; f--) {
            for (int v : bucket.get(f)) {
                if (res.size() < k) res.add(v);
            }
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {4, 4, 1, 1, 1, 2};
        System.out.println(topKSort(a, 2) + " " + topKHeap(a, 2) + " " + topK(a, 2));   // [1, 4] (any order)
    }
}
