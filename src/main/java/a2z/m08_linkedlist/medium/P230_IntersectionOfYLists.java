package a2z.m08_linkedlist.medium;

import java.util.HashSet;
import java.util.Set;

/**
 * =====================================================================================
 * #230 Find the intersection point of Y LL
 * https://takeuforward.org/practice/dsa/find-the-intersection-point-of-y-ll
 * =====================================================================================
 *
 * PROBLEM
 *   Two acyclic lists may merge into a shared tail (a "Y" shape). Return the first
 *   shared NODE (by reference, not value), or null. Don't modify the lists.
 *     A = 4 -> 1 -> 8 -> 5, B = 6 -> 8 -> 5 (sharing 8 -> 5)  ->  node 8
 *
 * -------------------------------------------------------------------------------------
 * HOW TO PRESENT THIS IN AN INTERVIEW
 * -------------------------------------------------------------------------------------
 * 1. Clarify: "Intersection means the SAME node object, not equal values."
 * 2. Progression:
 *    - Brute: for each node of A, scan all of B: O(n*m).
 *    - Better: put A's nodes in a HashSet, walk B until a node is in the set: O(n+m)
 *      time and O(n) space.
 *    - Better: lengths differ by d; advance the longer list by d, then walk both
 *      together until they meet: O(n+m) time and O(1) space.
 *    - Optimal (elegant): two pointers that SWITCH lists at the end. Both travel
 *      n + m total, so they align at the intersection (or both reach null together).
 * 3. Approaches at a glance:
 *    | Approach                    | Time     | Space |
 *    |-----------------------------|----------|-------|
 *    | Nested scan                 | O(n*m)   | O(1)  |
 *    | HashSet of A's nodes        | O(n+m)   | O(n)  |
 *    | Length difference           | O(2(n+m))| O(1)  |
 *    | Two pointers, switch heads  | O(n+m)   | O(1)  |
 * =====================================================================================
 */
public class P230_IntersectionOfYLists {

    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }

    // =================================================================================
    // * APPROACH 1 — BRUTE: check every node of A against every node of B
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "For each node in A, I walk B and compare references. The first match is the
    // ?    intersection. O(n*m) time."
    //
    // * DRY RUN (a = 4 -> 1 -> 8 -> 5, b = 6 -> 8 -> 5, sharing the node 8 onwards)
    //   The test is x == y, reference identity — NOT x.val == y.val. Two nodes holding
    //   equal values are not an intersection; the lists must reach the same object.
    //    x | y walks b        | hit ?
    //    4 | 6, 8, 5          | no
    //    1 | 6, 8, 5          | no
    //    8 | 6, then 8        | x == y -> return node 8
    //   -> node 8. Nine identity checks for a 4-node and a 3-node list; the figure is
    //   n*m in general, which is what both later approaches cut down.
    //
    // * COMPLEXITY: Time O(n*m), Space O(1).
    // =================================================================================
    static Node intersectBrute(Node a, Node b) {
        for (Node x = a; x != null; x = x.next) {
            for (Node y = b; y != null; y = y.next) {
                if (x == y) return x;                // same object
            }
        }
        return null;
    }

    // =================================================================================
    // * APPROACH 2 — BETTER: HashSet of A's nodes
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I store every node of A in a HashSet of node references, then walk B and return
    // ?    the first node that's in the set. O(n+m) time but O(n) space."
    //
    // * DRY RUN (a = 4 -> 1 -> 8 -> 5, b = 6 -> 8 -> 5, sharing the node 8 onwards)
    //   First pass puts A's NODES (not values) in the set: seen = {4, 1, 8, 5}.
    //    y | seen.contains(y) ? | action
    //    6 | no                 | keep walking b
    //    8 | YES                | return node 8
    //   -> node 8, in n + m steps instead of n*m.
    //   HashSet<Node> hashes by identity here because Node does not override equals or
    //   hashCode, which is exactly what this problem needs — a set keyed on values
    //   would wrongly report an intersection for two separate nodes both holding 8.
    //
    // * COMPLEXITY: Time O(n+m), Space O(n).
    // =================================================================================
    static Node intersectHash(Node a, Node b) {
        Set<Node> seen = new HashSet<>();
        for (Node x = a; x != null; x = x.next) seen.add(x);
        for (Node y = b; y != null; y = y.next) {
            if (seen.contains(y)) return y;
        }
        return null;
    }

    // =================================================================================
    // * APPROACH 3 — BETTER: align by length difference
    // =================================================================================
    // ? INTERVIEW SCRIPT (say this)
    // ?   "After the intersection, both lists share the same tail, so any length
    // ?    difference comes before it. I compute both lengths, advance the longer list by
    // ?    the difference, then move both pointers together until they're the same node.
    // ?    O(n+m) time, O(1) space."
    //
    // * DRY RUN: A len 4, B len 3 -> advance A by 1 (to 1) ; then 1 vs 6, 8 vs 8 -> meet at 8
    // * COMPLEXITY: Time O(2(n+m)), Space O(1).
    // =================================================================================
    static Node intersectLength(Node a, Node b) {
        int la = 0, lb = 0;
        for (Node x = a; x != null; x = x.next) la++;
        for (Node y = b; y != null; y = y.next) lb++;
        while (la > lb) { a = a.next; la--; }        // advance the longer list
        while (lb > la) { b = b.next; lb--; }
        while (a != b) {                             // move together until they meet
            a = a.next;
            b = b.next;
        }
        return a;                                    // meeting node or null
    }

    // =================================================================================
    // * APPROACH 4 — OPTIMAL: two pointers that switch heads
    // =================================================================================
    // ? INTUITION
    // ?   Pointer p walks A then B; pointer q walks B then A. Each travels
    // ?   lenA + lenB nodes in total, so they reach the intersection at the same step.
    // ?   If there's no intersection they both become null after lenA + lenB steps.
    //
    // ? INTERVIEW SCRIPT (say this)
    // ?   "I start p at A and q at B. Each step both move forward; when one reaches the end
    // ?    of its list, it jumps to the head of the OTHER list. Both pointers therefore
    // ?    travel exactly a + c + b nodes, where c is the shared tail, before meeting at the
    // ?    intersection. With no intersection, they both reach null at the same time and the
    // ?    loop exits. O(n+m) time, O(1) space, and no length calculation."
    //
    // * DRY RUN  A = 4 -> 1 -> [8 -> 5], B = 6 -> [8 -> 5]
    //   p: 4, 1, 8, 5, (switch) 6, 8
    //   q: 6, 8, 5, (switch) 4, 1, 8
    //   step 6: both at node 8 -> return 8
    //
    // * COMPLEXITY: Time O(n+m), Space O(1).
    // =================================================================================
    static Node intersect(Node a, Node b) {
        if (a == null || b == null) return null;
        Node p = a, q = b;
        while (p != q) {
            p = (p == null) ? b : p.next;            // A finished -> continue on B
            q = (q == null) ? a : q.next;            // B finished -> continue on A
        }
        return p;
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
        Node shared = build(8, 5);
        Node a = build(4, 1); a.next.next = shared;  // 4 -> 1 -> 8 -> 5
        Node b = build(6);    b.next = shared;       // 6 -> 8 -> 5
        System.out.println("Brute : " + intersectBrute(a, b).val);    // 8
        System.out.println("Hash  : " + intersectHash(a, b).val);     // 8
        System.out.println("Length: " + intersectLength(a, b).val);   // 8
        System.out.println("Switch: " + intersect(a, b).val + " / none -> " + intersect(build(1, 2), build(3))); // 8 / null
    }
}
