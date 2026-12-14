package a2z.m08_linkedlist.hard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * =====================================================================================
 * #237 Flattening of LL
 * https://takeuforward.org/practice/dsa/flattening-of-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Each node has `next` (to the next vertical list) and `child` (down its own sorted
 *   list). Flatten everything into ONE sorted list linked through `child` pointers.
 *     5 -> 10 -> 19
 *     |    |     |
 *     7    20    22
 *     |
 *     8
 *     Output: 5 -> 7 -> 8 -> 10 -> 19 -> 20 -> 22   (via child)
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression:
 *    - Brute: collect all values, sort, rebuild a child-linked list: O(N log N), O(N).
 *    - Optimal (Striver): recursion. Flatten the lists to the right, then MERGE the
 *      current vertical list with that result (merge two sorted lists via child).
 *    - Alternative: min-heap of vertical list heads (k-way merge): O(N log k).
 * 2. KEY INSIGHT: "Each vertical list is sorted, so this is 'merge k sorted lists'. The
 *    recursive version merges them two at a time from the right."
 * 3. Approaches at a glance (N = total nodes, k = number of vertical lists):
 *    | Approach                 | Time         | Space         |
 *    |--------------------------|--------------|---------------|
 *    | Collect + sort + rebuild | O(N log N)   | O(N)          |
 *    | Recursive pairwise merge | O(N * k)     | O(k) stack    |
 *    | Min-heap k-way merge     | O(N log k)   | O(k)          |
 * =====================================================================================
 */
public class P237_FlattenLinkedList {

    static class Node {
        int val;
        Node next, child;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: collect, sort, rebuild
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I visit every node: across the next pointers, and down each child list. I collect
    // ?    all values, sort them, and build a new list linked through child. O(N log N) time
    // ?    and O(N) extra space."
    // * COMPLEXITY: Time O(N log N), Space O(N).
    // =================================================================================
    static Node flattenBrute(Node head) {
        List<Integer> vals = new ArrayList<>();
        for (Node col = head; col != null; col = col.next)
            for (Node t = col; t != null; t = t.child) vals.add(t.val);
        Collections.sort(vals);
        Node dummy = new Node(0), tail = dummy;
        for (int v : vals) { tail.child = new Node(v); tail = tail.child; }
        return dummy.child;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL (Striver): recursively flatten the right, merge with current
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Recursively flatten everything to the right of the head first; that gives one
    // ?    sorted child-linked list. Then merge the head's own vertical list with it, using
    // ?    the standard two-sorted-list merge but through child pointers, and clearing next
    // ?    pointers as I go. The base case is a single column. Each merge is linear in the
    // ?    nodes involved, so roughly O(N * k) total, with O(k) recursion depth."
    //
    // * DRY RUN (5[7,8] -> 10[] -> 19[22])  (the example's 10 has child 20)
    //   flatten(19)          = 19 -> 22
    //   flatten(10) = merge(10 -> 20, 19 -> 22) = 10 -> 19 -> 20 -> 22
    //   flatten(5)  = merge(5 -> 7 -> 8, 10 -> 19 -> 20 -> 22) = 5 7 8 10 19 20 22
    //
    // * COMPLEXITY: Time O(N * k), Space O(k) recursion.
    // =================================================================================
    static Node flatten(Node head) {
        if (head == null || head.next == null) return head;
        Node mergedRight = flatten(head.next);       // everything to the right, flattened
        head.next = null;
        return mergeChild(head, mergedRight);
    }

    private static Node mergeChild(Node a, Node b) {
        Node dummy = new Node(-1), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.child = a; a = a.child; }
            else { tail.child = b; b = b.child; }
            tail = tail.child;
            tail.next = null;                        // the result uses child pointers only
        }
        tail.child = (a != null) ? a : b;
        return dummy.child;
    }

    // =================================================================================
    // * APPROACH 3 — Min-heap k-way merge
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Treat each vertical list as one of k sorted lists. I put each list's head into a
    // ?    min-heap. I repeatedly pop the smallest node, append it to the result, and push
    // ?    its child if any. Every node is pushed and popped once: O(N log k)."
    //
    // * DRY RUN (three columns linked by next: 5 -> 7 -> 8, 10 -> 20, 19 -> 22,
    //            each column sorted downward through child)
    //   The heap holds at most one node per column — the smallest not yet taken.
    //    heap before | poll | pushes its child | appended to the output
    //   {5, 10, 19}  |  5   | 7                | 5
    //   {7, 10, 19}  |  7   | 8                | 5 7
    //   {8, 10, 19}  |  8   | (none)           | 5 7 8
    //   {10, 19}     | 10   | 20               | 5 7 8 10
    //   {19, 20}     | 19   | 22               | 5 7 8 10 19
    //   {20, 22}     | 20   | (none)           | 5 7 8 10 19 20
    //   {22}         | 22   | (none)           | 5 7 8 10 19 20 22
    //   -> 5 -> 7 -> 8 -> 10 -> 19 -> 20 -> 22, linked through child.
    //   Holding only k nodes (k = 3 columns) rather than all n is the point: the heap
    //   costs O(k) space and O(n log k) time, against O(n) space for collecting
    //   everything. smallest.next = null matters too — a flattened list must not keep
    //   the old across-the-top pointers.
    //
    // * COMPLEXITY: Time O(N log k), Space O(k).
    // =================================================================================
    static Node flattenHeap(Node head) {
        PriorityQueue<Node> pq = new PriorityQueue<>((x, y) -> Integer.compare(x.val, y.val));
        for (Node col = head; col != null; col = col.next) pq.add(col);
        Node dummy = new Node(-1), tail = dummy;
        while (!pq.isEmpty()) {
            Node smallest = pq.poll();
            if (smallest.child != null) pq.add(smallest.child);   // next node of that list
            smallest.next = null;
            tail.child = smallest;
            tail = smallest;
        }
        tail.child = null;
        return dummy.child;
    }

    // Builds the example: 5(7,8) -> 10(20) -> 19(22)
    static Node sample() {
        int[][] cols = {{5, 7, 8}, {10, 20}, {19, 22}};
        Node head = null, prevTop = null;
        for (int[] col : cols) {
            Node top = new Node(col[0]), t = top;
            for (int i = 1; i < col.length; i++) { t.child = new Node(col[i]); t = t.child; }
            if (head == null) head = top; else prevTop.next = top;
            prevTop = top;
        }
        return head;
    }

    static String str(Node h) {
        StringBuilder sb = new StringBuilder();
        for (Node t = h; t != null; t = t.child) sb.append(t.val).append(t.child != null ? " -> " : "");
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println("Brute    : " + str(flattenBrute(sample())));   // 5 -> 7 -> 8 -> 10 -> 19 -> 20 -> 22
        System.out.println("Recursive: " + str(flatten(sample())));
        System.out.println("Heap     : " + str(flattenHeap(sample())));
    }
}
