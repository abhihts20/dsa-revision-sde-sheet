package a2z.m08_linkedlist.logicbuilding;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * #222 Segregate odd and even nodes in Linked List
 * https://takeuforward.org/practice/dsa/segregate-odd-and-even-nodes-in-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Reorder so nodes at ODD positions (1st, 3rd, ...) come first, then EVEN positions,
 *   preserving relative order in each group. (Positions, not values.)
 *     Input : 10 -> 20 -> 30 -> 40  ->  Output: 10 -> 30 -> 20 -> 40
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Progression: "Brute: copy values into an array in the required order (odd
 *    positions, then even) and write them back, O(n) time and O(n) space. Optimal:
 *    relink in place with two chains, odd and even, then attach the even chain after the
 *    odd chain: O(n) time and O(1) space."
 * 2. KEY INSIGHT: "odd.next = odd.next.next and even.next = even.next.next weave out the
 *    two chains in one pass. Remember evenHead to attach at the end."
 * 3. Approaches at a glance:
 *    | Approach                  | Time | Space |
 *    |---------------------------|------|-------|
 *    | Values to array & back    | O(n) | O(n)  |
 *    | Two chains (relink)       | O(n) | O(1)  |
 * =====================================================================================
 */
public class P222_SegregateOddEven {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: collect values by position parity, rewrite
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I walk the list jumping two at a time from the 1st node to collect odd-position
    // ?    values, then from the 2nd node to collect even-position values. Then I overwrite
    // ?    the node values in that order. O(n) time, O(n) extra space."
    // * DRY RUN: odd [10,30], even [20,40] -> rewrite 10,30,20,40
    // * COMPLEXITY: Time O(n), Space O(n).
    // =================================================================================
    static Node segregateBrute(Node head) {
        if (head == null) return null;
        List<Integer> vals = new ArrayList<>();
        for (Node t = head; t != null; t = t.next == null ? null : t.next.next) vals.add(t.val);  // odd positions
        for (Node t = head.next; t != null; t = t.next == null ? null : t.next.next) vals.add(t.val); // even positions
        int i = 0;
        for (Node t = head; t != null; t = t.next) t.val = vals.get(i++);
        return head;
    }

    // =================================================================================
    // * APPROACH 2 — OPTIMAL: weave two chains, then join
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I keep two pointers: odd at the first node and even at the second, and remember
    // ?    evenHead. While even and even.next exist, I link odd to the node after even and
    // ?    advance odd, then link even to the node after the new odd and advance even. This
    // ?    pulls out the odd and even chains in one pass. Finally I attach evenHead after
    // ?    the last odd node. Only pointers change: O(n) time, O(1) space."
    //
    // * DRY RUN (10 -> 20 -> 30 -> 40)
    //   odd=10, even=20, evenHead=20
    //   odd.next = 30, odd=30 ; even.next = 40, even=40
    //   even.next == null -> stop ; odd(30).next = evenHead(20)
    //   -> 10 -> 30 -> 20 -> 40
    //
    // * COMPLEXITY: Time O(n), Space O(1).
    // =================================================================================
    static Node segregate(Node head) {
        if (head == null || head.next == null) return head;
        Node odd = head, even = head.next, evenHead = even;
        while (even != null && even.next != null) {
            odd.next = even.next;                    // next odd-position node
            odd = odd.next;
            even.next = odd.next;                    // next even-position node
            even = even.next;
        }
        odd.next = evenHead;                         // odd chain followed by even chain
        return head;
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
        System.out.println("Brute : " + str(segregateBrute(build(10, 20, 30, 40))));    // 10 -> 30 -> 20 -> 40
        System.out.println("Relink: " + str(segregate(build(10, 20, 30, 40, 50))));     // 10 -> 30 -> 50 -> 20 -> 40
    }
}
