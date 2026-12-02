package a2z.m02_sorting;

import java.util.Arrays;

/**
 * =====================================================================================
 * #86 Insertion Sorting
 * https://takeuforward.org/practice/dsa/insertion-sorting
 * =====================================================================================
 *
 * PROBLEM
 *   Sort nums with insertion sort.
 *     Input : [3, 7, 2, 5]
 *     Output: [2, 3, 5, 7]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. One-line definition (playing-cards analogy):
 *    "Like sorting cards in your hand: pick the next card and slide it left into its
 *     correct place among the cards already sorted."
 *
 * 2. Properties:
 *    - Time: O(n^2) worst (reverse sorted), O(n) best (already sorted).
 *      More precisely O(n + I), where I = number of inversions.
 *    - Space: O(1). Stable: YES. Adaptive: YES. Online: YES (can sort as data arrives).
 *    - Used inside TimSort / Java's sort for small subarrays because of tiny overhead.
 *
 * 3. Invariant: "Before processing index i, nums[0..i-1] is sorted (a permutation of
 *    the original first i elements)."
 *
 * 4. Approaches at a glance:
 *    | Approach              | Time (worst)            | Space |
 *    |-----------------------|-------------------------|-------|
 *    | Swap-based            | O(n^2)                  | O(1)  |
 *    | Shift-based           | O(n^2), fewer writes    | O(1)  |
 *    | Binary insertion      | O(n log n) compares, O(n^2) moves | O(1) |
 * =====================================================================================
 */
public class P086_InsertionSort {

    // =================================================================================
    // * APPROACH 1 — Swap-based insertion sort (Striver's version)
    // =================================================================================
    // ? INTUITION
    // ?   Take nums[i] and keep swapping it with its left neighbour while that neighbour
    // ?   is larger. It stops exactly at its sorted position within the prefix.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I treat the left part as sorted. For each new element at index i, I keep
    // ?    swapping it leftwards as long as the element before it is bigger. When that
    // ?    stops, it's in the right place and the prefix 0..i is sorted. If the array is
    // ?    already sorted, the inner loop never runs, so it's O(n). If it's reversed,
    // ?    every element travels to the front, which is O(n^2). It's stable because I stop
    // ?    at equal elements and never swap past them."
    //
    // * DRY RUN  ([3, 7, 2, 5])
    //   i=1 (7): 3 < 7 stop                        -> [3, 7, 2, 5]
    //   i=2 (2): 7>2 swap -> [3,2,7,5]; 3>2 swap   -> [2, 3, 7, 5]
    //   i=3 (5): 7>5 swap -> [2,3,5,7]; 3<5 stop   -> [2, 3, 5, 7]
    //
    // * COMPLEXITY: Time O(n^2) worst / O(n) best, Space O(1).
    // =================================================================================
    static void insertionSortSwap(int[] nums) {
        for (int i = 1; i < nums.length; i++) {
            int j = i;                              // current position of the element being inserted
            while (j > 0 && nums[j - 1] > nums[j]) { // left neighbour bigger -> move left
                int t = nums[j - 1];
                nums[j - 1] = nums[j];
                nums[j] = t;
                j--;
            }
        }
    }

    // =================================================================================
    // * APPROACH 2 — Shift-based insertion sort (fewer writes)
    // =================================================================================
    // ? INTUITION
    // ?   A swap costs 3 writes. Instead, save the element (key), shift each larger
    // ?   element one step right (1 write each), and drop the key into the gap at the end.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "A slightly better implementation avoids swaps. I copy nums[i] into key, then
    // ?    walk j leftwards while nums[j] > key, shifting nums[j] one place to the right.
    // ?    When the loop stops, j+1 is the hole where key belongs. Same complexity, but
    // ?    roughly a third of the writes."
    //
    // * DRY RUN  (inserting key = 2 into [3, 7 | 2, 5])
    //   j=1: 7>2 -> shift -> [3, 7, 7, 5]
    //   j=0: 3>2 -> shift -> [3, 3, 7, 5]
    //   j=-1 stop -> nums[0] = 2 -> [2, 3, 7, 5]
    //
    // * COMPLEXITY: Time O(n^2) worst / O(n) best, Space O(1).
    // =================================================================================
    static void insertionSortShift(int[] nums) {
        for (int i = 1; i < nums.length; i++) {
            int key = nums[i];                      // the "card" to insert
            int j = i - 1;
            while (j >= 0 && nums[j] > key) {
                nums[j + 1] = nums[j];              // shift bigger element one step right
                j--;
            }
            nums[j + 1] = key;                      // place the key into the hole
        }
    }

    // =================================================================================
    // * APPROACH 3 — Binary insertion sort
    // =================================================================================
    // ? INTUITION
    // ?   The prefix is sorted, so its insert position can be found by binary search
    // ?   (upper bound, the first element > key, which keeps it stable). Comparisons drop
    // ?   to O(log i) per element, but shifting the block still costs O(i).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Since the prefix is sorted, I can binary-search the insertion point instead of
    // ?    scanning linearly. I search for the first element strictly greater than the key,
    // ?    which keeps it stable, then shift that block right by one with arraycopy. It
    // ?    reduces comparisons to O(n log n), useful when comparisons are expensive, but
    // ?    moves are still O(n^2) in the worst case."
    //
    // * DRY RUN (insert 2 into sorted prefix [3, 7]): upper bound of 2 -> index 0;
    //   shift [3,7] right -> place 2 at 0 -> [2, 3, 7, 5]
    //
    // * COMPLEXITY: Comparisons O(n log n), moves O(n^2) -> Time O(n^2), Space O(1).
    // =================================================================================
    static void insertionSortBinary(int[] nums) {
        for (int i = 1; i < nums.length; i++) {
            int key = nums[i];
            int lo = 0, hi = i;                     // search in the sorted prefix [0, i)
            while (lo < hi) {                       // find first index with nums[idx] > key
                int mid = (lo + hi) >>> 1;
                if (nums[mid] <= key) lo = mid + 1; // equal goes right -> stable
                else hi = mid;
            }
            System.arraycopy(nums, lo, nums, lo + 1, i - lo); // shift block right by one
            nums[lo] = key;
        }
    }

    public static void main(String[] args) {
        int[] a = {3, 7, 2, 5}, b = {3, 7, 2, 5}, c = {3, 7, 2, 5, 2};
        insertionSortSwap(a);
        insertionSortShift(b);
        insertionSortBinary(c);
        System.out.println("Swap  : " + Arrays.toString(a)); // [2, 3, 5, 7]
        System.out.println("Shift : " + Arrays.toString(b)); // [2, 3, 5, 7]
        System.out.println("Binary: " + Arrays.toString(c)); // [2, 2, 3, 5, 7]
    }
}
