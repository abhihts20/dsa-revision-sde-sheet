package a2z.m02_sorting;

import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

/**
 * =====================================================================================
 * #88 Quick Sorting
 * https://takeuforward.org/practice/dsa/quick-sorting
 * =====================================================================================
 *
 * PROBLEM
 *   Sort nums with quick sort.
 *     Input : [6, 2, 8, 4, 1]
 *     Output: [1, 2, 4, 6, 8]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. One-line definition:
 *    "Pick a pivot, PARTITION so that smaller elements are on its left and larger on
 *     its right (the pivot is now at its final sorted index), then recurse on both sides."
 *
 * 2. Properties:
 *    - Time: O(n log n) average; O(n^2) worst (pivot always the min/max, e.g. a sorted
 *      array with first-element pivot).
 *    - Space: O(log n) average recursion stack, O(n) worst. In place (no temp arrays).
 *    - Stable: NO.
 *    - Usually faster than merge sort in practice: in place, cache friendly.
 *
 * 3. Merge sort vs quick sort (common follow-up):
 *    "Merge sort: guaranteed n log n, stable, needs O(n) extra memory. Quick sort: in
 *     place and faster on average, but has an n^2 worst case and isn't stable. Java
 *     uses dual-pivot quicksort for primitives and TimSort (merge-based, stable) for
 *     objects."
 *
 * 4. Approaches at a glance:
 *    | Approach                         | Avg        | Worst  | Notes                    |
 *    |----------------------------------|------------|--------|--------------------------|
 *    | First-element pivot (Striver)    | O(n log n) | O(n^2) | sorted input is worst    |
 *    | Random pivot + Lomuto            | O(n log n) | O(n^2)*| *astronomically unlikely |
 *    | 3-way partition (many duplicates)| O(n log n) | -      | O(n) when all equal      |
 * =====================================================================================
 */
public class P088_QuickSort {

    // =================================================================================
    // * APPROACH 1 — Striver's quick sort: first element as pivot, two pointers
    // =================================================================================
    // ? INTUITION
    // ?   Choose pivot = nums[low]. Pointer i moves right past elements <= pivot, pointer
    // ?   j moves left past elements > pivot. When both stop, nums[i] belongs on the right
    // ?   and nums[j] on the left, so swap them. When i and j cross, j is the last index
    // ?   of the "<= pivot" region. Swap the pivot into j, its final position.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Quick sort picks a pivot and partitions around it. I take the first element as
    // ?    pivot. I move i from the left while elements are <= pivot, and j from the right
    // ?    while elements are > pivot. If i < j, those two are on the wrong sides, so I
    // ?    swap them and continue. When they cross, j marks where the pivot belongs, so I
    // ?    swap the pivot there. Now everything left of j is <= pivot and everything right
    // ?    is greater, and I recurse on both sides. On average the pivot splits the array
    // ?    reasonably, giving O(n log n). But on an already sorted array the first-element
    // ?    pivot is always the minimum, so the recursion becomes n levels deep: O(n^2).
    // ?    That's why randomised pivots are used in practice."
    //
    // * DRY RUN  partition of [6, 2, 8, 4, 1], pivot = 6
    //   i moves: 6<=6, 2<=6, 8>6 stop at i=2 ; j moves: 1<=6 stop at j=4 -> swap -> [6,2,1,4,8]
    //   i moves: 1<=6, 4<=6, 8>6 stop at i=4 ; j moves: 8>6 -> j=3 (4<=6) stop -> i>j, no swap
    //   swap pivot (idx 0) with j=3 -> [4, 2, 1, 6, 8]   pivot 6 is final at index 3
    //   recurse on [4, 2, 1] and [8] ... -> [1, 2, 4, 6, 8]
    //
    // * COMPLEXITY
    //   Time : O(n log n) average, O(n^2) worst.
    //   Space: O(log n) average stack, O(n) worst.
    // =================================================================================
    static void quickSort(int[] nums, int low, int high) {
        if (low >= high) return;                    // 0 or 1 element
        int p = partitionFirstPivot(nums, low, high); // pivot fixed at index p
        quickSort(nums, low, p - 1);                // elements <= pivot
        quickSort(nums, p + 1, high);               // elements > pivot
    }

    static int partitionFirstPivot(int[] nums, int low, int high) {
        int pivot = nums[low];
        int i = low, j = high;
        while (i < j) {
            while (i <= high - 1 && nums[i] <= pivot) i++;  // find an element > pivot
            while (j >= low + 1 && nums[j] > pivot) j--;    // find an element <= pivot
            if (i < j) swap(nums, i, j);                    // both on the wrong side -> swap
        }
        swap(nums, low, j);                                 // put pivot at its final index
        return j;
    }

    // =================================================================================
    // * APPROACH 2 — Randomised pivot + Lomuto partition
    // =================================================================================
    // ? INTUITION
    // ?   The O(n^2) worst case happens when pivots are consistently extreme. A RANDOM
    // ?   pivot makes that extremely unlikely for any input, so the expected time is
    // ?   O(n log n). Lomuto partition: move the pivot to the end, keep a boundary
    // ?   'store' such that nums[low..store-1] < pivot, and sweep k once.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "To protect against adversarial or sorted input, I pick a random index as the
    // ?    pivot and swap it to the end. Then I sweep with k and keep a 'store' boundary:
    // ?    whenever nums[k] < pivot, I swap it to store and advance store. At the end I swap
    // ?    the pivot into store. The expected running time is O(n log n) regardless of
    // ?    input order."
    //
    // * DRY RUN  (say random pivot = 4 in [6, 2, 8, 4, 1] -> moved to end: [6,2,8,1,4])
    //   k=0: 6<4? no ; k=1: 2<4 swap(1,0) -> [2,6,8,1,4] store=1 ; k=2: 8 no ;
    //   k=3: 1<4 swap(3,1) -> [2,1,8,6,4] store=2 ; place pivot: swap(2,4) -> [2,1,4,6,8]
    //
    // * COMPLEXITY: Expected Time O(n log n), Space O(log n) expected.
    // =================================================================================
    static void quickSortRandom(int[] nums, int low, int high) {
        if (low >= high) return;
        int r = ThreadLocalRandom.current().nextInt(low, high + 1);
        swap(nums, r, high);                        // random pivot moved to the end
        int pivot = nums[high];
        int store = low;                            // nums[low..store-1] < pivot
        for (int k = low; k < high; k++) {
            if (nums[k] < pivot) swap(nums, k, store++);   // grow the "smaller" region
        }
        swap(nums, store, high);                    // pivot right after the smaller region
        quickSortRandom(nums, low, store - 1);
        quickSortRandom(nums, store + 1, high);
    }

    // =================================================================================
    // * APPROACH 3 — 3-way partition (Dutch flag) for many duplicates
    // =================================================================================
    // ? INTUITION
    // ?   With many equal keys, two-way partitioning keeps recursing on equal elements.
    // ?   Split into three regions: < pivot | == pivot | > pivot. The middle block is
    // ?   final and never recursed on. An array of all-equal values sorts in O(n).
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "If the input has lots of duplicates, I use a three-way partition, the same as
    // ?    the Dutch National Flag problem. lt marks the end of the 'less' region, gt the
    // ?    start of the 'greater' region, and i scans. Less goes left, greater goes right
    // ?    (without advancing i, since the swapped-in element is unseen), equal stays. Then
    // ?    I only recurse on the less and greater parts."
    //
    // * DRY RUN ([3,3,1,3,2,3], pivot 3): -> [1,2 | 3,3,3,3 | ] ; recurse only on [1,2]
    //
    // * COMPLEXITY: Expected Time O(n log n), O(n) if all keys equal. Space O(log n).
    // =================================================================================
    static void quickSort3Way(int[] nums, int low, int high) {
        if (low >= high) return;
        int pivot = nums[ThreadLocalRandom.current().nextInt(low, high + 1)];
        int lt = low, i = low, gt = high;           // [low,lt) < p, [lt,i) == p, (gt,high] > p
        while (i <= gt) {
            if (nums[i] < pivot) swap(nums, lt++, i++);
            else if (nums[i] > pivot) swap(nums, i, gt--);  // new nums[i] unexamined
            else i++;
        }
        quickSort3Way(nums, low, lt - 1);
        quickSort3Way(nums, gt + 1, high);
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    public static void main(String[] args) {
        int[] a = {6, 2, 8, 4, 1}, b = {6, 2, 8, 4, 1, 6}, c = {3, 3, 1, 3, 2, 3};
        quickSort(a, 0, a.length - 1);
        quickSortRandom(b, 0, b.length - 1);
        quickSort3Way(c, 0, c.length - 1);
        System.out.println("First pivot : " + Arrays.toString(a)); // [1, 2, 4, 6, 8]
        System.out.println("Random pivot: " + Arrays.toString(b)); // [1, 2, 4, 6, 6, 8]
        System.out.println("3-way       : " + Arrays.toString(c)); // [1, 2, 3, 3, 3, 3]
    }
}
