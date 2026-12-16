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
    //
    // * DRY RUN (nums = [4, 4, 1, 1, 1, 2], k = 2)
    //    count   | {4:2, 1:3, 2:1}
    //    keys    | [4, 1, 2]
    //    sort by descending frequency | [1 (3), 4 (2), 2 (1)]
    //    take k  | [1, 4]
    //   -> [1, 4].
    //   The comparator is freq.get(b) - freq.get(a), i.e. b before a, which is what makes
    //   it descending — getting that backwards returns the LEAST frequent and is the
    //   classic slip here.
    //   Sorting all d distinct values costs O(d log d) to answer a question about k of
    //   them. With k much smaller than d — the usual case — a size-k heap is O(d log k),
    //   and bucketing by frequency is O(n) since no frequency can exceed n.
    //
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
    //
    // * DRY RUN (nums = [4, 4, 1, 1, 1, 2], k = 2; counts {4:2, 1:3, 2:1})
    //   A MIN-heap by frequency is kept at size k, so the least frequent of the
    //   candidates always sits at the top and is the one discarded.
    //    add | heap (least frequent first) | size > k ? | poll
    //     4  | [4 (2)]                     | no         |
    //     1  | [4 (2), 1 (3)]              | no         |
    //     2  | [2 (1), 1 (3), 4 (2)]       | YES        | drops 2 (freq 1)
    //   final heap | [4 (2), 1 (3)]
    //   -> [4, 1], in no particular order — the problem accepts any ordering of the top k.
    //   Using a min-heap to find the MAXIMUM k is the counter-intuitive part worth
    //   stating: the heap holds the survivors, so its root is the weakest survivor and
    //   therefore the right thing to evict when a stronger candidate arrives.
    //   O(d log k) time and O(k) space, against O(d log d) for sorting everything.
    //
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
