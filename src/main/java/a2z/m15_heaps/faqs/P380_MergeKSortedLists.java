package a2z.m15_heaps.faqs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #380 Merge K sorted Lists
 * https://takeuforward.org/practice/dsa/merge-k-sorted-lists
 * =====================================================================================
 *
 * PROBLEM
 *   Merge k sorted linked lists into one sorted list.
 *     [1 -> 4, 2 -> 3, 0 -> 5]  ->  0 -> 1 -> 2 -> 3 -> 4 -> 5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * N = total nodes, k = lists.
 * 1. Brute: collect all values, sort, rebuild: O(N log N).
 * 2. Better: merge lists one by one into the result: O(N * k) (the result grows each
 *    time).
 * 3. Optimal #1: min-heap of the k current heads. Pop the smallest, push its next.
 *    O(N log k).
 * 4. Optimal #2: divide and conquer, pairwise merging in log k rounds. O(N log k), O(1)
 *    extra besides recursion.
 * =====================================================================================
 */
public class P380_MergeKSortedLists {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: collect, sort, rebuild
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this): "Dump every value into an array, sort, and build a new list. O(N log N), O(N) space."
    // * COMPLEXITY: Time O(N log N), Space O(N).
    // =================================================================================
    static Node mergeBrute(Node[] lists) {
        List<Integer> vals = new ArrayList<>();
        for (Node h : lists) for (Node t = h; t != null; t = t.next) vals.add(t.val);
        Collections.sort(vals);
        Node dummy = new Node(0), tail = dummy;
        for (int v : vals) { tail.next = new Node(v); tail = tail.next; }
        return dummy.next;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: merge one list at a time
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I merge list 1 into list 0, then list 2 into the result, and so on, using the
    // ?    two-list merge. The result keeps growing, so total work is about N * k."
    // * COMPLEXITY: Time O(N * k), Space O(1).
    // =================================================================================
    static Node mergeSequential(Node[] lists) {
        Node res = null;
        for (Node h : lists) res = mergeTwo(res, h);
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: min-heap of current heads
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I put the head of every list into a min-heap ordered by value. Repeatedly, I pop
    // ?    the smallest node, append it to the result, and push its next node if any. The
    // ?    heap never has more than k nodes, so each of the N pops/pushes is O(log k):
    // ?    O(N log k) total, O(k) space."
    //
    // * DRY RUN ([1->4, 2->3, 0->5])
    //   heap {1,2,0} -> pop 0 (push 5) -> pop 1 (push 4) -> pop 2 (push 3) -> pop 3 -> pop 4 -> pop 5
    //   -> 0 1 2 3 4 5
    //
    // * COMPLEXITY: Time O(N log k), Space O(k).
    // =================================================================================
    static Node mergeHeap(Node[] lists) {
        PriorityQueue<Node> pq = new PriorityQueue<>((a, b) -> Integer.compare(a.val, b.val));
        for (Node h : lists) if (h != null) pq.add(h);
        Node dummy = new Node(0), tail = dummy;
        while (!pq.isEmpty()) {
            Node smallest = pq.poll();
            tail.next = smallest;
            tail = smallest;
            if (smallest.next != null) pq.add(smallest.next);   // next candidate from that list
        }
        return dummy.next;
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: divide and conquer pairwise merging
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Like merge sort over lists: merge lists in pairs, then pairs of results, and so on.
    // ?    There are log k rounds and each round touches all N nodes once: O(N log k), with no
    // ?    heap."
    // * COMPLEXITY: Time O(N log k), Space O(log k) recursion.
    // =================================================================================
    static Node mergeDivide(Node[] lists) {
        if (lists.length == 0) return null;
        return divide(lists, 0, lists.length - 1);
    }

    private static Node divide(Node[] lists, int lo, int hi) {
        if (lo == hi) return lists[lo];
        int mid = (lo + hi) >>> 1;
        return mergeTwo(divide(lists, lo, mid), divide(lists, mid + 1, hi));
    }

    private static Node mergeTwo(Node a, Node b) {
        Node dummy = new Node(0), t = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { t.next = a; a = a.next; }
            else { t.next = b; b = b.next; }
            t = t.next;
        }
        t.next = a != null ? a : b;
        return dummy.next;
    }

    static Node build(int... vals) {
        Node dummy = new Node(0), t = dummy;
        for (int v : vals) { t.next = new Node(v); t = t.next; }
        return dummy.next;
    }

    static String str(Node h) {
        StringBuilder sb = new StringBuilder();
        for (Node t = h; t != null; t = t.next) sb.append(t.val).append(t.next != null ? " -> " : "");
        return sb.length() == 0 ? "(empty)" : sb.toString();
    }

    private static Node[] sample() {
        return new Node[]{build(1, 4), build(2, 3), build(0, 5)};
    }

    public static void main(String[] args) {
        System.out.println(str(mergeBrute(sample())));
        System.out.println(str(mergeSequential(sample())));
        System.out.println(str(mergeHeap(sample())));
        System.out.println(str(mergeDivide(sample())));   // 0 -> 1 -> 2 -> 3 -> 4 -> 5
    }
}
