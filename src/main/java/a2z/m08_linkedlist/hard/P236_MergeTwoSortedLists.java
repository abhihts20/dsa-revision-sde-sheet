package a2z.m08_linkedlist.hard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * =====================================================================================
 * #236 Merge two Sorted Lists
 * https://takeuforward.org/practice/dsa/merge-sorted-lists-
 * =====================================================================================
 *
 * PROBLEM
 *   Merge two sorted linked lists into one sorted list.
 *     Input : 1 -> 3 -> 5, 2 -> 4  ->  Output: 1 -> 2 -> 3 -> 4 -> 5
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: dump all values into an array, sort, build a new list:
 *    O((n+m) log(n+m)) and O(n+m) space. Optimal: the merge step of merge sort, relinking
 *    existing nodes with a dummy head: O(n+m) time, O(1) extra space."
 * 2. Approaches at a glance:
 *    | Approach                  | Time               | Space          |
 *    |---------------------------|--------------------|----------------|
 *    | Collect, sort, rebuild    | O((n+m)log(n+m))   | O(n+m)         |
 *    | Iterative merge (dummy)   | O(n+m)             | O(1)           |
 *    | Recursive merge           | O(n+m)             | O(n+m) stack   |
 * =====================================================================================
 */
public class P236_MergeTwoSortedLists {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: collect, sort, rebuild
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Put every value from both lists into an array, sort it, and build a new list.
    // ?    O((n+m) log(n+m)) and extra space, ignoring that the inputs are already sorted."
    //
    // * DRY RUN (a = 1 -> 3 -> 5, b = 2 -> 4)
    //   collect  : vals = [1, 3, 5] then [1, 3, 5, 2, 4]
    //   sort     : vals = [1, 2, 3, 4, 5]
    //   rebuild  : a brand-new node per value, appended behind dummy
    //     1 -> 2 -> 3 -> 4 -> 5
    //   Right answer, wrong instincts: it throws away the fact that both inputs were
    //   already sorted (paying O(n log n) to rediscover an order it was handed), and
    //   allocates n new nodes when the question only asked for the existing ones to be
    //   relinked. Say this one out loud, then do not write it.
    //
    // * COMPLEXITY: Time O((n+m) log(n+m)), Space O(n+m).
    // =================================================================================
    static Node mergeBrute(Node a, Node b) {
        List<Integer> vals = new ArrayList<>();
        for (Node t = a; t != null; t = t.next) vals.add(t.val);
        for (Node t = b; t != null; t = t.next) vals.add(t.val);
        Collections.sort(vals);
        Node dummy = new Node(0), tail = dummy;
        for (int v : vals) { tail.next = new Node(v); tail = tail.next; }
        return dummy.next;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: iterative merge with a dummy node
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I use a dummy node and a tail pointer. While both lists have nodes, I attach the
    // ?    smaller head to tail and advance that list. When one list runs out, I attach the
    // ?    remainder of the other in one step, since it's already sorted. I reuse the
    // ?    existing nodes, so it's O(n+m) time and O(1) extra space."
    //
    // * DRY RUN (1->3->5, 2->4)
    //   1<2 take 1 ; 3>2 take 2 ; 3<4 take 3 ; 5>4 take 4 ; b empty -> attach 5
    //   -> 1 -> 2 -> 3 -> 4 -> 5
    //
    // * COMPLEXITY: Time O(n+m), Space O(1).
    // =================================================================================
    static Node merge(Node a, Node b) {
        Node dummy = new Node(-1), tail = dummy;
        while (a != null && b != null) {
            if (a.val <= b.val) { tail.next = a; a = a.next; }
            else { tail.next = b; b = b.next; }
            tail = tail.next;
        }
        tail.next = (a != null) ? a : b;             // attach the leftover part
        return dummy.next;
    }

    // =================================================================================
    // * APPROACH 3 — Recursive merge
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Recursively: the smaller head is the head of the result, and its next is the merge
    // ?    of the rest. Concise, but O(n+m) stack depth."
    //
    // * DRY RUN (a = 1 -> 3 -> 5, b = 2 -> 4)
    //   Each frame picks the smaller head, then asks the recursion to merge the rest.
    //   call                | compares   | takes | recurses on
    //   merge(1.., 2..)     | 1 <= 2     |   1   | merge(3.., 2..)
    //     merge(3.., 2..)   | 3 <= 2 ? no|   2   | merge(3.., 4..)
    //       merge(3.., 4..) | 3 <= 4     |   3   | merge(5.., 4..)
    //         merge(5.., 4) | 5 <= 4 ? no|   4   | merge(5.., null)
    //           merge(5, null)           | b is null -> return a (the node 5)
    //   unwinding links each taken node to whatever its call returned:
    //     4.next = 5, 3.next = 4, 2.next = 3, 1.next = 2
    //   -> 1 -> 2 -> 3 -> 4 -> 5.
    //   Same relinking as the iterative version and the same O(n + m) comparisons, but
    //   it holds O(n + m) stack frames, so the iterative one is what to ship.
    //
    // * COMPLEXITY: Time O(n+m), Space O(n+m) recursion.
    // =================================================================================
    static Node mergeRecursive(Node a, Node b) {
        if (a == null) return b;
        if (b == null) return a;
        if (a.val <= b.val) {
            a.next = mergeRecursive(a.next, b);
            return a;
        }
        b.next = mergeRecursive(a, b.next);
        return b;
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

    public static void main(String[] args) {
        System.out.println("Brute    : " + str(mergeBrute(build(1, 3, 5), build(2, 4))));
        System.out.println("Iterative: " + str(merge(build(1, 3, 5), build(2, 4))));
        System.out.println("Recursive: " + str(mergeRecursive(build(1, 3, 5), build(2, 4))));
    }
}
