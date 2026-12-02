package a2z.m08_linkedlist.dllfaqs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * =====================================================================================
 * #242 Find Pairs with Given Sum in Doubly Linked List
 * https://takeuforward.org/practice/dsa/find-pairs-with-given-sum-in-doubly-linked-list
 * =====================================================================================
 *
 * PROBLEM
 *   In a SORTED DLL of distinct positive integers, return all pairs [a, b] (a < b) with
 *   a + b = target.
 *     Input : 1 <-> 2 <-> 3 <-> 4 <-> 9, target = 5  ->  [[1, 4], [2, 3]]
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: every pair, O(n^2). HashSet complement: O(n) time, O(n) space.
 *    Optimal: TWO POINTERS from both ends, like Two Sum on a sorted array. The DLL's prev
 *    pointer lets the right pointer move LEFT. O(n) time, O(1) space."
 * 2. Approaches at a glance:
 *    | Approach              | Time   | Space |
 *    |-----------------------|--------|-------|
 *    | All pairs             | O(n^2) | O(1)  |
 *    | HashSet complement    | O(n)   | O(n)  |
 *    | Two pointers (ends)   | O(n)   | O(1)  |
 * =====================================================================================
 */
public class P242_PairsWithSumDLL {

    static class Node {
        int val;
        Node prev, next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: every pair
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each node, check every later node and record the pair when the sum matches.
    // ?    Since the list is sorted, I can break the inner loop once the sum exceeds the
    // ?    target. O(n^2) worst case."
    // * COMPLEXITY: Time O(n^2), Space O(1).
    // =================================================================================
    static List<List<Integer>> pairsBrute(Node head, int target) {
        List<List<Integer>> res = new ArrayList<>();
        for (Node a = head; a != null; a = a.next) {
            for (Node b = a.next; b != null && a.val + b.val <= target; b = b.next) {
                if (a.val + b.val == target) res.add(Arrays.asList(a.val, b.val));
            }
        }
        return res;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: HashSet of seen values
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "Walking forward, for each value x I check whether target - x was already seen; if
    // ?    so, (target - x, x) is a pair with the smaller value first, because the list is
    // ?    sorted. O(n) time but O(n) space. The output order is by the second element."
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static List<List<Integer>> pairsHash(Node head, int target) {
        List<List<Integer>> res = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        for (Node t = head; t != null; t = t.next) {
            if (seen.contains(target - t.val)) res.add(Arrays.asList(target - t.val, t.val));
            seen.add(t.val);
        }
        res.sort((x, y) -> x.get(0) - y.get(0));
        return res;
    }

    // =================================================================================
    // * APPROACH 3 — OPTIMAL: two pointers from both ends
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I put left at the head and right at the tail, walking there once. While left's
    // ?    value is less than right's: if the sum equals the target I record it and move
    // ?    both inward; if it's too small I move left forward; if too large I move right
    // ?    backward using prev. That's why the doubly linked structure matters. O(n) time
    // ?    and O(1) space, with pairs coming out in increasing order of the first element."
    //
    // * DRY RUN (1 <-> 2 <-> 3 <-> 4 <-> 9, target 5)
    //   L=1 R=9: 10 > 5 -> R=4
    //   L=1 R=4: 5 ✓ [1,4] -> L=2, R=3
    //   L=2 R=3: 5 ✓ [2,3] -> L=3, R=2 -> stop
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static List<List<Integer>> pairs(Node head, int target) {
        List<List<Integer>> res = new ArrayList<>();
        if (head == null) return res;
        Node left = head, right = head;
        while (right.next != null) right = right.next;   // tail
        while (left.val < right.val) {               // distinct values: crossing means done
            int sum = left.val + right.val;
            if (sum == target) {
                res.add(Arrays.asList(left.val, right.val));
                left = left.next;
                right = right.prev;
            } else if (sum < target) {
                left = left.next;                    // need a bigger sum
            } else {
                right = right.prev;                  // need a smaller sum
            }
        }
        return res;
    }

    // Builds a DLL from an array (used by main).
    static Node build(int... vals) {
        Node head = null, tail = null;
        for (int v : vals) {
            Node n = new Node(v);
            if (head == null) head = n;
            else { tail.next = n; n.prev = tail; }
            tail = n;
        }
        return head;
    }

    // Prints forward and verifies prev links by walking backward from the tail.
    static String str(Node h) {
        if (h == null) return "(empty)";
        StringBuilder sb = new StringBuilder();
        Node t = h, last = null;
        for (; t != null; last = t, t = t.next) sb.append(t.val).append(t.next != null ? " <-> " : "");
        StringBuilder back = new StringBuilder();
        for (Node b = last; b != null; b = b.prev) back.append(b.val).append(b.prev != null ? "," : "");
        return sb + "   (backward: " + back + ")";
    }

    public static void main(String[] args) {
        System.out.println("Brute       : " + pairsBrute(build(1, 2, 3, 4, 9), 5));   // [[1, 4], [2, 3]]
        System.out.println("HashSet     : " + pairsHash(build(1, 2, 3, 4, 9), 5));    // [[1, 4], [2, 3]]
        System.out.println("Two pointers: " + pairs(build(1, 2, 3, 4, 9), 5));        // [[1, 4], [2, 3]]
    }
}
