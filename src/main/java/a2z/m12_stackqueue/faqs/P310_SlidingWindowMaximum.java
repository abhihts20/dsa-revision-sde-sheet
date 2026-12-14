package a2z.m12_stackqueue.faqs;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #310 Sliding Window Maximum
 * https://takeuforward.org/practice/dsa/sliding-window-maximum
 * =====================================================================================
 *
 * PROBLEM
 *   Maximum of every window of size k.
 *     [1, 3, -1, -3, 5, 3, 6, 7], k = 3  ->  [3, 3, 5, 5, 6, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: scan each window, O(n*k). Max-heap with lazy deletion,
 *    O(n log n). Optimal: MONOTONIC DEQUE of indices, values decreasing front to back,
 *    O(n)."
 * 2. KEY INSIGHT (deque): "When a new element x enters, every element in the window that
 *    is <= x can NEVER be a window maximum again: x is larger and will stay in the window
 *    longer. Pop them from the back. The front is always the current maximum; pop it
 *    from the front when it slides out of the window."
 * 3. Approaches at a glance:
 *    | Approach                 | Time       | Space |
 *    |--------------------------|------------|-------|
 *    | Scan every window        | O(n * k)   | O(1)  |
 *    | Max-heap (lazy removal)  | O(n log n) | O(n)  |
 *    | Monotonic deque          | O(n)       | O(k)  |
 * =====================================================================================
 */
public class P310_SlidingWindowMaximum {

    // =================================================================================
    // * APPROACH 1 — BRUTE: max of each window by scanning
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "For each of the n - k + 1 windows, scan its k elements for the max. O(n*k)."
    //
    // * DRY RUN (a = [1, 3, -1, -3, 5, 3, 6, 7], k = 3)
    //    i | window        | inner scan finds max | res[i]
    //    0 | [1, 3, -1]    | 3                    |  3
    //    1 | [3, -1, -3]   | 3                    |  3
    //    2 | [-1, -3, 5]   | 5                    |  5
    //    3 | [-3, 5, 3]    | 5                    |  5
    //    4 | [5, 3, 6]     | 6                    |  6
    //    5 | [3, 6, 7]     | 7                    |  7
    //   -> [3, 3, 5, 5, 6, 7].
    //   Consecutive windows overlap in k - 1 = 2 cells, and the scan re-reads every one
    //   of them: that is the (n - k + 1) * k work the deque version removes by keeping
    //   the useful candidates between windows instead of rediscovering them.
    //
    // * COMPLEXITY: Time O(n * k), Space O(1) extra.
    // =================================================================================
    static int[] maxBrute(int[] a, int k) {
        int[] res = new int[a.length - k + 1];
        for (int i = 0; i + k <= a.length; i++) {
            int mx = Integer.MIN_VALUE;
            for (int j = i; j < i + k; j++) mx = Math.max(mx, a[j]);
            res[i] = mx;
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: max-heap of (value, index) with lazy deletion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I push (value, index) pairs into a max-heap. To report a window's max, I pop
    // ?    entries from the top whose index has slid out of the window; the remaining top is
    // ?    the maximum. Each element is pushed and popped once: O(n log n)."
    //
    // * DRY RUN (a = [1, 3, -1, -3, 5, 3, 6, 7], k = 3)
    //   The heap is ordered by value (y[0] - x[0] puts the largest on top) and each
    //   entry carries its index, so a stale maximum can be recognised and dropped.
    //   "Lazy" means an entry is only removed when it reaches the TOP and turns out to
    //   be older than the window, never when it falls out of the window.
    //    i | heap top (value, index) | index <= i - k ? | res[i-k+1] | heap size
    //    2 | (3, 1)                  | 1 <= -1 ? no     | res[0] = 3 | 3
    //    3 | (3, 1)                  | 1 <= 0  ? no     | res[1] = 3 | 4
    //    4 | (5, 4)                  | 4 <= 1  ? no     | res[2] = 5 | 5
    //    5 | (5, 4)                  | 4 <= 2  ? no     | res[3] = 5 | 6
    //    6 | (6, 6)                  | 6 <= 3  ? no     | res[4] = 6 | 7
    //    7 | (7, 7)                  | 7 <= 4  ? no     | res[5] = 7 | 8
    //   -> [3, 3, 5, 5, 6, 7].
    //   On this input nothing is ever discarded: the heap keeps growing to all 8
    //   entries, because each new maximum arrives before the old one expires. That is
    //   the cost of being lazy — O(n) memory and O(n log n) time, against the deque's
    //   O(k) and O(n).
    //
    // * COMPLEXITY: Time O(n log n), Space O(n).
    // =================================================================================
    static int[] maxHeap(int[] a, int k) {
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> y[0] - x[0]);
        int[] res = new int[a.length - k + 1];
        for (int i = 0; i < a.length; i++) {
            pq.add(new int[]{a[i], i});
            if (i >= k - 1) {
                while (pq.peek()[1] <= i - k) pq.poll();   // discard stale maxima
                res[i - k + 1] = pq.peek()[0];
            }
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: monotonic decreasing deque of indices
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep a deque of indices whose values are in decreasing order from front to back.
    // ?    For each new index i: first, if the front index has left the window (<= i - k),
    // ?    I remove it from the front. Then I remove from the back every index whose value is
    // ?    <= a[i], since they can never be a maximum again once a[i] is in the window. Then I
    // ?    push i at the back. Once the first window is complete, the front holds the
    // ?    window's maximum. Each index enters and leaves the deque once: O(n) time, O(k)
    // ?    space."
    //
    // * DRY RUN ([1, 3, -1, -3, 5, 3, 6, 7], k = 3)   deque shows values
    //   i | x  | evict front? | pop back (<= x) | deque        | output
    //   0 | 1  |              |                 | [1]          |
    //   1 | 3  |              | 1               | [3]          |
    //   2 | -1 |              |                 | [3,-1]       | 3
    //   3 | -3 |              |                 | [3,-1,-3]    | 3
    //   4 | 5  | 3 (idx 1)    | -1, -3          | [5]          | 5
    //   5 | 3  |              |                 | [5,3]        | 5
    //   6 | 6  |              | 3, 5            | [6]          | 6
    //   7 | 7  |              | 6               | [7]          | 7
    //
    // * COMPLEXITY: Time O(n), Space O(k).
    // =================================================================================
    static int[] maxSlidingWindow(int[] a, int k) {
        int[] res = new int[a.length - k + 1];
        Deque<Integer> dq = new ArrayDeque<>();      // indices, values decreasing
        for (int i = 0; i < a.length; i++) {
            if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();   // out of window
            while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast(); // dominated
            dq.offerLast(i);
            if (i >= k - 1) res[i - k + 1] = a[dq.peekFirst()];             // front = max
        }
        return res;
    }

    public static void main(String[] args) {
        int[] a = {1, 3, -1, -3, 5, 3, 6, 7};
        System.out.println(Arrays.toString(maxBrute(a, 3)));
        System.out.println(Arrays.toString(maxHeap(a, 3)));
        System.out.println(Arrays.toString(maxSlidingWindow(a, 3)));   // [3, 3, 5, 5, 6, 7]
    }
}
