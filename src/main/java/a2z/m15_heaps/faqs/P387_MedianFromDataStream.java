package a2z.m15_heaps.faqs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #387 Find Median from Data Stream
 * https://takeuforward.org/practice/dsa/find-median-from-data-stream
 * =====================================================================================
 *
 * PROBLEM
 *   MedianFinder with addNum(num) and findMedian().
 *     addNum(2), addNum(5), findMedian() -> 3.5, addNum(3), findMedian() -> 3.0
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Brute: keep a sorted list (insertion O(n)), median by index O(1).
 * 2. Optimal: TWO HEAPS.
 *    - lower half in a MAX-heap ('small'), upper half in a MIN-heap ('large').
 *    - invariant: every element of small <= every element of large, and
 *      size(small) == size(large) or size(small) == size(large) + 1.
 *    - median = small.top (odd count) or the average of both tops (even count).
 *    addNum: push into small, move small's top to large (ensures ordering), and if large
 *    becomes bigger, move large's top back to small (rebalance). O(log n) per add, O(1)
 *    for the median.
 * =====================================================================================
 */
public class P387_MedianFromDataStream {

    // =================================================================================
    // * APPROACH 1 — Sorted list with binary-search insertion
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep all numbers sorted. Each add binary-searches its position and inserts, which
    // ?    is O(n) because of shifting. The median is just the middle element or the average
    // ?    of the two middle elements, O(1)."
    //
    // * DRY RUN (addNum 2, addNum 5, then findMedian)
    //   Each number is binary-searched into a sorted list, so the median is a direct
    //   index lookup.
    //    operation     | list   | median
    //    addNum(2)     | [2]    |
    //    addNum(5)     | [2, 5] |
    //    findMedian()  |        | even size -> (list[0] + list[1]) / 2.0 = (2 + 5) / 2.0 = 3.5
    //   -> 3.5.
    //   The `/ 2.0` matters: integer division would give 3 and quietly lose the half.
    //   findMedian is O(1) but addNum is O(n) because of the shift on insert, and a
    //   median-from-stream problem is defined by having many more adds than queries.
    //   The two-heap solution keeps a max-heap of the lower half and a min-heap of the
    //   upper half, balanced to within one element — O(log n) per add and O(1) per query,
    //   with the median read off one or both roots.
    //
    // =================================================================================
    static class SortedMedian {
        private final List<Integer> list = new ArrayList<>();

        void addNum(int num) {
            int pos = Collections.binarySearch(list, num);
            if (pos < 0) pos = -pos - 1;
            list.add(pos, num);
        }

        double findMedian() {
            int n = list.size();
            return n % 2 == 1 ? list.get(n / 2) : (list.get(n / 2 - 1) + list.get(n / 2)) / 2.0;
        }
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: max-heap for the lower half, min-heap for the upper half
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I split the numbers into two halves: a max-heap holding the smaller half and a
    // ?    min-heap holding the larger half. The median depends only on the top of each heap.
    // ?    To add a number, I push it into the max-heap, then move the max-heap's largest
    // ?    element into the min-heap, which keeps every lower-half value <= every upper-half
    // ?    value. If the min-heap now has more elements, I move its smallest back. So the
    // ?    lower half has the same size or one more. The median is the max-heap's top for an
    // ?    odd count, or the average of both tops. O(log n) per add, O(1) per query."
    //
    // * DRY RUN
    //   add 2: small {2} -> move 2 to large -> large bigger -> back: small {2}, large {}
    //   add 5: small {5,2} -> move 5 to large: small {2}, large {5} -> sizes equal
    //   median = (2 + 5) / 2 = 3.5
    //   add 3: small {3,2} -> move 3 to large: small {2}, large {3,5} -> rebalance: small {3,2}, large {5}
    //   median = small.top = 3.0
    // =================================================================================
    static class MedianFinder {
        private final PriorityQueue<Integer> small = new PriorityQueue<>(Collections.reverseOrder()); // max-heap
        private final PriorityQueue<Integer> large = new PriorityQueue<>();                         // min-heap

        void addNum(int num) {
            small.add(num);
            large.add(small.poll());                 // largest of the lower half moves up
            if (large.size() > small.size()) small.add(large.poll());   // keep small >= large in size
        }

        double findMedian() {
            if (small.size() > large.size()) return small.peek();
            return (small.peek() + (double) large.peek()) / 2.0;
        }
    }

    public static void main(String[] args) {
        SortedMedian a = new SortedMedian();
        MedianFinder b = new MedianFinder();
        a.addNum(2); a.addNum(5);
        b.addNum(2); b.addNum(5);
        System.out.print(a.findMedian() + " " + b.findMedian() + " ");   // 3.5 3.5
        a.addNum(3);
        b.addNum(3);
        System.out.println(a.findMedian() + " " + b.findMedian());       // 3.0 3.0
    }
}
